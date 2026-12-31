package com.roconmachine.governance.id.config;

import com.roconmachine.governance.id.annotation.GenId;
import com.roconmachine.governance.id.generator.IdGenerator;
import com.roconmachine.governance.id.generator.IdGeneratorHolder;
import com.roconmachine.governance.id.model.GovernanceId;
import com.roconmachine.governance.id.parser.DefaultIdParser;
import com.roconmachine.governance.id.parser.IdParser;
import com.roconmachine.governance.id.resolver.InstanceIdResolver;
import com.roconmachine.governance.id.uuid.UuidSource;
import com.roconmachine.governance.id.uuid.UuidV4Source;
import com.roconmachine.governance.id.uuid.UuidV7Source;
import jakarta.annotation.PostConstruct;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GovernanceIdAutoConfigurationTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(GovernanceIdAutoConfiguration.class))
            .withBean(InstanceIdResolver.class, () -> () -> "0003");

    @Test
    void defaultsToV7AndDefaultFormat() {
        runner.withPropertyValues("governance.id.service-id=0042")
                .run(context -> {
                    assertThat(context).hasSingleBean(IdGenerator.class);
                    assertThat(context.getBean(UuidSource.class)).isInstanceOf(UuidV7Source.class);

                    GovernanceId id = context.getBean(IdGenerator.class).nextId();
                    assertThat(id.serviceId()).isEqualTo("0042");
                    assertThat(id.instanceId()).isEqualTo("0003");
                    assertThat(id.uuid().version()).isEqualTo(7);
                    assertThat(id.toString()).matches("0042-0003-[0-9a-f-]{36}");
                });
    }

    @Test
    void v4CanBeSelectedInYaml() {
        runner.withPropertyValues("governance.id.service-id=0042", "governance.id.uuid-version=V4")
                .run(context -> {
                    assertThat(context.getBean(UuidSource.class)).isInstanceOf(UuidV4Source.class);
                    assertThat(context.getBean(IdGenerator.class).nextId().uuid().version()).isEqualTo(4);
                });
    }

    @Test
    void failsStartupWhenServiceIdMissing() {
        runner.run(context -> {
            assertThat(context).hasFailed();
            assertThat(context.getStartupFailure()).rootCause()
                    .hasMessageContaining("governance.id.service-id is required");
        });
    }

    @Test
    void failsStartupWhenServiceIdBlank() {
        runner.withPropertyValues("governance.id.service-id= ")
                .run(context -> assertThat(context).hasFailed());
    }

    @Test
    void failsStartupWhenInstanceEnvMissing() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(GovernanceIdAutoConfiguration.class))
                .withPropertyValues("governance.id.service-id=0007",
                        "governance.id.instance-id-env=INSTANCE_ID_NOT_SET_IN_TEST")
                .run(context -> assertThat(context).hasFailed());
    }

    @Test
    void randomPolicyAllowsMissingInstanceEnv() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(GovernanceIdAutoConfiguration.class))
                .withPropertyValues("governance.id.service-id=0007",
                        "governance.id.instance-id-env=INSTANCE_ID_NOT_SET_IN_TEST",
                        "governance.id.missing-instance-policy=RANDOM")
                .run(context -> assertThat(context).hasNotFailed().hasSingleBean(IdGenerator.class));
    }

    @Test
    void disabledProducesNoBeans() {
        runner.withPropertyValues("governance.id.enabled=false")
                .run(context -> assertThat(context).doesNotHaveBean(IdGenerator.class));
    }

    @Test
    void applicationCanReplaceTheUuidSource() {
        UUID fixed = UUID.fromString("018f3c2a-7b1e-7c4d-9a2b-3e5f6a7b8c9d");
        runner.withPropertyValues("governance.id.service-id=0042")
                .withBean("customUuids", UuidSource.class, () -> () -> fixed)
                .run(context -> assertThat(context.getBean(IdGenerator.class).nextIdAsString())
                        .isEqualTo("0042-0003-" + fixed));
    }

    @Test
    void providesDefaultParserAndBindsGeneratorForGenId() {
        runner.withPropertyValues("governance.id.service-id=0042")
                .run(context -> {
                    assertThat(context.getBean(IdParser.class)).isInstanceOf(DefaultIdParser.class);
                    assertThat(IdGeneratorHolder.get()).isSameAs(context.getBean(IdGenerator.class));
                });
    }

    @Test
    void applicationCanReplaceTheParser() {
        IdParser custom = new DefaultIdParser();
        runner.withPropertyValues("governance.id.service-id=0042")
                .withBean("customParser", IdParser.class, () -> custom)
                .run(context -> assertThat(context.getBean(IdParser.class)).isSameAs(custom));
    }

    public static class SampleService {
        @GenId
        private String instanceTag;

        public String getInstanceTag() {
            return instanceTag;
        }
    }

    @Test
    void fillsGenIdFieldOfSpringBean() {
        runner.withPropertyValues("governance.id.service-id=0042")
                .withBean(SampleService.class)
                .run(context -> assertThat(context.getBean(SampleService.class).getInstanceTag())
                        .matches("0042-0003-[0-9a-f-]{36}"));
    }

    public static class PostConstructService {
        @GenId
        private String tag;
        private String tagSeenInPostConstruct;

        @PostConstruct
        void init() {
            tagSeenInPostConstruct = tag;
        }

        public String getTagSeenInPostConstruct() {
            return tagSeenInPostConstruct;
        }
    }

    @Test
    void postConstructAlreadySeesGenIdValue() {
        runner.withPropertyValues("governance.id.service-id=0042")
                .withBean(PostConstructService.class)
                .run(context -> assertThat(context.getBean(PostConstructService.class).getTagSeenInPostConstruct())
                        .matches("0042-0003-[0-9a-f-]{36}"));
    }

    @Test
    void doesNotTouchGenIdFieldWhenDisabled() {
        runner.withPropertyValues("governance.id.enabled=false")
                .withBean(SampleService.class)
                .run(context -> assertThat(context.getBean(SampleService.class).getInstanceTag()).isNull());
    }
}
