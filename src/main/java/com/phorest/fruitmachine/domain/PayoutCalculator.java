package com.phorest.fruitmachine.domain;

import com.phorest.fruitmachine.domain.model.PayoutResult;

import java.math.BigDecimal;

public class PayoutCalculator {

    public PayoutResult calculate(
            BigDecimal prizeAmount,
            BigDecimal availableFloat,
            BigDecimal playCost) {
        validateNonNegativeAmount(prizeAmount, "Prize amount");
        validateNonNegativeAmount(availableFloat, "Available float");
        validatePositiveAmount(playCost, "Play cost");

        BigDecimal cashPayout = prizeAmount.min(availableFloat);
        BigDecimal shortfall = prizeAmount.subtract(cashPayout);
        long freePlaysCredited = shortfall.divideToIntegralValue(playCost).longValueExact();

        return new PayoutResult(cashPayout, freePlaysCredited);
    }

    private static void validateNonNegativeAmount(BigDecimal amount, String fieldName) {
        require(amount != null, fieldName + " must not be null");
        require(amount.signum() >= 0, fieldName + " must be non-negative");
        validateScale(amount, fieldName);
    }

    private static void validatePositiveAmount(BigDecimal amount, String fieldName) {
        require(amount != null, fieldName + " must not be null");
        require(amount.signum() > 0, fieldName + " must be greater than zero");
        validateScale(amount, fieldName);
    }

    private static void validateScale(BigDecimal amount, String fieldName) {
        require(amount.scale() <= 2, fieldName + " must not exceed two decimal places");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }
}
