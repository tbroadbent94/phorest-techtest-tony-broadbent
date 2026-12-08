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
        require(slots != null && !slots.isEmpty(), "Slots must not be null or empty");
        slots = List.copyOf(slots);
        require(outcome != null, "Outcome must not be null");
        requireMonetaryValue(amountCharged, "Amount charged");
        requireMonetaryValue(prizeAmount, "Prize amount");
        requireMonetaryValue(cashPayout, "Cash payout");
        requireMonetaryValue(remainingFloat, "Remaining float");
        require(freePlaysCredited >= 0, "Free plays credited must be non-negative");
        require(remainingFreePlays >= 0, "Remaining free plays must be non-negative");
        require(cashPayout.compareTo(prizeAmount) <= 0, "Cash payout must not exceed prize amount");

        if (freePlayUsed) {
            require(amountCharged.signum() == 0, "Free plays must not be charged");
        } else {
            require(amountCharged.signum() > 0, "Paid plays must have a positive amount charged");
        }

        require(freePlaysCredited <= remainingFreePlays,
                "Free plays credited must not exceed remaining free plays");

        if (outcome == PrizeType.NO_PRIZE) {
            require(prizeAmount.signum() == 0 && cashPayout.signum() == 0 && freePlaysCredited == 0,
                    "No-prize outcomes must have zero prize amount, cash payout and free plays credited");
        }
    }

    private static void requireMonetaryValue(BigDecimal value, String name) {
        require(value != null, name + " must not be null");
        require(value.signum() >= 0, name + " must be non-negative");
        require(value.scale() <= 2, name + " must not exceed two decimal places");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }
}
