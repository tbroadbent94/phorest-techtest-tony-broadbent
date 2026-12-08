package com.phorest.fruitmachine.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MachineStateTest {

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validStates")
    void constructsValidMachineState(String scenario, BigDecimal currentFloat, long remainingFreePlays) {
        MachineState state = new MachineState(currentFloat, remainingFreePlays);

        assertEquals(currentFloat, state.currentFloat());
        assertEquals(remainingFreePlays, state.remainingFreePlays());
    }

    @Test
    void rejectsNullCurrentFloat() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new MachineState(null, 0L));

        assertEquals("Current float must not be null", exception.getMessage());
    }

    @Test
    void rejectsNegativeCurrentFloat() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new MachineState(new BigDecimal("-0.01"), 0L));

        assertEquals("Current float must be non-negative", exception.getMessage());
    }

    @Test
    void rejectsCurrentFloatWithMoreThanTwoDecimalPlaces() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new MachineState(new BigDecimal("0.001"), 0L));

        assertEquals("Current float must not exceed two decimal places", exception.getMessage());
    }

    @Test
    void rejectsNegativeFreePlayBalance() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new MachineState(BigDecimal.ZERO, -1L));

        assertEquals("Remaining free plays must be non-negative", exception.getMessage());
    }

    private static Stream<Arguments> validStates() {
        return Stream.of(
                Arguments.of("positive float without free plays", new BigDecimal("100.00"), 0L),
                Arguments.of("positive float with free plays", new BigDecimal("100.00"), 3L),
                Arguments.of("zero float without free plays", new BigDecimal("0.00"), 0L),
                Arguments.of("zero float with free plays", new BigDecimal("0.00"), 3L),
                Arguments.of("minimum positive monetary value", new BigDecimal("0.01"), 0L),
                Arguments.of("maximum free-play balance", BigDecimal.ZERO, Long.MAX_VALUE)
        );
    }
}
