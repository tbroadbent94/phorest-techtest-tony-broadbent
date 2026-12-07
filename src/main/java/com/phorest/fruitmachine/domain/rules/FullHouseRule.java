package com.phorest.fruitmachine.domain.rules;

import com.phorest.fruitmachine.domain.model.MachineConfiguration;
import com.phorest.fruitmachine.domain.model.PrizeType;
import com.phorest.fruitmachine.domain.model.SpinAnalysis;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class FullHouseRule implements PrizeRule {

    @Override
    public boolean matches(List<String> slots, SpinAnalysis analysis, MachineConfiguration configuration) {
        return analysis.uniqueColourCount() == configuration.slotCount();
    }

    @Override
    public PrizeType getPrizeType() {
        return PrizeType.FULL_HOUSE;
    }

    @Override
    public BigDecimal calculatePrize(BigDecimal currentFloat, MachineConfiguration configuration) {
        return currentFloat.divide(BigDecimal.valueOf(2), 2, RoundingMode.DOWN);
    }
}
