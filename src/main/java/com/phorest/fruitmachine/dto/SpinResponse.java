package com.phorest.fruitmachine.dto;

import com.phorest.fruitmachine.domain.model.PrizeType;
import com.phorest.fruitmachine.domain.model.SpinResult;

import java.math.BigDecimal;
import java.util.List;

public record SpinResponse(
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

    public static SpinResponse from(SpinResult result) {
        return new SpinResponse(
                result.slots(),
                result.outcome(),
                result.freePlayUsed(),
                result.amountCharged(),
                result.prizeAmount(),
                result.cashPayout(),
                result.freePlaysCredited(),
                result.remainingFreePlays(),
                result.remainingFloat()
        );
    }
}
