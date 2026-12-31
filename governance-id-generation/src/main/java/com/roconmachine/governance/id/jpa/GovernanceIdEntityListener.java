package com.roconmachine.governance.id.jpa;

import com.roconmachine.governance.id.generator.GenIdPopulator;
import com.roconmachine.governance.id.generator.IdGeneratorHolder;
import jakarta.persistence.PrePersist;

/**
 * Standard JPA entity listener (no provider-specific API). Fills every empty
 * {@link com.roconmachine.governance.id.annotation.GenId} field before the entity is inserted.
 */
public class GovernanceIdEntityListener {

    @PrePersist
    public void generate(Object entity) {
        GenIdPopulator.populate(entity, IdGeneratorHolder::get);
    }
    
}
