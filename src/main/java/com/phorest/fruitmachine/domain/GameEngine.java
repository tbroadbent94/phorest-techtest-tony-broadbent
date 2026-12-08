package com.phorest.fruitmachine.domain;

import com.phorest.fruitmachine.domain.model.MachineConfiguration;
import com.phorest.fruitmachine.domain.model.MachineState;
import com.phorest.fruitmachine.domain.model.PayoutResult;
import com.phorest.fruitmachine.domain.model.PrizeType;
import com.phorest.fruitmachine.domain.model.SpinAnalysis;
import com.phorest.fruitmachine.domain.model.SpinResult;
import com.phorest.fruitmachine.domain.rules.PrizeRule;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class GameEngine {

    private final SpinGenerator spinGenerator;
    private final SpinAnalyser spinAnalyser;
    private final PrizeEvaluator prizeEvaluator;
    private final PayoutCalculator payoutCalculator;

    public GameEngine(
            SpinGenerator spinGenerator,
            SpinAnalyser spinAnalyser,
            PrizeEvaluator prizeEvaluator,
            PayoutCalculator payoutCalculator) {
        this.spinGenerator = Objects.requireNonNull(spinGenerator);
        this.spinAnalyser = Objects.requireNonNull(spinAnalyser);
        this.prizeEvaluator = Objects.requireNonNull(prizeEvaluator);
        this.payoutCalculator = Objects.requireNonNull(payoutCalculator);
    }

    public SpinResult play(MachineConfiguration configuration, MachineState state) {
        Objects.requireNonNull(configuration, "configuration must not be null");
        Objects.requireNonNull(state, "state must not be null");

        boolean freePlayUsed = state.remainingFreePlays() > 0;
        BigDecimal amountCharged = freePlayUsed ? BigDecimal.ZERO : configuration.playCost();
        BigDecimal availableFloat = state.currentFloat().add(amountCharged);
        long remainingFreePlays = freePlayUsed
                ? state.remainingFreePlays() - 1
                : state.remainingFreePlays();

        List<String> slots = spinGenerator.generate(configuration);
        SpinAnalysis analysis = spinAnalyser.analyse(slots);
        Optional<PrizeRule> winningRule = prizeEvaluator.evaluate(slots, analysis, configuration);
        PrizeType outcome = winningRule.map(PrizeRule::getPrizeType).orElse(PrizeType.NO_PRIZE);
        BigDecimal prizeAmount = winningRule
                .map(rule -> rule.calculatePrize(availableFloat, configuration))
                .orElse(BigDecimal.ZERO);
        PayoutResult payout = payoutCalculator.calculate(prizeAmount, availableFloat, configuration.playCost());
        BigDecimal remainingFloat = availableFloat.subtract(payout.cashPayout());
        long updatedFreePlays = Math.addExact(remainingFreePlays, payout.freePlaysCredited());

        return new SpinResult(
                slots,
                outcome,
                freePlayUsed,
                amountCharged,
                prizeAmount,
                payout.cashPayout(),
                payout.freePlaysCredited(),
                updatedFreePlays,
                remainingFloat);
    }
}
