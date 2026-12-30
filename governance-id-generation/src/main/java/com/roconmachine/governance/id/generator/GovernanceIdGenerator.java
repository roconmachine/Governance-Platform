package com.roconmachine.governance.id.generator;

import com.roconmachine.governance.id.model.GovernanceId;
import com.roconmachine.governance.id.model.NodeIdentity;
import com.roconmachine.governance.id.uuid.UuidSource;

import java.util.Objects;

/**
 * Concatenates the node identity with a UUID from the configured {@link UuidSource}.
 * Stateless apart from what the UuidSource holds, so thread safety and ordering within
 * a millisecond are those of the chosen UUID library.
 */
public final class GovernanceIdGenerator implements IdGenerator {

    private final NodeIdentity identity;
    private final UuidSource uuidSource;
    /** {@code <service>-<instance>-}, built once; the identity never changes. */
    private final String prefix;

    public GovernanceIdGenerator(NodeIdentity identity, UuidSource uuidSource) {
        this.identity = Objects.requireNonNull(identity, "identity");
        this.uuidSource = Objects.requireNonNull(uuidSource, "uuidSource");
        this.prefix = identity.serviceId() + GovernanceId.SEPARATOR + identity.instanceId() + GovernanceId.SEPARATOR;
    }

    @Override
    public GovernanceId nextId() {
        return new GovernanceId(identity.serviceId(), identity.instanceId(), uuidSource.next());
    }

    @Override
    public String nextIdAsString() {
        return prefix + uuidSource.next();
    }
}
