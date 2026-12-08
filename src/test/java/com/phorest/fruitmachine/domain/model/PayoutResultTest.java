package com.phorest.fruitmachine.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PayoutResultTest {

    @Test
    void constructsValidPayoutResult() {
        PayoutResult result = new PayoutResult(new BigDecimal("5.00"), 3L);

        assertEquals(new BigDecimal("5.00"), result.cashPayout());
        assertEquals(3L, result.freePlaysCredited());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidResultScenarios")
    void rejectsInvalidPayoutResultValues(String scenario, BigDecimal cashPayout, long freePlays, String expectedMessage) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new PayoutResult(cashPayout, freePlays));

        assertEquals(expectedMessage, exception.getMessage());
    }

    private static Stream<Arguments> invalidResultScenarios() {
        return Stream.of(
                Arguments.of("null cash payout", null, 0L, "Cash payout must not be null"),
                Arguments.of("negative cash payout", new BigDecimal("-0.01"), 0L, "Cash payout must be non-negative"),
                Arguments.of("excess cash payout precision", new BigDecimal("0.001"), 0L,
                        "Cash payout must not exceed two decimal places"),
                Arguments.of("negative free plays", new BigDecimal("0.00"), -1L,
                        "Free plays credited must be non-negative")
        );
    }
}
