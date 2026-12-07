package com.phorest.fruitmachine.domain.rules;

import com.phorest.fruitmachine.domain.model.MachineConfiguration;
import com.phorest.fruitmachine.domain.model.PrizeType;
import com.phorest.fruitmachine.domain.model.SpinAnalysis;

import java.math.BigDecimal;
import java.util.List;

public class SmallPrizeRule implements PrizeRule {

    @Override
    public boolean matches(List<String> slots, SpinAnalysis analysis, MachineConfiguration configuration) {
        return analysis.longestConsecutiveMatch() >= configuration.minAdjacentMatches();
    }

    @Override
    public PrizeType getPrizeType() {
        return PrizeType.SMALL_PRIZE;
    }

    @Override
    public BigDecimal calculatePrize(BigDecimal currentFloat, MachineConfiguration configuration) {
        return configuration.playCost().multiply(BigDecimal.valueOf(5));
    }
}
