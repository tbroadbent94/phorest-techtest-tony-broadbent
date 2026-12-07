package com.phorest.fruitmachine.domain.model;

import java.math.BigDecimal;

public record MachineState(
        BigDecimal currentFloat,
        long remainingFreePlays
) {

    public MachineState {
        require(currentFloat != null, "Current float must not be null");
        require(currentFloat.signum() >= 0, "Current float must be non-negative");
        require(currentFloat.scale() <= 2, "Current float must not exceed two decimal places");
        require(remainingFreePlays >= 0, "Remaining free plays must be non-negative");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }
}
