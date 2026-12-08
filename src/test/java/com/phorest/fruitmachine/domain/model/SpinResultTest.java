package com.phorest.fruitmachine.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SpinResultTest {

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validResults")
    void constructsValidSpinResults(
            String scenario, PrizeType outcome, boolean freePlayUsed, BigDecimal amountCharged,
            BigDecimal prizeAmount, BigDecimal cashPayout, long freePlaysCredited,
            long remainingFreePlays, BigDecimal remainingFloat) {
        SpinResult result = new SpinResult(
                slots(), outcome, freePlayUsed, amountCharged, prizeAmount, cashPayout,
                freePlaysCredited, remainingFreePlays, remainingFloat);

        assertEquals(outcome, result.outcome());
        assertEquals(freePlayUsed, result.freePlayUsed());
        assertEquals(amountCharged, result.amountCharged());
        assertEquals(prizeAmount, result.prizeAmount());
        assertEquals(cashPayout, result.cashPayout());
        assertEquals(freePlaysCredited, result.freePlaysCredited());
        assertEquals(remainingFreePlays, result.remainingFreePlays());
        assertEquals(remainingFloat, result.remainingFloat());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidSlots")
    void rejectsNullOrEmptySlots(String scenario, List<String> slots) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> resultWithSlots(slots));

        assertEquals("Slots must not be null or empty", exception.getMessage());
    }

    @Test
    void rejectsNullOutcome() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new SpinResult(slots(), null, false, new BigDecimal("1.00"), BigDecimal.ZERO,
                        BigDecimal.ZERO, 0L, 0L, new BigDecimal("1.00")));

        assertEquals("Outcome must not be null", exception.getMessage());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidMonetaryValues")
    void rejectsInvalidMonetaryValues(
            String scenario, BigDecimal amountCharged, BigDecimal prizeAmount,
            BigDecimal cashPayout, BigDecimal remainingFloat, String expectedMessage) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new SpinResult(slots(), PrizeType.SMALL_PRIZE, false, amountCharged, prizeAmount,
                        cashPayout, 0L, 0L, remainingFloat));

        assertEquals(expectedMessage, exception.getMessage());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("negativeFreePlayBalances")
    void rejectsNegativeFreePlayBalances(String scenario, long freePlaysCredited, long remainingFreePlays,
                                          String expectedMessage) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new SpinResult(slots(), PrizeType.SMALL_PRIZE, false, new BigDecimal("1.00"),
                        new BigDecimal("5.00"), new BigDecimal("5.00"), freePlaysCredited,
                        remainingFreePlays, BigDecimal.ZERO));

        assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    void rejectsCashPayoutGreaterThanPrizeAmount() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new SpinResult(slots(), PrizeType.SMALL_PRIZE, false, new BigDecimal("1.00"),
                        new BigDecimal("5.00"), new BigDecimal("5.01"), 0L, 0L, BigDecimal.ZERO));

        assertEquals("Cash payout must not exceed prize amount", exception.getMessage());
    }

    @Test
    void rejectsChargedFreePlay() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new SpinResult(slots(), PrizeType.SMALL_PRIZE, true, new BigDecimal("0.01"),
                        new BigDecimal("5.00"), new BigDecimal("5.00"), 0L, 0L, BigDecimal.ZERO));

        assertEquals("Free plays must not be charged", exception.getMessage());
    }

    @Test
    void rejectsUnchargedPaidPlay() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new SpinResult(slots(), PrizeType.SMALL_PRIZE, false, BigDecimal.ZERO,
                        new BigDecimal("5.00"), new BigDecimal("5.00"), 0L, 0L, BigDecimal.ZERO));

        assertEquals("Paid plays must have a positive amount charged", exception.getMessage());
    }

    @Test
    void rejectsMoreFreePlaysCreditedThanRemaining() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new SpinResult(slots(), PrizeType.SMALL_PRIZE, false, new BigDecimal("1.00"),
                        new BigDecimal("5.00"), BigDecimal.ZERO, 2L, 1L, BigDecimal.ZERO));

        assertEquals("Free plays credited must not exceed remaining free plays", exception.getMessage());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidNoPrizeFinancialOutcomes")
    void rejectsNonZeroFinancialValuesForNoPrize(
            String scenario, BigDecimal prizeAmount, BigDecimal cashPayout, long freePlaysCredited) {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new SpinResult(slots(), PrizeType.NO_PRIZE, false, new BigDecimal("1.00"), prizeAmount,
                        cashPayout, freePlaysCredited, freePlaysCredited, BigDecimal.ZERO));

        assertEquals("No-prize outcomes must have zero prize amount, cash payout and free plays credited",
                exception.getMessage());
    }

    @Test
    void defensivelyCopiesSuppliedSlots() {
        List<String> suppliedSlots = new ArrayList<>(slots());
        SpinResult result = resultWithSlots(suppliedSlots);

        suppliedSlots.set(0, "Yellow");

        assertEquals(List.of("Black", "White", "Green"), result.slots());
    }

    @Test
    void exposesImmutableSlots() {
        SpinResult result = resultWithSlots(slots());

        assertThrows(UnsupportedOperationException.class, () -> result.slots().add("Yellow"));
    }

    private static Stream<Arguments> validResults() {
        return Stream.of(
                Arguments.of("paid winning play", PrizeType.SMALL_PRIZE, false, new BigDecimal("1.00"),
                        new BigDecimal("5.00"), new BigDecimal("5.00"), 0L, 0L, new BigDecimal("96.00")),
                Arguments.of("free-play winning result", PrizeType.SMALL_PRIZE, true, BigDecimal.ZERO,
                        new BigDecimal("5.00"), BigDecimal.ZERO, 5L, 5L, BigDecimal.ZERO),
                Arguments.of("paid losing play", PrizeType.NO_PRIZE, false, new BigDecimal("1.00"),
                        BigDecimal.ZERO, BigDecimal.ZERO, 0L, 0L, new BigDecimal("101.00")),
                Arguments.of("free-play zero-value outcome", PrizeType.NO_PRIZE, true, BigDecimal.ZERO,
                        BigDecimal.ZERO, BigDecimal.ZERO, 0L, 0L, BigDecimal.ZERO)
        );
    }

    private static Stream<Arguments> invalidSlots() {
        return Stream.of(
                Arguments.of("null slots", (List<String>) null),
                Arguments.of("empty slots", List.<String>of())
        );
    }

    private static Stream<Arguments> invalidMonetaryValues() {
        return Stream.of(
                Arguments.of("null amount charged", null, new BigDecimal("5.00"), new BigDecimal("5.00"),
                        BigDecimal.ZERO, "Amount charged must not be null"),
                Arguments.of("negative amount charged", new BigDecimal("-0.01"), new BigDecimal("5.00"),
                        new BigDecimal("5.00"), BigDecimal.ZERO, "Amount charged must be non-negative"),
                Arguments.of("over-precision amount charged", new BigDecimal("1.001"), new BigDecimal("5.00"),
                        new BigDecimal("5.00"), BigDecimal.ZERO, "Amount charged must not exceed two decimal places"),
                Arguments.of("null prize amount", new BigDecimal("1.00"), null, new BigDecimal("5.00"),
                        BigDecimal.ZERO, "Prize amount must not be null"),
                Arguments.of("negative prize amount", new BigDecimal("1.00"), new BigDecimal("-0.01"),
                        BigDecimal.ZERO, BigDecimal.ZERO, "Prize amount must be non-negative"),
                Arguments.of("over-precision prize amount", new BigDecimal("1.00"), new BigDecimal("5.001"),
                        BigDecimal.ZERO, BigDecimal.ZERO, "Prize amount must not exceed two decimal places"),
                Arguments.of("null cash payout", new BigDecimal("1.00"), new BigDecimal("5.00"), null,
                        BigDecimal.ZERO, "Cash payout must not be null"),
                Arguments.of("negative cash payout", new BigDecimal("1.00"), new BigDecimal("5.00"),
                        new BigDecimal("-0.01"), BigDecimal.ZERO, "Cash payout must be non-negative"),
                Arguments.of("over-precision cash payout", new BigDecimal("1.00"), new BigDecimal("5.00"),
                        new BigDecimal("5.001"), BigDecimal.ZERO, "Cash payout must not exceed two decimal places"),
                Arguments.of("null remaining float", new BigDecimal("1.00"), new BigDecimal("5.00"),
                        new BigDecimal("5.00"), null, "Remaining float must not be null"),
                Arguments.of("negative remaining float", new BigDecimal("1.00"), new BigDecimal("5.00"),
                        new BigDecimal("5.00"), new BigDecimal("-0.01"), "Remaining float must be non-negative"),
                Arguments.of("over-precision remaining float", new BigDecimal("1.00"), new BigDecimal("5.00"),
                        new BigDecimal("5.00"), new BigDecimal("0.001"),
                        "Remaining float must not exceed two decimal places")
        );
    }

    private static Stream<Arguments> negativeFreePlayBalances() {
        return Stream.of(
                Arguments.of("negative credited free plays", -1L, 0L,
                        "Free plays credited must be non-negative"),
                Arguments.of("negative remaining free plays", 0L, -1L,
                        "Remaining free plays must be non-negative")
        );
    }

    private static Stream<Arguments> invalidNoPrizeFinancialOutcomes() {
        return Stream.of(
                Arguments.of("non-zero prize amount", new BigDecimal("1.00"), BigDecimal.ZERO, 0L),
                Arguments.of("non-zero cash payout", new BigDecimal("1.00"), new BigDecimal("1.00"), 0L),
                Arguments.of("credited free plays", BigDecimal.ZERO, BigDecimal.ZERO, 1L)
        );
    }

    private static SpinResult resultWithSlots(List<String> slots) {
        return new SpinResult(slots, PrizeType.NO_PRIZE, false, new BigDecimal("1.00"),
                BigDecimal.ZERO, BigDecimal.ZERO, 0L, 0L, new BigDecimal("1.00"));
    }

    private static List<String> slots() {
        return List.of("Black", "White", "Green");
    }
}
