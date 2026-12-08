package com.phorest.fruitmachine.domain.model;

import java.math.BigDecimal;

public record PayoutResult(
        BigDecimal cashPayout,
        long freePlaysCredited
) {

    public PayoutResult {
        require(cashPayout != null, "Cash payout must not be null");
        require(cashPayout.signum() >= 0, "Cash payout must be non-negative");
        require(cashPayout.scale() <= 2, "Cash payout must not exceed two decimal places");
        require(freePlaysCredited >= 0, "Free plays credited must be non-negative");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }
}
