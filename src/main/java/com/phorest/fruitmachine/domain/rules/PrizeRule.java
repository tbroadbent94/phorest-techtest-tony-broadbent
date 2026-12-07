package com.phorest.fruitmachine.domain.rules;

import com.phorest.fruitmachine.domain.model.MachineConfiguration;
import com.phorest.fruitmachine.domain.model.PrizeType;
import com.phorest.fruitmachine.domain.model.SpinAnalysis;

import java.math.BigDecimal;
import java.util.List;

public interface PrizeRule {

    boolean matches(
            List<String> slots,
            SpinAnalysis analysis,
            MachineConfiguration configuration);

    PrizeType getPrizeType();

    BigDecimal calculatePrize(
            BigDecimal currentFloat,
            MachineConfiguration configuration);
}
