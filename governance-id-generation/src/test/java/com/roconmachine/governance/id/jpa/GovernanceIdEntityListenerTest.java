package com.roconmachine.governance.id.jpa;

import com.roconmachine.governance.id.annotation.GenId;
import com.roconmachine.governance.id.generator.GovernanceIdGenerator;
import com.roconmachine.governance.id.generator.IdGenerator;
import com.roconmachine.governance.id.generator.IdGeneratorHolder;
import com.roconmachine.governance.id.model.GovernanceIdConfigurationException;
import com.roconmachine.governance.id.model.NodeIdentity;
import com.roconmachine.governance.id.uuid.UuidV7Source;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GovernanceIdEntityListenerTest {

    private final GovernanceIdEntityListener listener = new GovernanceIdEntityListener();
    private IdGenerator generator;

    static class Base {
        @GenId
        String id;
    }

    static class Entity extends Base {
        @GenId
        String other;
    }

    static class BadEntity {
        @GenId
        Long id;
    }

    @BeforeEach
    void bind() {
        generator = new GovernanceIdGenerator(new NodeIdentity("0042", "0003"), new UuidV7Source());
        IdGeneratorHolder.bind(generator);
    }

    @AfterEach
    void unbind() {
        IdGeneratorHolder.unbind(generator);
    }

    @Test
    void fillsEmptyGenIdFieldsIncludingInherited() {
        Entity entity = new Entity();
        listener.generate(entity);
        assertThat(entity.id).matches("0042-0003-[0-9a-f-]{36}");
        assertThat(entity.other).matches("0042-0003-[0-9a-f-]{36}");
    }

    @Test
    void keepsExistingValue() {
        Entity entity = new Entity();
        entity.id = "keep";
        listener.generate(entity);
        assertThat(entity.id).isEqualTo("keep");
    }

    @Test
    void rejectsNonStringField() {
        assertThatThrownBy(() -> listener.generate(new BadEntity()))
                .isInstanceOf(GovernanceIdConfigurationException.class);
    }
}
