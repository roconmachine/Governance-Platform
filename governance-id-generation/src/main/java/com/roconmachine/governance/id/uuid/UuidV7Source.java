package com.roconmachine.governance.id.uuid;

import com.fasterxml.uuid.Generators;
import com.fasterxml.uuid.NoArgGenerator;

import java.util.UUID;

public class UuidV7Source implements UuidSource {

    /** Thread-safe; created once because building it (and its SecureRandom) is expensive. */
    private final NoArgGenerator generator = Generators.timeBasedEpochRandomGenerator();

    @Override
    public UUID next() {
        return generator.generate();
    }
}
