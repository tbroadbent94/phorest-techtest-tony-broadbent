package com.phorest.fruitmachine.domain.model;

import java.math.BigDecimal;
import java.util.List;

public record SpinResult(
        List<String> slots,
        PrizeType outcome,
        boolean freePlayUsed,
        BigDecimal amountCharged,
        BigDecimal prizeAmount,
        BigDecimal cashPayout,
        long freePlaysCredited,
        long remainingFreePlays,
        BigDecimal remainingFloat
) {

    public SpinResult {
        slots = List.copyOf(slots);
    }
}
