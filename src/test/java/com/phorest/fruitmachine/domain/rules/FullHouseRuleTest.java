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

class FullHouseRuleTest {

    private final FullHouseRule rule = new FullHouseRule();

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("eligibilityScenarios")
    void matchesOnlySpinsWithAllDistinctColours(
            String scenario, List<String> slots, SpinAnalysis analysis,
            MachineConfiguration configuration, boolean expectedMatch) {
        boolean matches = rule.matches(slots, analysis, configuration);

        assertEquals(expectedMatch, matches);
    }

    @ParameterizedTest(name = "[{index}] available float {0}")
    @MethodSource("entitlementScenarios")
    void returnsHalfTheFloatRoundedDownToTwoDecimalPlaces(BigDecimal currentFloat, BigDecimal expectedEntitlement) {
        BigDecimal entitlement = rule.calculatePrize(currentFloat, configuration(3));

        assertEquals(expectedEntitlement, entitlement);
        assertEquals(2, entitlement.scale());
    }

    @Test
    void returnsFullHousePrizeType() {
        assertEquals(PrizeType.FULL_HOUSE, rule.getPrizeType());
    }

    private static Stream<Arguments> eligibilityScenarios() {
        return Stream.of(
                Arguments.of("three distinct slots", List.of("Black", "White", "Green"),
                        new SpinAnalysis(3, 1), configuration(3), true),
                Arguments.of("four distinct slots", List.of("Black", "White", "Green", "Yellow"),
                        new SpinAnalysis(4, 1), configuration(4), true),
                Arguments.of("five thousand distinct slots", colours(5_000),
                        new SpinAnalysis(5_000, 1), configuration(5_000), true),
                Arguments.of("one duplicate colour", List.of("Black", "Black", "White"),
                        new SpinAnalysis(2, 2), configuration(3), false),
                Arguments.of("all identical colours", List.of("Green", "Green", "Green"),
                        new SpinAnalysis(1, 3), configuration(3), false)
        );
    }

    private static Stream<Arguments> entitlementScenarios() {
        return Stream.of(
                Arguments.of(new BigDecimal("100.00"), new BigDecimal("50.00")),
                Arguments.of(new BigDecimal("10.01"), new BigDecimal("5.00")),
                Arguments.of(new BigDecimal("0.03"), new BigDecimal("0.01")),
                Arguments.of(new BigDecimal("0.01"), new BigDecimal("0.00")),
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
