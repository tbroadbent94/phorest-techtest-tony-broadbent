package com.phorest.fruitmachine.domain;

import com.phorest.fruitmachine.domain.model.MachineConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;
import java.util.random.RandomGenerator;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SpinGeneratorTest {

    @ParameterizedTest
    @ValueSource(ints = {3, 4, 10})
    void generatesTheConfiguredNumberOfSlots(int slotCount) {
        RandomGenerator random = mock(RandomGenerator.class);
        MachineConfiguration configuration = configuration(slotCount, colours(slotCount));
        when(random.ints(slotCount, 0, slotCount)).thenReturn(IntStream.range(0, slotCount));

        List<String> slots = new SpinGenerator(random).generate(configuration);

        assertEquals(slotCount, slots.size());
        verify(random).ints(slotCount, 0, slotCount);
    }

    @Test
    void returnsOnlyConfiguredColours() {
        RandomGenerator random = mock(RandomGenerator.class);
        List<String> colours = List.of("Black", "White", "Green", "Yellow");
        when(random.ints(4, 0, 4)).thenReturn(IntStream.of(3, 1, 1, 0));

        List<String> slots = new SpinGenerator(random).generate(configuration(4, colours));

        assertTrue(slots.stream().allMatch(colours::contains));
    }

    @Test
    void mapsGeneratedIndexesToColoursInOrder() {
        RandomGenerator random = mock(RandomGenerator.class);
        MachineConfiguration configuration = configuration(4, List.of("Black", "White", "Green", "Yellow"));
        when(random.ints(4, 0, 4)).thenReturn(IntStream.of(2, 0, 3, 1));

        List<String> slots = new SpinGenerator(random).generate(configuration);

        assertIterableEquals(List.of("Green", "Black", "Yellow", "White"), slots);
    }

    @Test
    void permitsRepeatedColours() {
        RandomGenerator random = mock(RandomGenerator.class);
        MachineConfiguration configuration = configuration(4, List.of("Black", "White", "Green", "Yellow"));
        when(random.ints(4, 0, 4)).thenReturn(IntStream.of(1, 1, 1, 1));

        List<String> slots = new SpinGenerator(random).generate(configuration);

        assertIterableEquals(List.of("White", "White", "White", "White"), slots);
    }

    @Test
    void supportsConfigurationsWithMoreColoursThanSlots() {
        RandomGenerator random = mock(RandomGenerator.class);
        List<String> colours = List.of("Black", "White", "Green", "Yellow", "Purple");
        when(random.ints(3, 0, 5)).thenReturn(IntStream.of(4, 3, 0));

        List<String> slots = new SpinGenerator(random).generate(configuration(3, colours));

        assertIterableEquals(List.of("Purple", "Yellow", "Black"), slots);
    }

    @Test
    void supportsLargerConfigurations() {
        RandomGenerator random = mock(RandomGenerator.class);
        List<String> colours = colours(250);
        when(random.ints(100, 0, 250)).thenReturn(IntStream.range(150, 250));

        List<String> slots = new SpinGenerator(random).generate(configuration(100, colours));

        assertEquals(100, slots.size());
        assertEquals("Colour150", slots.getFirst());
        assertEquals("Colour249", slots.getLast());
    }

    @Test
    void rejectsNullConfiguration() {
        SpinGenerator generator = new SpinGenerator(mock(RandomGenerator.class));

        NullPointerException exception = assertThrows(NullPointerException.class, () -> generator.generate(null));

        assertEquals("configuration must not be null", exception.getMessage());
    }

    @Test
    void rejectsNullRandomGenerator() {
        assertThrows(NullPointerException.class, () -> new SpinGenerator(null));
    }

    @Test
    void returnsAnImmutableCollection() {
        RandomGenerator random = mock(RandomGenerator.class);
        when(random.ints(3, 0, 3)).thenReturn(IntStream.of(0, 1, 2));

        List<String> slots = new SpinGenerator(random).generate(configuration(3, colours(3)));

        assertThrows(UnsupportedOperationException.class, () -> slots.add("Purple"));
    }

    @Test
    void generatesGuaranteedValidSlotsWithSecureRandom() {
        MachineConfiguration configuration = configuration(100, colours(100));

        List<String> slots = new SpinGenerator(new SecureRandom()).generate(configuration);

        assertEquals(100, slots.size());
        assertTrue(slots.stream().allMatch(configuration.colours()::contains));
    }

    private static MachineConfiguration configuration(int slotCount, List<String> colours) {
        return new MachineConfiguration(slotCount, colours, 2, new BigDecimal("1.00"), BigDecimal.ZERO);
    }

    private static List<String> colours(int count) {
        return IntStream.range(0, count).mapToObj(index -> "Colour" + index).toList();
    }
}
