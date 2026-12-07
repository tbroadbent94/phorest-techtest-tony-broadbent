package com.phorest.fruitmachine.domain.rules;

import com.phorest.fruitmachine.domain.model.MachineConfiguration;
import com.phorest.fruitmachine.domain.model.PrizeType;
import com.phorest.fruitmachine.domain.model.SpinAnalysis;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SmallPrizeRuleTest {

    private final SmallPrizeRule rule = new SmallPrizeRule();

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("eligibilityScenarios")
    void matchesWhenTheConfiguredMinimumRunLengthIsMet(
            String scenario, int slotCount, int minimumAdjacentMatches,
            int longestConsecutiveMatch, boolean expectedMatch) {
        List<String> slots = slotsWithLongestRun(slotCount, longestConsecutiveMatch);
        SpinAnalysis analysis = new SpinAnalysis(slotCount - longestConsecutiveMatch + 1, longestConsecutiveMatch);
        MachineConfiguration configuration = configuration(slotCount, minimumAdjacentMatches, new BigDecimal("1.00"));

        boolean matches = rule.matches(slots, analysis, configuration);

        assertEquals(expectedMatch, matches);
    }

    @ParameterizedTest(name = "[{index}] play cost {0}, available float {1}")
    @MethodSource("entitlementScenarios")
    void calculatesEntitlementIndependentlyOfAvailableFloat(
            BigDecimal playCost, BigDecimal currentFloat, BigDecimal expectedEntitlement) {
        BigDecimal entitlement = rule.calculatePrize(currentFloat, configuration(3, 2, playCost));

        assertEquals(expectedEntitlement, entitlement);
    }

    @Test
    void returnsSmallPrizeType() {
        assertEquals(PrizeType.SMALL_PRIZE, rule.getPrizeType());
    }

    private static Stream<Arguments> eligibilityScenarios() {
        return Stream.of(
                Arguments.of("four slots with a run below threshold", 4, 2, 1, false),
                Arguments.of("four slots with a run at threshold", 4, 2, 2, true),
                Arguments.of("four slots with a run above threshold", 4, 2, 3, true),
                Arguments.of("four slots with an all-colour run", 4, 2, 4, true),
                Arguments.of("five slots with a run below threshold", 5, 3, 2, false),
                Arguments.of("five slots with a run at threshold", 5, 3, 3, true),
                Arguments.of("five slots with a run above threshold", 5, 3, 4, true),
                Arguments.of("five slots with a run below higher threshold", 5, 4, 3, false),
                Arguments.of("five slots with a run at higher threshold", 5, 4, 4, true),
                Arguments.of("five slots with a run above higher threshold", 5, 4, 5, true),
                Arguments.of("five thousand slots with a run below threshold", 5_000, 2_500, 2_499, false),
                Arguments.of("five thousand slots with a run at threshold", 5_000, 2_500, 2_500, true),
                Arguments.of("five thousand slots with a run above threshold", 5_000, 2_500, 2_501, true)
        );
    }

    private static Stream<Arguments> entitlementScenarios() {
        return Stream.of(
                Arguments.of(new BigDecimal("1.00"), new BigDecimal("100.00"), new BigDecimal("5.00")),
                Arguments.of(new BigDecimal("0.99"), new BigDecimal("100.00"), new BigDecimal("4.95")),
                Arguments.of(new BigDecimal("0.01"), new BigDecimal("100.00"), new BigDecimal("0.05")),
                Arguments.of(new BigDecimal("10.00"), new BigDecimal("100.00"), new BigDecimal("50.00")),
                Arguments.of(new BigDecimal("1.00"), new BigDecimal("3.00"), new BigDecimal("5.00")),
                Arguments.of(new BigDecimal("1.00"), new BigDecimal("0.00"), new BigDecimal("5.00"))
        );
    }

    private static List<String> slotsWithLongestRun(int slotCount, int longestRun) {
        List<String> slots = new ArrayList<>(slotCount);
        IntStream.range(0, longestRun).forEach(index -> slots.add("Black"));
        IntStream.range(longestRun, slotCount).forEach(index -> slots.add(colourAt(index)));
        return slots;
    }

    private static MachineConfiguration configuration(int slotCount, int minimumAdjacentMatches, BigDecimal playCost) {
        return new MachineConfiguration(slotCount, colours(slotCount), minimumAdjacentMatches, playCost, BigDecimal.ZERO);
    }

    private static List<String> colours(int count) {
        List<String> colours = new ArrayList<>(List.of("Black", "White", "Green", "Yellow"));
        IntStream.range(colours.size(), count).forEach(index -> colours.add("Colour" + index));
        return colours.subList(0, count);
    }

    private static String colourAt(int index) {
        return switch (index) {
            case 0 -> "Black";
            case 1 -> "White";
            case 2 -> "Green";
            case 3 -> "Yellow";
            default -> "Colour" + index;
        };
    }
}
