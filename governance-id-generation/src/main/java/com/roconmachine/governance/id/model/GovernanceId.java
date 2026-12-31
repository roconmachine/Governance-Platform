package com.roconmachine.governance.id.model;

import java.util.Objects;
import java.util.UUID;

/**
 * A generated ID: where it came from (service, instance) plus a UUID.
 * {@link #toString()} renders {@code <service>-<instance>-<uuid>}. The separator is fixed, so service and
 * instance ids cannot contain it. Reading an id apart is the job of
 * {@link com.roconmachine.governance.id.parser.IdParser}.
 */
public record GovernanceId(String serviceId, String instanceId, UUID uuid) {

    /** Fixed separator between the three parts. */
    public static final String SEPARATOR = "-";

    public GovernanceId {
        requireValid("serviceId", serviceId);
        requireValid("instanceId", instanceId);
        Objects.requireNonNull(uuid, "uuid");
    }

    private static void requireValid(String name, String value) {
        if (!NodeIdentity.isValid(value)) {
            throw new IllegalArgumentException(name + " must be exactly " + NodeIdentity.ID_LENGTH
                    + " characters with no whitespace or '-': '" + value + "'");
        }
    }

    @Override
    public String toString() {
        return serviceId + SEPARATOR + instanceId + SEPARATOR + uuid;
    }
}
