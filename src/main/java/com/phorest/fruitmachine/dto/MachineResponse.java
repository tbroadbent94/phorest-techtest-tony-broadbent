package com.phorest.fruitmachine.dto;

import com.phorest.fruitmachine.domain.model.MachineConfiguration;
import com.phorest.fruitmachine.domain.model.MachineState;

import java.math.BigDecimal;

public record MachineResponse(
        MachineConfigurationResponse configuration,
        BigDecimal currentFloat,
        long remainingFreePlays
) {

    public static MachineResponse from(MachineConfiguration configuration, MachineState state) {
        return new MachineResponse(
                MachineConfigurationResponse.from(configuration),
                state.currentFloat(),
                state.remainingFreePlays()
        );
    }
}
