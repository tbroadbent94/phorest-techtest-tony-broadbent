package com.phorest.fruitmachine.service;

import com.phorest.fruitmachine.domain.GameEngine;
import com.phorest.fruitmachine.domain.model.MachineConfiguration;
import com.phorest.fruitmachine.domain.model.MachineState;
import com.phorest.fruitmachine.domain.model.SpinResult;
import com.phorest.fruitmachine.dto.MachineConfigurationRequest;
import com.phorest.fruitmachine.dto.MachineResponse;
import com.phorest.fruitmachine.dto.SpinResponse;
import com.phorest.fruitmachine.exception.InvalidMachineConfigurationException;
import com.phorest.fruitmachine.exception.OutstandingFreePlaysException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class MachineService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MachineService.class);

    private final GameEngine gameEngine;

    private MachineConfiguration configuration;
    private MachineState state;

    public MachineService(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
        this.configuration = new MachineConfiguration(
                4,
                List.of("Black", "White", "Green", "Yellow"),
                2,
                new BigDecimal("1.00"),
                new BigDecimal("100.00")
        );
        this.state = new MachineState(
                configuration.startFloat(), 0
        );
        LOGGER.info("Machine initialised: slotCount={}, colourCount={}, minAdjacentMatches={}, playCost={}, "
                        + "startingFloat={}",
                configuration.slotCount(),
                configuration.colours().size(),
                configuration.minAdjacentMatches(),
                configuration.playCost(),
                configuration.startFloat());
    }

    public synchronized SpinResponse play() {
        SpinResult result = gameEngine.play(configuration, state);

        this.state = new MachineState(
                result.remainingFloat(),
                result.remainingFreePlays()
        );
        LOGGER.info("Play completed: outcome={}, freePlayUsed={}, amountCharged={}, prizeAmount={}, cashPayout={}, "
                        + "freePlaysCredited={}, remainingFreePlays={}, remainingFloat={}",
                result.outcome(),
                result.freePlayUsed(),
                result.amountCharged(),
                result.prizeAmount(),
                result.cashPayout(),
                result.freePlaysCredited(),
                result.remainingFreePlays(),
                result.remainingFloat());

        return SpinResponse.from(result);
    }

    public synchronized MachineResponse getMachine() {
        return MachineResponse.from(this.configuration, this.state);
    }

    public synchronized MachineResponse configure(
            MachineConfigurationRequest request) {

        MachineConfiguration machineConfiguration;
        try {
            machineConfiguration = request.toDomain();
        } catch (IllegalArgumentException exception) {
            throw new InvalidMachineConfigurationException(exception.getMessage(), exception);
        }
        if (this.state.remainingFreePlays() > 0) {
            LOGGER.warn("Machine reconfiguration rejected because {} free plays remain",
                    this.state.remainingFreePlays());
            throw new OutstandingFreePlaysException(
                    "Cannot update machine configuration when there are remaining free plays"
            );
        }

        MachineState updatedState = new MachineState(
                machineConfiguration.startFloat(), 0
        );

        this.configuration = machineConfiguration;
        this.state = updatedState;
        LOGGER.info("Machine reconfigured: slotCount={}, colourCount={}, minAdjacentMatches={}, playCost={}, "
                        + "startingFloat={}, resetFloat={}",
                configuration.slotCount(),
                configuration.colours().size(),
                configuration.minAdjacentMatches(),
                configuration.playCost(),
                configuration.startFloat(),
                state.currentFloat());

        return MachineResponse.from(this.configuration, this.state);
    }
}
