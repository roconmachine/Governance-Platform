package com.roconmachine.governance.id.config;

import com.roconmachine.governance.id.generator.IdGenerator;
import com.roconmachine.governance.id.generator.IdGeneratorHolder;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;

/** Makes the Spring-managed {@link IdGenerator} reachable for the {@code @GenId} entity listener. */
class GovernanceIdGeneratorBinder implements InitializingBean, DisposableBean {

    private final IdGenerator idGenerator;

    GovernanceIdGeneratorBinder(IdGenerator idGenerator) {
        this.idGenerator = idGenerator;
    }

    @Override
    public void afterPropertiesSet() {
        IdGeneratorHolder.bind(idGenerator);
    }

    @Override
    public void destroy() {
        IdGeneratorHolder.unbind(idGenerator);
    }
}
