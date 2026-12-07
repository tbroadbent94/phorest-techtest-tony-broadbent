package com.phorest.fruitmachine.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MachineConfigurationTest {

    @Test
    void constructsValidConfiguration() {
        // Arrange
        List<String> colours = List.of("Black", "White", "Green", "Yellow");

        // Act
        MachineConfiguration configuration = new MachineConfiguration(
                4, colours, 2, new BigDecimal("1.00"), new BigDecimal("100.00"));

        // Assert
        assertEquals(4, configuration.slotCount());
        assertEquals(colours, configuration.colours());
        assertEquals(2, configuration.minAdjacentMatches());
        assertEquals(new BigDecimal("1.00"), configuration.playCost());
        assertEquals(new BigDecimal("100.00"), configuration.startFloat());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 2})
    void rejectsSlotCountsBelowThree(int slotCount) {
        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new MachineConfiguration(slotCount, validColours(), 2, new BigDecimal("1.00"), BigDecimal.ZERO));

        // Assert
        assertEquals("Slot count must be at least three", exception.getMessage());
    }

    @ParameterizedTest
    @MethodSource("nullAndEmptyColourCollections")
    void rejectsNullOrEmptyColourCollections(List<String> colours) {
        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new MachineConfiguration(3, colours, 2, new BigDecimal("1.00"), BigDecimal.ZERO));

        // Assert
        assertEquals("Colours must not be null or empty", exception.getMessage());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void rejectsNullOrBlankIndividualColours(String invalidColour) {
        // Arrange
        List<String> colours = new ArrayList<>(List.of("Black", "White", "Green"));
        colours.set(1, invalidColour);

        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new MachineConfiguration(3, colours, 2, new BigDecimal("1.00"), BigDecimal.ZERO));

        // Assert
        assertEquals("Colours must not contain null or blank values", exception.getMessage());
    }

    @ParameterizedTest
    @MethodSource("duplicateColourCollections")
    void rejectsDuplicateColoursRegardlessOfCasingOrSurroundingWhitespace(List<String> colours) {
        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new MachineConfiguration(3, colours, 2, new BigDecimal("1.00"), BigDecimal.ZERO));

        // Assert
        assertEquals("Colours must be unique", exception.getMessage());
    }

    @Test
    void normalisesSurroundingWhitespaceWhilePreservingDisplayCasing() {
        // Arrange
        List<String> colours = List.of(" Black ", "WHITE", "Green");

        // Act
        MachineConfiguration configuration = new MachineConfiguration(
                3, colours, 2, new BigDecimal("1.00"), BigDecimal.ZERO);

        // Assert
        assertEquals(List.of("Black", "WHITE", "Green"), configuration.colours());
    }

    @Test
    void rejectsFewerUniqueColoursThanSlots() {
        // Arrange
        List<String> colours = List.of("Black", "White", "Green");

        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new MachineConfiguration(4, colours, 2, new BigDecimal("1.00"), BigDecimal.ZERO));

        // Assert
        assertEquals("The number of unique colours must be at least the slot count", exception.getMessage());
    }

    @Test
    void acceptsMinimumAndMaximumValidAdjacentMatchThresholds() {
        // Act
        MachineConfiguration minimum = new MachineConfiguration(
                4, fourColours(), 2, new BigDecimal("1.00"), BigDecimal.ZERO);
        MachineConfiguration maximum = new MachineConfiguration(
                4, fourColours(), 3, new BigDecimal("1.00"), BigDecimal.ZERO);

        // Assert
        assertEquals(2, minimum.minAdjacentMatches());
        assertEquals(3, maximum.minAdjacentMatches());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 4, 5})
    void rejectsAdjacentMatchThresholdOutsideValidRange(int minAdjacentMatches) {
        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new MachineConfiguration(4, fourColours(), minAdjacentMatches,
                        new BigDecimal("1.00"), BigDecimal.ZERO));

        // Assert
        assertEquals("Minimum adjacent matches must be at least two and less than the slot count",
                exception.getMessage());
    }

    @ParameterizedTest
    @MethodSource("invalidPlayCosts")
    void rejectsNullZeroOrNegativePlayCosts(BigDecimal playCost, String expectedMessage) {
        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new MachineConfiguration(3, validColours(), 2, playCost, BigDecimal.ZERO));

        // Assert
        assertEquals(expectedMessage, exception.getMessage());
    }

    @ParameterizedTest
    @MethodSource("invalidStartingFloats")
    void rejectsNullOrNegativeStartingFloat(BigDecimal startFloat, String expectedMessage) {
        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new MachineConfiguration(3, validColours(), 2, new BigDecimal("1.00"), startFloat));

        // Assert
        assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    void acceptsZeroStartingFloat() {
        // Act
        MachineConfiguration configuration = new MachineConfiguration(
                3, validColours(), 2, new BigDecimal("1.00"), BigDecimal.ZERO);

        // Assert
        assertEquals(BigDecimal.ZERO, configuration.startFloat());
    }

    @ParameterizedTest
    @MethodSource("monetaryValuesWithExcessPrecision")
    void rejectsMonetaryValuesWithMoreThanTwoDecimalPlaces(BigDecimal playCost, BigDecimal startFloat) {
        // Act
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new MachineConfiguration(3, validColours(), 2, playCost, startFloat));

        // Assert
        assertEquals("Monetary values must not exceed two decimal places", exception.getMessage());
    }

    @Test
    void defensivelyCopiesOriginalColourCollection() {
        // Arrange
        List<String> colours = new ArrayList<>(validColours());
        MachineConfiguration configuration = new MachineConfiguration(
                3, colours, 2, new BigDecimal("1.00"), BigDecimal.ZERO);

        // Act
        colours.set(0, "Purple");

        // Assert
        assertEquals(List.of("Black", "White", "Green"), configuration.colours());
    }

    @Test
    void exposesAnImmutableColourCollection() {
        // Arrange
        MachineConfiguration configuration = new MachineConfiguration(
                3, validColours(), 2, new BigDecimal("1.00"), BigDecimal.ZERO);

        // Act
        assertThrows(
                UnsupportedOperationException.class,
                () -> configuration.colours().add("Purple")
        );
    }

    private static Stream<Arguments> nullAndEmptyColourCollections() {
        return Stream.of(Arguments.of((List<String>) null), Arguments.of(List.<String>of()));
    }

    private static Stream<Arguments> duplicateColourCollections() {
        return Stream.of(
                Arguments.of(List.of("Black", "Black", "White", "Green")),
                Arguments.of(List.of("Black", "black", "White", "Green")),
                Arguments.of(List.of("Black", " Black ", "White", "Green"))
        );
    }

    private static Stream<Arguments> invalidPlayCosts() {
        return Stream.of(
                Arguments.of(null, "Play cost must not be null"),
                Arguments.of(BigDecimal.ZERO, "Play cost must be greater than zero"),
                Arguments.of(new BigDecimal("-0.01"), "Play cost must be greater than zero")
        );
    }

    private static Stream<Arguments> invalidStartingFloats() {
        return Stream.of(
                Arguments.of(null, "Starting float must not be null"),
                Arguments.of(new BigDecimal("-0.01"), "Starting float must be non-negative")
        );
    }

    private static Stream<Arguments> monetaryValuesWithExcessPrecision() {
        return Stream.of(
                Arguments.of(new BigDecimal("1.001"), BigDecimal.ZERO),
                Arguments.of(new BigDecimal("1.00"), new BigDecimal("0.001"))
        );
    }

    private static List<String> validColours() {
        return List.of("Black", "White", "Green");
    }

    private static List<String> fourColours() {
        return List.of("Black", "White", "Green", "Yellow");
    }
}
