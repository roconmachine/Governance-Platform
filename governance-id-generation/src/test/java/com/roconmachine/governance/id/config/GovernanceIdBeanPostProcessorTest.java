package com.roconmachine.governance.id.config;

import com.roconmachine.governance.id.annotation.GenId;
import com.roconmachine.governance.id.generator.IdGenerator;
import com.roconmachine.governance.id.model.GovernanceId;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

class GovernanceIdBeanPostProcessorTest {

    private AnnotationConfigApplicationContext context;

    @BeforeEach
    void setUp() {
        LifecycleTestConfig.ID_SEQUENCE.set(0);
        context = new AnnotationConfigApplicationContext(LifecycleTestConfig.class);
    }

    @AfterEach
    void tearDown() {
        if (context != null) {
            context.close();
        }
    }

    @Test
    void shouldPopulateIdBeforeInitializingBeanCallback() {
        LifecycleBean bean = context.getBean(LifecycleBean.class);

        assertThat(bean.getId()).startsWith("generated-");
        assertThat(bean.getIdObservedDuringInitialization()).isEqualTo(bean.getId());
    }

    @Test
    void shouldPopulateSingletonOnlyOnce() {
        int generatedBeforeLookups = LifecycleTestConfig.ID_SEQUENCE.get();
        LifecycleBean firstLookup = context.getBean(LifecycleBean.class);
        LifecycleBean secondLookup = context.getBean(LifecycleBean.class);

        assertThat(secondLookup).isSameAs(firstLookup);
        assertThat(firstLookup.getId()).isNotBlank();
        assertThat(LifecycleTestConfig.ID_SEQUENCE).hasValue(generatedBeforeLookups);
    }

    @Test
    void shouldGenerateDifferentIdsForPrototypeInstances() {
        PrototypeBean first = context.getBean(PrototypeBean.class);
        PrototypeBean second = context.getBean(PrototypeBean.class);

        assertThat(first.getId()).startsWith("generated-");
        assertThat(second.getId()).startsWith("generated-");
        assertThat(first.getId()).isNotEqualTo(second.getId());
    }

    @Test
    void shouldPreserveExistingNonBlankId() {
        ExistingIdBean bean = context.getBean(ExistingIdBean.class);

        assertThat(bean.getId()).isEqualTo("provided-by-caller");
    }

    @Test
    void shouldPopulateEveryAnnotatedField() {
        MultipleIdsBean bean = context.getBean(MultipleIdsBean.class);

        assertThat(bean.getPrimaryId()).startsWith("generated-");
        assertThat(bean.getSecondaryId()).startsWith("generated-");
        assertThat(bean.getPrimaryId()).isNotEqualTo(bean.getSecondaryId());
    }

    @Test
    void shouldPopulateAnnotatedFieldDeclaredInSuperclass() {
        ChildBean bean = context.getBean(ChildBean.class);

        assertThat(bean.getInheritedId()).startsWith("generated-");
    }

    @Test
    void shouldNotGenerateIdsForBeanWithoutGenIdFields() {
        int countBeforeLookup = LifecycleTestConfig.ID_SEQUENCE.get();

        context.getBean(UnannotatedBean.class);

        assertThat(LifecycleTestConfig.ID_SEQUENCE).hasValue(countBeforeLookup);
    }

    @Configuration(proxyBeanMethods = false)
    static class LifecycleTestConfig {

        static final AtomicInteger ID_SEQUENCE = new AtomicInteger();

        @Bean
        static GovernanceIdBeanPostProcessor governanceIdBeanPostProcessor(
                ObjectProvider<IdGenerator> idGenerator) {
            return new GovernanceIdBeanPostProcessor(idGenerator);
        }

        @Bean
        IdGenerator idGenerator() {
            return new IdGenerator() {
                @Override
                public GovernanceId nextId() {
                    throw new UnsupportedOperationException("Not needed by this test");
                }

                @Override
                public String nextIdAsString() {
                    return "generated-" + ID_SEQUENCE.incrementAndGet();
                }
            };
        }

        @Bean
        LifecycleBean lifecycleBean() {
            return new LifecycleBean();
        }

        @Bean
        ExistingIdBean existingIdBean() {
            return new ExistingIdBean();
        }

        @Bean
        MultipleIdsBean multipleIdsBean() {
            return new MultipleIdsBean();
        }

        @Bean
        ChildBean childBean() {
            return new ChildBean();
        }

        @Bean
        @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
        UnannotatedBean unannotatedBean() {
            return new UnannotatedBean();
        }

        @Bean
        @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
        PrototypeBean prototypeBean() {
            return new PrototypeBean();
        }
    }

    static class LifecycleBean implements InitializingBean {
        @GenId
        private String id;
        private String idObservedDuringInitialization;

        @Override
        public void afterPropertiesSet() {
            idObservedDuringInitialization = id;
        }

        String getId() {
            return id;
        }

        String getIdObservedDuringInitialization() {
            return idObservedDuringInitialization;
        }
    }

    static class PrototypeBean {
        @GenId
        private String id;

        String getId() {
            return id;
        }
    }

    static class ExistingIdBean {
        @GenId
        private String id = "provided-by-caller";

        String getId() {
            return id;
        }
    }

    static class MultipleIdsBean {
        @GenId
        private String primaryId;
        @GenId
        private String secondaryId;

        String getPrimaryId() {
            return primaryId;
        }

        String getSecondaryId() {
            return secondaryId;
        }
    }

    static class ParentBean {
        @GenId
        private String inheritedId;

        String getInheritedId() {
            return inheritedId;
        }
    }

    static class ChildBean extends ParentBean {
    }

    static class UnannotatedBean {
        private String ordinaryField;
    }
}
