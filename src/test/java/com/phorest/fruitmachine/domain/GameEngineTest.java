package com.phorest.fruitmachine.domain;

import com.phorest.fruitmachine.domain.model.MachineConfiguration;
import com.phorest.fruitmachine.domain.model.MachineState;
import com.phorest.fruitmachine.domain.model.PayoutResult;
import com.phorest.fruitmachine.domain.model.PrizeType;
import com.phorest.fruitmachine.domain.model.SpinResult;
import com.phorest.fruitmachine.domain.rules.FullHouseRule;
import com.phorest.fruitmachine.domain.rules.JackpotRule;
import com.phorest.fruitmachine.domain.rules.SmallPrizeRule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GameEngineTest {

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("paidPlayScenarios")
    void completesPaidPlaysForEveryOutcome(
            String scenario, List<String> slots, PrizeType expectedOutcome,
            BigDecimal expectedPrizeAmount, BigDecimal expectedCashPayout, BigDecimal expectedRemainingFloat) {
        MachineConfiguration configuration = configuration(new BigDecimal("1.00"));
        MachineState state = new MachineState(new BigDecimal("100.00"), 0L);

        SpinResult result = engineFor(slots).play(configuration, state);

        assertEquals(slots, result.slots());
        assertEquals(expectedOutcome, result.outcome());
        assertFalse(result.freePlayUsed());
        assertEquals(new BigDecimal("1.00"), result.amountCharged());
        assertEquals(expectedPrizeAmount, result.prizeAmount());
        assertEquals(expectedCashPayout, result.cashPayout());
        assertEquals(0L, result.freePlaysCredited());
        assertEquals(0L, result.remainingFreePlays());
        assertEquals(expectedRemainingFloat, result.remainingFloat());
    }

    @Test
    void compensatesInsufficientFloatWithFreePlays() {
        MachineConfiguration configuration = configuration(new BigDecimal("1.00"));
        MachineState state = new MachineState(new BigDecimal("1.00"), 0L);

        SpinResult result = engineFor(List.of("Black", "Black", "White", "Green")).play(configuration, state);

        assertEquals(PrizeType.SMALL_PRIZE, result.outcome());
        assertEquals(new BigDecimal("5.00"), result.prizeAmount());
        assertEquals(new BigDecimal("2.00"), result.cashPayout());
        assertEquals(3L, result.freePlaysCredited());
        assertEquals(3L, result.remainingFreePlays());
        assertEquals(new BigDecimal("0.00"), result.remainingFloat());
    }

    @Test
    void redeemsFreePlayWithoutCharging() {
        MachineConfiguration configuration = configuration(new BigDecimal("1.00"));
        MachineState state = new MachineState(new BigDecimal("10.00"), 2L);

        SpinResult result = engineFor(List.of("Black", "White", "Green", "Black")).play(configuration, state);

        assertTrue(result.freePlayUsed());
        assertEquals(BigDecimal.ZERO, result.amountCharged());
        assertEquals(new BigDecimal("10.00"), result.remainingFloat());
        assertEquals(1L, result.remainingFreePlays());
    }

    @Test
    void freePlayCanGenerateAdditionalFreePlays() {
        MachineConfiguration configuration = configuration(new BigDecimal("1.00"));
        MachineState state = new MachineState(new BigDecimal("0.00"), 1L);

        SpinResult result = engineFor(List.of("Black", "Black", "White", "Green")).play(configuration, state);

        assertTrue(result.freePlayUsed());
        assertEquals(BigDecimal.ZERO, result.amountCharged());
        assertEquals(new BigDecimal("5.00"), result.prizeAmount());
        assertEquals(new BigDecimal("0.00"), result.cashPayout());
        assertEquals(5L, result.freePlaysCredited());
        assertEquals(5L, result.remainingFreePlays());
        assertEquals(new BigDecimal("0.00"), result.remainingFloat());
    }

    @Test
    void paysEntireFloatForJackpotWonUsingFreePlayWithoutAdditionalCredits() {
        MachineConfiguration configuration = configuration(new BigDecimal("1.00"));
        MachineState state = new MachineState(new BigDecimal("42.00"), 1L);

        SpinResult result = engineFor(List.of("Black", "Black", "Black", "Black")).play(configuration, state);

        assertEquals(PrizeType.JACKPOT, result.outcome());
        assertTrue(result.freePlayUsed());
        assertEquals(BigDecimal.ZERO, result.amountCharged());
        assertEquals(new BigDecimal("42.00"), result.prizeAmount());
        assertEquals(new BigDecimal("42.00"), result.cashPayout());
        assertEquals(0L, result.freePlaysCredited());
        assertEquals(0L, result.remainingFreePlays());
        assertEquals(new BigDecimal("0.00"), result.remainingFloat());
    }

    @Test
    void supportsNonDefaultConfiguration() {
        MachineConfiguration configuration = new MachineConfiguration(
                5,
                List.of("Black", "White", "Green", "Yellow", "Red"),
                3,
                new BigDecimal("0.75"),
                BigDecimal.ZERO);
        MachineState state = new MachineState(new BigDecimal("10.00"), 0L);
        List<String> slots = List.of("Red", "Red", "Red", "Black", "White");

        SpinResult result = engineFor(slots).play(configuration, state);

        assertEquals(slots, result.slots());
        assertEquals(PrizeType.SMALL_PRIZE, result.outcome());
        assertEquals(new BigDecimal("0.75"), result.amountCharged());
        assertEquals(new BigDecimal("3.75"), result.prizeAmount());
        assertEquals(new BigDecimal("3.75"), result.cashPayout());
        assertEquals(new BigDecimal("7.00"), result.remainingFloat());
    }

    @Test
    void resumesPaidPlayAfterFreePlayBalanceIsExhausted() {
        MachineConfiguration configuration = configuration(new BigDecimal("1.00"));
        GameEngine engine = engineFor(List.of("Black", "White", "Green", "Black"));
        MachineState initialState = new MachineState(new BigDecimal("10.00"), 1L);

        SpinResult freePlayResult = engine.play(configuration, initialState);
        SpinResult paidPlayResult = engine.play(
                configuration,
                new MachineState(freePlayResult.remainingFloat(), freePlayResult.remainingFreePlays()));

        assertTrue(freePlayResult.freePlayUsed());
        assertEquals(0L, freePlayResult.remainingFreePlays());
        assertFalse(paidPlayResult.freePlayUsed());
        assertEquals(new BigDecimal("1.00"), paidPlayResult.amountCharged());
        assertEquals(new BigDecimal("11.00"), paidPlayResult.remainingFloat());
    }

    @Test
    void supportsPaidPlayFromZeroFloat() {
        MachineConfiguration configuration = configuration(new BigDecimal("1.00"));
        MachineState state = new MachineState(BigDecimal.ZERO, 0L);

        SpinResult result = engineFor(List.of("Black", "White", "Green", "Black")).play(configuration, state);

        assertFalse(result.freePlayUsed());
        assertEquals(new BigDecimal("1.00"), result.amountCharged());
        assertEquals(new BigDecimal("1.00"), result.remainingFloat());
    }

    @Test
    void preservesOriginalMachineState() {
        MachineConfiguration configuration = configuration(new BigDecimal("1.00"));
        MachineState state = new MachineState(new BigDecimal("10.00"), 1L);

        engineFor(List.of("Black", "White", "Green", "Black")).play(configuration, state);

        assertEquals(new BigDecimal("10.00"), state.currentFloat());
        assertEquals(1L, state.remainingFreePlays());
    }

    @Test
    void rejectsFreePlayBalanceOverflow() {
        SpinGenerator generator = generatorFor(List.of("Black", "Black", "White", "Green"));
        PayoutCalculator payoutCalculator = mock(PayoutCalculator.class);
        when(payoutCalculator.calculate(any(), any(), any()))
                .thenReturn(new PayoutResult(BigDecimal.ZERO, Long.MAX_VALUE));
        GameEngine engine = new GameEngine(generator, new SpinAnalyser(), evaluator(), payoutCalculator);
        MachineConfiguration configuration = configuration(new BigDecimal("1.00"));
        MachineState state = new MachineState(new BigDecimal("10.00"), Long.MAX_VALUE);

        assertThrows(ArithmeticException.class, () -> engine.play(configuration, state));
    }

    private static Stream<Arguments> paidPlayScenarios() {
        return Stream.of(
                Arguments.of("jackpot", List.of("Black", "Black", "Black", "Black"), PrizeType.JACKPOT,
                        new BigDecimal("101.00"), new BigDecimal("101.00"), new BigDecimal("0.00")),
                Arguments.of("full house", List.of("Black", "White", "Green", "Yellow"), PrizeType.FULL_HOUSE,
                        new BigDecimal("50.50"), new BigDecimal("50.50"), new BigDecimal("50.50")),
                Arguments.of("small prize", List.of("Black", "Black", "White", "Green"), PrizeType.SMALL_PRIZE,
                        new BigDecimal("5.00"), new BigDecimal("5.00"), new BigDecimal("96.00")),
                Arguments.of("no prize", List.of("Black", "White", "Green", "Black"), PrizeType.NO_PRIZE,
                        BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("101.00"))
        );
    }

    private static GameEngine engineFor(List<String> slots) {
        return new GameEngine(generatorFor(slots), new SpinAnalyser(), evaluator(), new PayoutCalculator());
    }

    private static SpinGenerator generatorFor(List<String> slots) {
        SpinGenerator generator = mock(SpinGenerator.class);
        when(generator.generate(any(MachineConfiguration.class))).thenReturn(slots);
        return generator;
    }

    private static PrizeEvaluator evaluator() {
        return new PrizeEvaluator(List.of(new JackpotRule(), new FullHouseRule(), new SmallPrizeRule()));
    }

    private static MachineConfiguration configuration(BigDecimal playCost) {
        return new MachineConfiguration(
                4,
                List.of("Black", "White", "Green", "Yellow"),
                2,
                playCost,
                BigDecimal.ZERO);
    }
}
