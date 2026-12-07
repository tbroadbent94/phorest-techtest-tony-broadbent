package com.phorest.fruitmachine.domain;

import com.phorest.fruitmachine.domain.model.MachineConfiguration;
import com.phorest.fruitmachine.domain.model.PrizeType;
import com.phorest.fruitmachine.domain.model.SpinAnalysis;
import com.phorest.fruitmachine.domain.rules.FullHouseRule;
import com.phorest.fruitmachine.domain.rules.JackpotRule;
import com.phorest.fruitmachine.domain.rules.PrizeRule;
import com.phorest.fruitmachine.domain.rules.SmallPrizeRule;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PrizeEvaluatorTest {

    @Test
    void returnsJackpotRuleWhenJackpotAlsoMatchesSmallPrize() {
        JackpotRule jackpotRule = new JackpotRule();
        FullHouseRule fullHouseRule = new FullHouseRule();
        SmallPrizeRule smallPrizeRule = new SmallPrizeRule();
        PrizeEvaluator evaluator = new PrizeEvaluator(List.of(jackpotRule, fullHouseRule, smallPrizeRule));
        MachineConfiguration configuration = configuration(4, 2);

        Optional<PrizeRule> result = evaluator.evaluate(
                List.of("Black", "Black", "Black", "Black"), new SpinAnalysis(1, 4), configuration);

        assertSame(jackpotRule, result.orElseThrow());
    }

    @Test
    void returnsFullHouseRuleForAllDistinctSlots() {
        JackpotRule jackpotRule = new JackpotRule();
        FullHouseRule fullHouseRule = new FullHouseRule();
        SmallPrizeRule smallPrizeRule = new SmallPrizeRule();
        PrizeEvaluator evaluator = new PrizeEvaluator(List.of(jackpotRule, fullHouseRule, smallPrizeRule));
        MachineConfiguration configuration = configuration(4, 2);

        Optional<PrizeRule> result = evaluator.evaluate(
                List.of("Black", "White", "Green", "Yellow"), new SpinAnalysis(4, 1), configuration);

        assertSame(fullHouseRule, result.orElseThrow());
    }

    @Test
    void returnsSmallPrizeRuleForSmallPrizeOnlySpin() {
        JackpotRule jackpotRule = new JackpotRule();
        FullHouseRule fullHouseRule = new FullHouseRule();
        SmallPrizeRule smallPrizeRule = new SmallPrizeRule();
        PrizeEvaluator evaluator = new PrizeEvaluator(List.of(jackpotRule, fullHouseRule, smallPrizeRule));
        MachineConfiguration configuration = configuration(4, 2);

        Optional<PrizeRule> result = evaluator.evaluate(
                List.of("Black", "Black", "White", "Green"), new SpinAnalysis(3, 2), configuration);

        assertSame(smallPrizeRule, result.orElseThrow());
    }

    @Test
    void returnsEmptyOptionalForLosingSpin() {
        PrizeEvaluator evaluator = evaluator();
        MachineConfiguration configuration = configuration(4, 2);

        Optional<PrizeRule> result = evaluator.evaluate(
                List.of("Black", "White", "Green", "Black"), new SpinAnalysis(3, 1), configuration);

        assertFalse(result.isPresent());
    }

    @Test
    void respectsSuppliedRuleOrderForOverlappingEligibility() {
        SmallPrizeRule smallPrizeRule = new SmallPrizeRule();
        JackpotRule jackpotRule = new JackpotRule();
        PrizeEvaluator evaluator = new PrizeEvaluator(List.of(smallPrizeRule, jackpotRule));
        MachineConfiguration configuration = configuration(4, 2);

        Optional<PrizeRule> result = evaluator.evaluate(
                List.of("Black", "Black", "Black", "Black"), new SpinAnalysis(1, 4), configuration);

        assertSame(smallPrizeRule, result.orElseThrow());
    }

    @Test
    void stopsEvaluatingRulesAfterFirstMatch() {
        PrizeRule firstRule = mock(PrizeRule.class);
        PrizeRule subsequentRule = mock(PrizeRule.class);
        MachineConfiguration configuration = configuration(3, 2);
        SpinAnalysis analysis = new SpinAnalysis(1, 3);
        List<String> slots = List.of("Black", "Black", "Black");
        when(firstRule.matches(slots, analysis, configuration)).thenReturn(true);
        PrizeEvaluator evaluator = new PrizeEvaluator(List.of(firstRule, subsequentRule));

        Optional<PrizeRule> result = evaluator.evaluate(slots, analysis, configuration);

        assertSame(firstRule, result.orElseThrow());
        verify(subsequentRule, never()).matches(anyList(), any(SpinAnalysis.class), any(MachineConfiguration.class));
    }

    @Test
    void rejectsNullRuleList() {
        assertThrows(NullPointerException.class, () -> new PrizeEvaluator(null));
    }

    @Test
    void rejectsRuleListContainingNullElement() {
        assertThrows(NullPointerException.class,
                () -> new PrizeEvaluator(Arrays.asList(new JackpotRule(), null)));
    }

    @Test
    void rejectsEmptyRuleList() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new PrizeEvaluator(List.of()));

        assertEquals("At least one prize rule must be configured", exception.getMessage());
    }

    @Test
    void defensivelyCopiesSuppliedRuleList() {
        SmallPrizeRule smallPrizeRule = new SmallPrizeRule();
        List<PrizeRule> rules = new ArrayList<>(List.of(smallPrizeRule));
        PrizeEvaluator evaluator = new PrizeEvaluator(rules);
        rules.clear();
        MachineConfiguration configuration = configuration(4, 2);

        Optional<PrizeRule> result = evaluator.evaluate(
                List.of("Black", "Black", "White", "Green"), new SpinAnalysis(3, 2), configuration);

        assertSame(smallPrizeRule, result.orElseThrow());
    }

    @Test
    void supportsCustomRulesThatInspectOriginalSlotsAndCalculateEntitlement() {
        PrizeRule greenSlotsRule = new GreenSlotsRule();
        PrizeEvaluator evaluator = new PrizeEvaluator(List.of(greenSlotsRule));
        MachineConfiguration configuration = configuration(3, 2);
        SpinAnalysis analysis = new SpinAnalysis(1, 3);

        Optional<PrizeRule> result = evaluator.evaluate(
                List.of("Green", "Green", "Green"), analysis, configuration);

        PrizeRule selectedRule = result.orElseThrow();
        assertSame(greenSlotsRule, selectedRule);
        assertEquals(new BigDecimal("42.00"), selectedRule.calculatePrize(new BigDecimal("100.00"), configuration));
    }

    private static PrizeEvaluator evaluator() {
        return new PrizeEvaluator(List.of(new JackpotRule(), new FullHouseRule(), new SmallPrizeRule()));
    }

    private static MachineConfiguration configuration(int slotCount, int minAdjacentMatches) {
        return new MachineConfiguration(slotCount, colours(slotCount), minAdjacentMatches,
                new BigDecimal("1.00"), BigDecimal.ZERO);
    }

    private static List<String> colours(int count) {
        List<String> colours = new ArrayList<>(List.of("Black", "White", "Green", "Yellow"));
        for (int index = colours.size(); index < count; index++) {
            colours.add("Colour" + index);
        }
        return colours.subList(0, count);
    }

    private static final class GreenSlotsRule implements PrizeRule {

        @Override
        public boolean matches(List<String> slots, SpinAnalysis analysis, MachineConfiguration configuration) {
            return slots.stream().allMatch("Green"::equals)
                    && analysis.uniqueColourCount() == 1
                    && configuration.slotCount() == slots.size();
        }

        @Override
        public PrizeType getPrizeType() {
            return PrizeType.SMALL_PRIZE;
        }

        @Override
        public BigDecimal calculatePrize(BigDecimal currentFloat, MachineConfiguration configuration) {
            return new BigDecimal("42.00");
        }
    }
}
