package com.phorest.fruitmachine.domain;

import com.phorest.fruitmachine.domain.model.SpinAnalysis;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class SpinAnalyser {

    /**
     * Analyses a non-empty slot sequence whose elements are non-null colours.
     *
     * @param slots generated slots to analyse
     * @return unique-colour and longest-consecutive-match statistics
     * @throws NullPointerException if {@code slots} is null
     * @throws IllegalArgumentException if {@code slots} is empty
     */
    public SpinAnalysis analyse(List<String> slots) {
        Objects.requireNonNull(slots, "slots must not be null");
        if (slots.isEmpty()) {
            throw new IllegalArgumentException("Slots must not be empty");
        }

        Set<String> uniqueColours = new HashSet<>();
        String previousColour = null;
        int currentConsecutiveMatches = 0;
        int longestConsecutiveMatch = 0;

        for (String colour : slots) {
            uniqueColours.add(colour);

            currentConsecutiveMatches = colour.equals(previousColour)
                    ? currentConsecutiveMatches + 1
                    : 1;

            longestConsecutiveMatch = Math.max(
                    longestConsecutiveMatch, currentConsecutiveMatches);
            previousColour = colour;
        }

        return new SpinAnalysis(uniqueColours.size(), longestConsecutiveMatch);
    }
}
