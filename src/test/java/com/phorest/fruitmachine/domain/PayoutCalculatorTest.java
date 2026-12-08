package com.phorest.fruitmachine.domain;

import com.phorest.fruitmachine.domain.model.PayoutResult;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PayoutCalculatorTest {

    private final PayoutCalculator calculator = new PayoutCalculator();

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("payoutScenarios")
    void calculatesCashPayoutAndFreePlayCompensation(
            String scenario, BigDecimal prizeAmount, BigDecimal availableFloat, BigDecimal playCost,
            BigDecimal expectedCashPayout, long expectedFreePlays) {
        PayoutResult result = calculator.calculate(prizeAmount, availableFloat, playCost);

        assertEquals(expectedCashPayout, result.cashPayout());
        assertEquals(expectedFreePlays, result.freePlaysCredited());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidInputScenarios")
    void rejectsInvalidMonetaryInputs(
            String scenario, BigDecimal prizeAmount, BigDecimal availableFloat, BigDecimal playCost,
            String expectedMessage) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> calculator.calculate(prizeAmount, availableFloat, playCost));

        assertEquals(expectedMessage, exception.getMessage());
    }

    @org.junit.jupiter.api.Test
    void rejectsFreePlayConversionOverflow() {
        ArithmeticException exception = assertThrows(ArithmeticException.class,
                () -> calculator.calculate(
                        new BigDecimal("92233720368547758.08"),
                        new BigDecimal("0.00"),
                        new BigDecimal("0.01")));

        assertEquals("Overflow", exception.getMessage());
    }

    private static Stream<Arguments> payoutScenarios() {
        return Stream.of(
                Arguments.of("sufficient float", new BigDecimal("5.00"), new BigDecimal("10.00"),
                        new BigDecimal("1.00"), new BigDecimal("5.00"), 0L),
                Arguments.of("float exactly matches entitlement", new BigDecimal("5.00"), new BigDecimal("5.00"),
                        new BigDecimal("1.00"), new BigDecimal("5.00"), 0L),
                Arguments.of("insufficient float", new BigDecimal("10.00"), new BigDecimal("3.00"),
                        new BigDecimal("1.00"), new BigDecimal("3.00"), 7L),
                Arguments.of("empty float", new BigDecimal("10.00"), new BigDecimal("0.00"),
                        new BigDecimal("1.00"), new BigDecimal("0.00"), 10L),
                Arguments.of("fractional compensation rounds down", new BigDecimal("10.00"), new BigDecimal("4.00"),
                        new BigDecimal("2.50"), new BigDecimal("4.00"), 2L),
                Arguments.of("shortfall smaller than play cost", new BigDecimal("5.00"), new BigDecimal("4.50"),
                        new BigDecimal("1.00"), new BigDecimal("4.50"), 0L),
                Arguments.of("entitlement equals entire float", new BigDecimal("100.00"), new BigDecimal("100.00"),
                        new BigDecimal("1.00"), new BigDecimal("100.00"), 0L),
                Arguments.of("zero entitlement with positive float", new BigDecimal("0.00"), new BigDecimal("10.00"),
                        new BigDecimal("1.00"), new BigDecimal("0.00"), 0L),
                Arguments.of("zero entitlement with zero float", new BigDecimal("0.00"), new BigDecimal("0.00"),
                        new BigDecimal("1.00"), new BigDecimal("0.00"), 0L),
                Arguments.of("different play cost", new BigDecimal("10.00"), new BigDecimal("0.00"),
                        new BigDecimal("0.99"), new BigDecimal("0.00"), 10L),
                Arguments.of("minimum monetary values", new BigDecimal("0.01"), new BigDecimal("0.00"),
                        new BigDecimal("0.01"), new BigDecimal("0.00"), 1L)
        );
    }

    private static Stream<Arguments> invalidInputScenarios() {
        return Stream.of(
                Arguments.of("null prize amount", null, new BigDecimal("1.00"), new BigDecimal("1.00"),
                        "Prize amount must not be null"),
                Arguments.of("null available float", new BigDecimal("1.00"), null, new BigDecimal("1.00"),
                        "Available float must not be null"),
                Arguments.of("null play cost", new BigDecimal("1.00"), new BigDecimal("1.00"), null,
                        "Play cost must not be null"),
                Arguments.of("negative prize amount", new BigDecimal("-0.01"), new BigDecimal("1.00"), new BigDecimal("1.00"),
                        "Prize amount must be non-negative"),
                Arguments.of("negative available float", new BigDecimal("1.00"), new BigDecimal("-0.01"), new BigDecimal("1.00"),
                        "Available float must be non-negative"),
                Arguments.of("zero play cost", new BigDecimal("1.00"), new BigDecimal("1.00"), BigDecimal.ZERO,
                        "Play cost must be greater than zero"),
                Arguments.of("negative play cost", new BigDecimal("1.00"), new BigDecimal("1.00"), new BigDecimal("-0.01"),
                        "Play cost must be greater than zero"),
                Arguments.of("excess precision prize amount", new BigDecimal("1.001"), new BigDecimal("1.00"), new BigDecimal("1.00"),
                        "Prize amount must not exceed two decimal places"),
                Arguments.of("excess precision available float", new BigDecimal("1.00"), new BigDecimal("1.001"), new BigDecimal("1.00"),
                        "Available float must not exceed two decimal places"),
                Arguments.of("excess precision play cost", new BigDecimal("1.00"), new BigDecimal("1.00"), new BigDecimal("1.001"),
                        "Play cost must not exceed two decimal places")
        );
    }
}
