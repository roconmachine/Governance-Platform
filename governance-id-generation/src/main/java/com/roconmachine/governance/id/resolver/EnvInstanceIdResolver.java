package com.roconmachine.governance.id.resolver;

import com.roconmachine.governance.id.model.GovernanceIdConfigurationException;
import com.roconmachine.governance.id.model.NodeIdentity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.UnaryOperator;

/** Reads the instance id from an environment variable, e.g. {@code INSTANCE_ID={{.Task.Slot}}} in Swarm. */
public class EnvInstanceIdResolver implements InstanceIdResolver {

    private static final Logger log = LoggerFactory.getLogger(EnvInstanceIdResolver.class);

    private final String envName;
    private final MissingInstancePolicy missingPolicy;
    private final UnaryOperator<String> envLookup;

    public EnvInstanceIdResolver(String envName, MissingInstancePolicy missingPolicy) {
        this(envName, missingPolicy, System::getenv);
    }

    /** Visible for tests: inject a fake environment. */
    public EnvInstanceIdResolver(String envName, MissingInstancePolicy missingPolicy,
                                 UnaryOperator<String> envLookup) {
        this.envName = envName;
        this.missingPolicy = missingPolicy;
        this.envLookup = envLookup;
    }

    @Override
    public String resolve() {
        String raw = envLookup.apply(envName);
        if (raw == null || raw.isBlank()) {
            return onMissing();
        }
        String value = raw.trim();
        if (!NodeIdentity.isValid(value)) {
            throw new GovernanceIdConfigurationException("Environment variable " + envName
                    + " must be exactly " + NodeIdentity.ID_LENGTH
                    + " characters with no whitespace or '-' but was '" + raw + "'");
        }
        return value;
    }

    private String onMissing() {
        if (missingPolicy == MissingInstancePolicy.RANDOM) {
            String generated = "%04d".formatted(ThreadLocalRandom.current().nextInt(10_000));
            log.warn("Environment variable {} is not set; using RANDOM instance id {} "
                    + "(governance.id.missing-instance-policy=RANDOM). Do not use this in production.",
                    envName, generated);
            return generated;
        }
        throw new GovernanceIdConfigurationException("Environment variable " + envName
                + " is missing or blank. Set it in the deployment (Swarm: " + envName
                + "={{.Task.Slot}}; note that {{.Task.Slot}} is empty for global-mode services).");
    }
}
