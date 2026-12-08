package com.phorest.fruitmachine.dto;

import com.phorest.fruitmachine.domain.model.MachineConfiguration;

import java.math.BigDecimal;
import java.util.List;

public record MachineConfigurationResponse(
        int slotCount,
        List<String> colours,
        int minAdjacentMatches,
        BigDecimal playCost,
        BigDecimal startFloat
) {

    public static MachineConfigurationResponse from(MachineConfiguration configuration) {
        return new MachineConfigurationResponse(
                configuration.slotCount(),
                configuration.colours(),
                configuration.minAdjacentMatches(),
                configuration.playCost(),
                configuration.startFloat()
        );
    }
}
