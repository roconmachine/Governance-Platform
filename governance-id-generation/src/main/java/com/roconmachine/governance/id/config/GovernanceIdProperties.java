package com.roconmachine.governance.id.config;

import com.roconmachine.governance.id.resolver.MissingInstancePolicy;
import com.roconmachine.governance.id.uuid.UuidVersion;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * @param enabled              master switch; opt-out, like every other governance module
 * @param serviceId            statically assigned service id from the governed registry (exactly 4 characters,
 *                             no whitespace or '-'); required
 * @param instanceIdEnv        name of the environment variable holding the instance id
 * @param missingInstancePolicy behaviour when the instance id environment variable is missing or blank
 * @param uuidVersion          UUID flavour used for the last part of the id; V7 is time-ordered, V4 is random
 */
@ConfigurationProperties(prefix = "governance.id")
public record GovernanceIdProperties(
        @DefaultValue("true") boolean enabled,
        String serviceId,
        @DefaultValue("INSTANCE_ID") String instanceIdEnv,
        @DefaultValue("FAIL_FAST") MissingInstancePolicy missingInstancePolicy,
        @DefaultValue("V7") UuidVersion uuidVersion) {
}
