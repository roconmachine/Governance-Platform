package com.roconmachine.governance.id.config;

import com.roconmachine.governance.id.generator.GovernanceIdGenerator;
import com.roconmachine.governance.id.generator.IdGenerator;
import com.roconmachine.governance.id.model.GovernanceIdConfigurationException;
import com.roconmachine.governance.id.model.NodeIdentity;
import com.roconmachine.governance.id.parser.DefaultIdParser;
import com.roconmachine.governance.id.parser.IdParser;
import com.roconmachine.governance.id.resolver.EnvInstanceIdResolver;
import com.roconmachine.governance.id.resolver.InstanceIdResolver;
import com.roconmachine.governance.id.uuid.UuidSource;
import com.roconmachine.governance.id.uuid.UuidV4Source;
import com.roconmachine.governance.id.uuid.UuidV7Source;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.actuate.autoconfigure.endpoint.condition.ConditionalOnAvailableEndpoint;
import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Depending on the jar is enough. Every bean backs off if the service declares its own
 * ({@code @ConditionalOnMissingBean}); the whole thing opts out with {@code governance.id.enabled=false}.
 */

@AutoConfiguration
@ConditionalOnProperty(prefix = "governance.id", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(GovernanceIdProperties.class)
public class GovernanceIdAutoConfiguration {

    private static final Logger log = LoggerFactory.getLogger(GovernanceIdAutoConfiguration.class);

    @Bean
    @ConditionalOnMissingBean
    public UuidSource governanceUuidSource(GovernanceIdProperties properties) {
        return switch (properties.uuidVersion()) {
            case V4 -> new UuidV4Source();
            case V7 -> new UuidV7Source();
        };
    }

    @Bean
    @ConditionalOnMissingBean
    public InstanceIdResolver governanceInstanceIdResolver(GovernanceIdProperties properties) {
        return new EnvInstanceIdResolver(properties.instanceIdEnv(), properties.missingInstancePolicy());
    }

    @Bean
    @ConditionalOnMissingBean
    public NodeIdentity governanceNodeIdentity(GovernanceIdProperties properties,
                                               InstanceIdResolver instanceIdResolver) {
        if (properties.serviceId() == null || properties.serviceId().isBlank()) {
            throw new GovernanceIdConfigurationException("governance.id.service-id is required "
                    + "(assign one from the governed service-id registry)");
        }
        NodeIdentity identity = new NodeIdentity(properties.serviceId(), instanceIdResolver.resolve());
        log.info("Governance ID generator initialised: serviceId={}, instanceId={}, uuidVersion={}",
                identity.serviceId(), identity.instanceId(), properties.uuidVersion());
        return identity;
    }

    @Bean
    @ConditionalOnMissingBean
    public IdGenerator governanceIdGenerator(NodeIdentity identity, UuidSource uuidSource) {
        return new GovernanceIdGenerator(identity, uuidSource);
    }

    @Bean
    @ConditionalOnMissingBean
    public IdParser governanceIdParser() {
        return new DefaultIdParser();
    }

    @Bean
    @ConditionalOnMissingBean
    GovernanceIdGeneratorBinder governanceIdGeneratorBinder(IdGenerator idGenerator) {
        return new GovernanceIdGeneratorBinder(idGenerator);
    }

    /** Static so the post-processor is registered early without instantiating this configuration. */
    @Bean
    @ConditionalOnMissingBean
    static GovernanceIdBeanPostProcessor governanceIdBeanPostProcessor(ObjectProvider<IdGenerator> idGenerator) {
        return new GovernanceIdBeanPostProcessor(idGenerator);
    }

    /** Isolated so the actuator classes are only touched when actuator is on the classpath. */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(Endpoint.class)
    static class EndpointConfiguration {

        @Bean
        @ConditionalOnMissingBean
        @ConditionalOnAvailableEndpoint
        GovernanceIdEndpoint governanceIdEndpoint(NodeIdentity identity, GovernanceIdProperties properties) {
            return new GovernanceIdEndpoint(identity, properties);
        }
    }
}
