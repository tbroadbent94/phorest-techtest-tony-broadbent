package com.phorest.fruitmachine.dto;

import com.phorest.fruitmachine.domain.model.MachineConfiguration;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.List;

public record MachineConfigurationRequest(
        @NotNull(message = "Slot count must not be null")
        @Min(value = 3, message = "Slot count must be at least three")
        Integer slotCount,
        @NotEmpty(message = "Colours must not be null or empty")
        List<@NotBlank(message = "Colours must not contain null or blank values") String> colours,
        @NotNull(message = "Minimum adjacent matches must not be null")
        @Min(value = 2, message = "Minimum adjacent matches must be at least two")
        Integer minAdjacentMatches,
        @NotNull(message = "Play cost must not be null")
        @Positive(message = "Play cost must be greater than zero")
        BigDecimal playCost,
        @NotNull(message = "Starting float must not be null")
        @PositiveOrZero(message = "Starting float must be non-negative")
        BigDecimal startFloat
) {

    public MachineConfiguration toDomain() {
        return new MachineConfiguration(slotCount, colours, minAdjacentMatches, playCost, startFloat);
    }
}
