package com.roconmachine.governance.id.model;

/**
 * Immutable identity of the node generating IDs. An invalid identity can never be constructed.
 *
 * @param serviceId  statically assigned per service from the governed registry; exactly 4 characters, no whitespace, no "-"
 * @param instanceId per replica (e.g. Swarm task slot); exactly 4 characters, no whitespace, no "-"
 */
public record NodeIdentity(String serviceId, String instanceId) {

    /** Required length of both the service id and the instance id. */
    public static final int ID_LENGTH = 4;

    public NodeIdentity {
        if (!isValid(serviceId)) {
            throw new GovernanceIdConfigurationException("governance.id.service-id must be exactly " + ID_LENGTH
                    + " characters with no whitespace or '-' but was '" + serviceId + "'");
        }
        if (!isValid(instanceId)) {
            throw new GovernanceIdConfigurationException("instance id must be exactly " + ID_LENGTH
                    + " characters with no whitespace or '-' but was '" + instanceId + "'");
        }
    }

    /** True if the value is exactly {@link #ID_LENGTH} characters with no whitespace or the separator. */
    public static boolean isValid(String value) {
        if (value == null || value.length() != ID_LENGTH) {
            return false;
        }
        for (int i = 0; i < ID_LENGTH; i++) {
            char c = value.charAt(i);
            if (Character.isWhitespace(c) || c == '-') {
                return false;
            }
        }
        return true;
    }
}
