package com.phorest.fruitmachine.domain.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public record MachineConfiguration(
        int slotCount,
        List<String> colours,
        int minAdjacentMatches,
        BigDecimal playCost,
        BigDecimal startFloat
) {

    public MachineConfiguration {
        require(slotCount >= 3, "Slot count must be at least three");
        require(colours != null && !colours.isEmpty(), "Colours must not be null or empty");

        List<String> normalisedColours = new ArrayList<>(colours.size());
        Set<String> uniqueColours = new HashSet<>();
        for (String colour : colours) {
            require(colour != null, "Colours must not contain null or blank values");

            String normalisedColour = colour.strip();
            require(!normalisedColour.isEmpty(), "Colours must not contain null or blank values");
            require(uniqueColours.add(normalisedColour.toLowerCase(Locale.ROOT)), "Colours must be unique");
            normalisedColours.add(normalisedColour);
        }
        require(uniqueColours.size() >= slotCount,
                "The number of unique colours must be at least the slot count");
        require(minAdjacentMatches >= 2 && minAdjacentMatches < slotCount,
                "Minimum adjacent matches must be at least two and less than the slot count");
        require(playCost != null, "Play cost must not be null");
        require(playCost.signum() > 0, "Play cost must be greater than zero");
        validateScale(playCost);
        require(startFloat != null, "Starting float must not be null");
        require(startFloat.signum() >= 0, "Starting float must be non-negative");
        validateScale(startFloat);

        colours = List.copyOf(normalisedColours);
    }

    private static void validateScale(BigDecimal amount) {
        require(amount.scale() <= 2, "Monetary values must not exceed two decimal places");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }
}
