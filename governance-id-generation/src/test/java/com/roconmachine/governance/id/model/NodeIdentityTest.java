package com.roconmachine.governance.id.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NodeIdentityTest {

    @Test
    void acceptsExactlyFourCharacterStrings() {
        assertThat(new NodeIdentity("0042", "0003")).isNotNull();
        assertThat(new NodeIdentity("ordr", "no_a")).isNotNull();
    }

    @Test
    void rejectsInvalidServiceId() {
        assertThatThrownBy(() -> new NodeIdentity(null, "0001")).isInstanceOf(GovernanceIdConfigurationException.class);
        assertThatThrownBy(() -> new NodeIdentity("", "0001")).isInstanceOf(GovernanceIdConfigurationException.class);
        assertThatThrownBy(() -> new NodeIdentity("123", "0001")).isInstanceOf(GovernanceIdConfigurationException.class);
        assertThatThrownBy(() -> new NodeIdentity("12345", "0001")).isInstanceOf(GovernanceIdConfigurationException.class);
        assertThatThrownBy(() -> new NodeIdentity("a b ", "0001")).isInstanceOf(GovernanceIdConfigurationException.class);
        assertThatThrownBy(() -> new NodeIdentity("a-bc", "0001")).isInstanceOf(GovernanceIdConfigurationException.class);
    }

    @Test
    void rejectsInvalidInstanceId() {
        assertThatThrownBy(() -> new NodeIdentity("0001", null)).isInstanceOf(GovernanceIdConfigurationException.class);
        assertThatThrownBy(() -> new NodeIdentity("0001", "    ")).isInstanceOf(GovernanceIdConfigurationException.class);
        assertThatThrownBy(() -> new NodeIdentity("0001", "1")).isInstanceOf(GovernanceIdConfigurationException.class);
        assertThatThrownBy(() -> new NodeIdentity("0001", "12345")).isInstanceOf(GovernanceIdConfigurationException.class);
        assertThatThrownBy(() -> new NodeIdentity("0001", "a\tbc")).isInstanceOf(GovernanceIdConfigurationException.class);
        assertThatThrownBy(() -> new NodeIdentity("0001", "a-bc")).isInstanceOf(GovernanceIdConfigurationException.class);
    }
}
