package com.roconmachine.governance.id.generator;

import com.roconmachine.governance.id.model.GovernanceId;
import com.roconmachine.governance.id.model.NodeIdentity;
import com.roconmachine.governance.id.uuid.UuidSource;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GovernanceIdGeneratorTest {

    private static final UUID FIXED = UUID.fromString("018f3c2a-7b1e-7c4d-9a2b-3e5f6a7b8c9d");

    @Test
    void concatenatesServiceInstanceAndUuid() {
        UuidSource fixed = () -> FIXED;
        GovernanceIdGenerator gen = new GovernanceIdGenerator(new NodeIdentity("0042", "0003"), fixed);

        assertThat(gen.nextIdAsString()).isEqualTo("0042-0003-" + FIXED);
        assertThat(gen.nextIdAsString()).isEqualTo(gen.nextId().toString());

        GovernanceId id = gen.nextId();
        assertThat(id.serviceId()).isEqualTo("0042");
        assertThat(id.instanceId()).isEqualTo("0003");
        assertThat(id.uuid()).isEqualTo(FIXED);
    }

    @Test
    void callsTheUuidSourceOncePerId() {
        int[] calls = {0};
        GovernanceIdGenerator gen = new GovernanceIdGenerator(new NodeIdentity("0001", "0001"),
                () -> {
                    calls[0]++;
                    return UUID.randomUUID();
                });
        gen.nextId();
        gen.nextIdAsString();
        assertThat(calls[0]).isEqualTo(2);
    }
}
