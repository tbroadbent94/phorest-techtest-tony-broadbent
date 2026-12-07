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

class JackpotRuleTest {

    private final JackpotRule rule = new JackpotRule();

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("eligibilityScenarios")
    void matchesOnlySpinsWithOneUniqueColour(
            String scenario, List<String> slots, SpinAnalysis analysis,
            MachineConfiguration configuration, boolean expectedMatch) {
        boolean matches = rule.matches(slots, analysis, configuration);

        assertEquals(expectedMatch, matches);
    }

    @ParameterizedTest(name = "[{index}] available float {0}")
    @MethodSource("entitlementScenarios")
    void returnsTheEntireAvailableFloat(BigDecimal currentFloat, BigDecimal expectedEntitlement) {
        BigDecimal entitlement = rule.calculatePrize(currentFloat, configuration(3));

        assertEquals(expectedEntitlement, entitlement);
    }

    @Test
    void returnsJackpotPrizeType() {
        assertEquals(PrizeType.JACKPOT, rule.getPrizeType());
    }

    private static Stream<Arguments> eligibilityScenarios() {
        return Stream.of(
                Arguments.of("three identical slots", List.of("Black", "Black", "Black"),
                        new SpinAnalysis(1, 3), configuration(3), true),
                Arguments.of("four identical slots", List.of("White", "White", "White", "White"),
                        new SpinAnalysis(1, 4), configuration(4), true),
                Arguments.of("five thousand identical slots", java.util.Collections.nCopies(5_000, "Green"),
                        new SpinAnalysis(1, 5_000), configuration(5_000), true),
                Arguments.of("multiple unique colours", List.of("Black", "Black", "White"),
                        new SpinAnalysis(2, 2), configuration(3), false),
                Arguments.of("all distinct colours", List.of("Black", "White", "Green"),
                        new SpinAnalysis(3, 1), configuration(3), false)
        );
    }

    private static Stream<Arguments> entitlementScenarios() {
        return Stream.of(
                Arguments.of(new BigDecimal("100.00"), new BigDecimal("100.00")),
                Arguments.of(new BigDecimal("10.01"), new BigDecimal("10.01")),
                Arguments.of(new BigDecimal("0.01"), new BigDecimal("0.01")),
                Arguments.of(new BigDecimal("0.00"), new BigDecimal("0.00"))
        );
    }

    private static MachineConfiguration configuration(int slotCount) {
        return new MachineConfiguration(slotCount, colours(slotCount), 2,
                new BigDecimal("1.00"), BigDecimal.ZERO);
    }

    private static List<String> colours(int count) {
        List<String> colours = new ArrayList<>(List.of("Black", "White", "Green", "Yellow"));
        IntStream.range(colours.size(), count).forEach(index -> colours.add("Colour" + index));
        return colours.subList(0, count);
    }
}
