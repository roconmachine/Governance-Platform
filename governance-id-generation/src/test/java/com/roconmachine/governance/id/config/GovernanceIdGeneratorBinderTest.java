package com.roconmachine.governance.id.config;

import com.roconmachine.governance.id.generator.IdGenerator;
import com.roconmachine.governance.id.generator.IdGeneratorHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

class GovernanceIdGeneratorBinderTest {

    private IdGenerator boundGenerator;

    @AfterEach
    void cleanUp() {
        if (boundGenerator != null) {
            IdGeneratorHolder.unbind(boundGenerator);
        }
    }

    @Test
    void shouldBindGeneratorAfterPropertiesAreSet() throws Exception {
        IdGenerator generator = mock(IdGenerator.class);
        boundGenerator = generator;
        GovernanceIdGeneratorBinder binder = new GovernanceIdGeneratorBinder(generator);

        binder.afterPropertiesSet();

        assertThat(IdGeneratorHolder.get()).isSameAs(generator);
    }

    @Test
    void shouldUnbindGeneratorWhenBinderIsDestroyed() throws Exception {
        IdGenerator generator = mock(IdGenerator.class);
        boundGenerator = generator;
        GovernanceIdGeneratorBinder binder = new GovernanceIdGeneratorBinder(generator);

        binder.afterPropertiesSet();
        binder.destroy();
        boundGenerator = null;

        assertThatThrownBy(IdGeneratorHolder::get)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("No IdGenerator available");
    }

    @Test
    void shouldNotUnbindDifferentGenerator() {
        IdGenerator activeGenerator = mock(IdGenerator.class);
        IdGenerator otherGenerator = mock(IdGenerator.class);
        boundGenerator = activeGenerator;
        IdGeneratorHolder.bind(activeGenerator);

        IdGeneratorHolder.unbind(otherGenerator);

        assertThat(IdGeneratorHolder.get()).isSameAs(activeGenerator);
    }

    @Test
    void shouldRejectNullGenerator() {
        assertThatThrownBy(() -> IdGeneratorHolder.bind(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("idGenerator");
    }
}
