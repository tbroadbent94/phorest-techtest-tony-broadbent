package com.phorest.fruitmachine.domain;

import com.phorest.fruitmachine.domain.model.SpinAnalysis;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SpinAnalyserTest {

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("spinAnalysisScenarios")
    void analysesSpin(String scenario, List<String> slots, int expectedUniqueColours, int expectedLongestMatch) {
        SpinAnalysis analysis = new SpinAnalyser().analyse(slots);

        assertEquals(expectedUniqueColours, analysis.uniqueColourCount());
        assertEquals(expectedLongestMatch, analysis.longestConsecutiveMatch());
    }

    @Test
    void rejectsNullSlots() {
        SpinAnalyser analyser = new SpinAnalyser();

        assertThrows(NullPointerException.class, () -> analyser.analyse(null));
    }

    @Test
    void rejectsEmptySlots() {
        SpinAnalyser analyser = new SpinAnalyser();

        assertThrows(IllegalArgumentException.class, () -> analyser.analyse(List.of()));
    }

    @Test
    void analysesMinimumSupportedSlotCount() {
        SpinAnalysis analysis = new SpinAnalyser().analyse(List.of("Black", "White", "Green"));

        assertEquals(3, analysis.uniqueColourCount());
        assertEquals(1, analysis.longestConsecutiveMatch());
    }

    @Test
    void analysesLargeSpinWithDistinctColours() {
        List<String> slots = IntStream.range(0, 1_000)
                .mapToObj(index -> "Colour" + index)
                .toList();

        SpinAnalysis analysis = new SpinAnalyser().analyse(slots);

        assertEquals(1_000, analysis.uniqueColourCount());
        assertEquals(1, analysis.longestConsecutiveMatch());
    }

    @Test
    void analysesLargeSpinWithConsecutiveMatches() {
        List<String> slots = new ArrayList<>(1_000);
        IntStream.range(0, 500).mapToObj(index -> "Colour" + index).forEach(slots::add);
        IntStream.range(0, 500).forEach(index -> slots.add("Jackpot"));

        SpinAnalysis analysis = new SpinAnalyser().analyse(slots);

        assertEquals(501, analysis.uniqueColourCount());
        assertEquals(500, analysis.longestConsecutiveMatch());
    }

    @Test
    void analysesLargeSpinWithAllIdenticalColours() {
        List<String> slots = Collections.nCopies(1_000, "Black");

        SpinAnalysis analysis = new SpinAnalyser().analyse(slots);

        assertEquals(1, analysis.uniqueColourCount());
        assertEquals(1_000, analysis.longestConsecutiveMatch());
    }

    @Test
    void doesNotRetainStateBetweenAnalyses() {
        SpinAnalyser analyser = new SpinAnalyser();

        SpinAnalysis firstAnalysis = analyser.analyse(List.of("Black", "Black", "Black", "Black"));
        SpinAnalysis secondAnalysis = analyser.analyse(List.of("Black", "White", "Green", "Yellow"));
        SpinAnalysis thirdAnalysis = analyser.analyse(List.of("Black", "White", "White", "Green"));

        assertAnalysis(firstAnalysis, 1, 4);
        assertAnalysis(secondAnalysis, 4, 1);
        assertAnalysis(thirdAnalysis, 3, 2);
    }

    private static Stream<Arguments> spinAnalysisScenarios() {
        return Stream.of(
                Arguments.of("all colours match", List.of("Black", "Black", "Black", "Black"), 1, 4),
                Arguments.of("all colours differ", List.of("Black", "White", "Green", "Yellow"), 4, 1),
                Arguments.of("matching run at start", List.of("Black", "Black", "White", "Green"), 3, 2),
                Arguments.of("matching run at end", List.of("Black", "White", "Green", "Green"), 3, 2),
                Arguments.of("matching run in middle", List.of("Black", "White", "White", "Green"), 3, 2),
                Arguments.of("three-colour matching run", List.of("Black", "White", "White", "White", "Green"), 3, 3),
                Arguments.of("first and last colours are not adjacent", List.of("Black", "White", "Green", "Black"), 3, 1),
                Arguments.of("separate matching runs", List.of("Black", "Black", "White", "Black", "Black"), 2, 2),
                Arguments.of("longer run at start", List.of("Black", "Black", "Black", "White", "White"), 2, 3),
                Arguments.of("longer run at end", List.of("Black", "Black", "White", "White", "White"), 2, 3),
                Arguments.of("alternating colours", List.of("Black", "White", "Black", "White"), 2, 1)
        );
    }

    private static void assertAnalysis(SpinAnalysis analysis, int expectedUniqueColours, int expectedLongestMatch) {
        assertEquals(expectedUniqueColours, analysis.uniqueColourCount());
        assertEquals(expectedLongestMatch, analysis.longestConsecutiveMatch());
    }
}
