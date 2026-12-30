package com.roconmachine.governance.id.model;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GovernanceIdTest {

    private static final UUID UUID_1 = UUID.fromString("018f3c2a-7b1e-7c4d-9a2b-3e5f6a7b8c9d");

    @Test
    void defaultFormatIsDashSeparated() {
        assertThat(new GovernanceId("0042", "0003", UUID_1).toString())
                .isEqualTo("0042-0003-018f3c2a-7b1e-7c4d-9a2b-3e5f6a7b8c9d");
        assertThat(new GovernanceId("ordr", "0002", UUID_1).toString())
                .isEqualTo("ordr-0002-018f3c2a-7b1e-7c4d-9a2b-3e5f6a7b8c9d");
    }

    @Test
    void idRejectsBlankOrNullParts() {
        assertThatThrownBy(() -> new GovernanceId("", "0000", UUID_1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new GovernanceId("0001", null, UUID_1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new GovernanceId("1 2 ", "0000", UUID_1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new GovernanceId("ab-c", "0000", UUID_1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new GovernanceId("123", "0000", UUID_1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new GovernanceId("0001", "12345", UUID_1)).isInstanceOf(IllegalArgumentException.class);
    }
}
