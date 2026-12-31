package com.roconmachine.governance.id.config;

import com.roconmachine.governance.id.generator.GenIdPopulator;
import com.roconmachine.governance.id.generator.IdGenerator;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.PriorityOrdered;

/**
 * Fills {@code @GenId} String fields of Spring beans once, before the bean is initialised.
 * <p>Implements {@link PriorityOrdered} with the highest precedence so it runs before Spring's
 * {@code CommonAnnotationBeanPostProcessor}, which is what invokes {@code @PostConstruct}; without this the
 * order is undefined and {@code @PostConstruct} could see {@code null}.
 * Prototype beans get a new id per instance.
 */

class GovernanceIdBeanPostProcessor implements BeanPostProcessor, PriorityOrdered {

    private final ObjectProvider<IdGenerator> idGenerator;

    GovernanceIdBeanPostProcessor(ObjectProvider<IdGenerator> idGenerator) {
        this.idGenerator = idGenerator;
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) {
        GenIdPopulator.populate(bean, idGenerator::getObject);
        return bean;
    }
}
