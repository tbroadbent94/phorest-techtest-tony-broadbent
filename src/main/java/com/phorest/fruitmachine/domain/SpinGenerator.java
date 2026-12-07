package com.phorest.fruitmachine.domain;

import com.phorest.fruitmachine.domain.model.MachineConfiguration;

import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;

public class SpinGenerator {

    private final RandomGenerator random;

    public SpinGenerator(RandomGenerator random) {
        this.random = Objects.requireNonNull(random);
    }

    public List<String> generate(MachineConfiguration configuration) {
        Objects.requireNonNull(configuration, "configuration must not be null");
        List<String> colours = configuration.colours();

        return random.ints(configuration.slotCount(), 0, colours.size())
                .mapToObj(colours::get)
                .toList();
    }
}
