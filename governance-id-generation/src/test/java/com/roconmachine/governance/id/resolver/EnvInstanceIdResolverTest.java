package com.roconmachine.governance.id.resolver;

import com.roconmachine.governance.id.model.GovernanceIdConfigurationException;
import org.junit.jupiter.api.Test;

import java.util.function.UnaryOperator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EnvInstanceIdResolverTest {

    private static EnvInstanceIdResolver resolver(String value, MissingInstancePolicy policy) {
        UnaryOperator<String> env = name -> "INSTANCE_ID".equals(name) ? value : null;
        return new EnvInstanceIdResolver("INSTANCE_ID", policy, env);
    }

    @Test
    void returnsTrimmedString() {
        assertThat(resolver(" 0007 ", MissingInstancePolicy.FAIL_FAST).resolve()).isEqualTo("0007");
        assertThat(resolver("007a", MissingInstancePolicy.FAIL_FAST).resolve()).isEqualTo("007a");
        assertThat(resolver("no_a", MissingInstancePolicy.FAIL_FAST).resolve()).isEqualTo("no_a");
    }

    @Test
    void failFastOnMissingOrBlank() {
        assertThatThrownBy(() -> resolver(null, MissingInstancePolicy.FAIL_FAST).resolve())
                .isInstanceOf(GovernanceIdConfigurationException.class).hasMessageContaining("INSTANCE_ID");
        assertThatThrownBy(() -> resolver("", MissingInstancePolicy.FAIL_FAST).resolve())
                .isInstanceOf(GovernanceIdConfigurationException.class);
        assertThatThrownBy(() -> resolver("   ", MissingInstancePolicy.FAIL_FAST).resolve())
                .isInstanceOf(GovernanceIdConfigurationException.class);
    }

    @Test
    void rejectsWrongLengthWhitespaceAndSeparator() {
        assertThatThrownBy(() -> resolver("a b ", MissingInstancePolicy.FAIL_FAST).resolve())
                .isInstanceOf(GovernanceIdConfigurationException.class);
        assertThatThrownBy(() -> resolver("a-bc", MissingInstancePolicy.FAIL_FAST).resolve())
                .isInstanceOf(GovernanceIdConfigurationException.class);
    }

    @Test
    void rejectsWrongLength() {
        assertThatThrownBy(() -> resolver("123", MissingInstancePolicy.FAIL_FAST).resolve())
                .isInstanceOf(GovernanceIdConfigurationException.class);
        assertThatThrownBy(() -> resolver("12345", MissingInstancePolicy.FAIL_FAST).resolve())
                .isInstanceOf(GovernanceIdConfigurationException.class);
    }

    @Test
    void randomFallbackProducesNonBlankString() {
        for (int i = 0; i < 200; i++) {
            assertThat(resolver(null, MissingInstancePolicy.RANDOM).resolve()).hasSize(4).containsOnlyDigits();
        }
    }
}
