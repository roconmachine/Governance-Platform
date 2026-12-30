package com.roconmachine.governance.id.model;

/** Thrown at startup when the service id, instance id or format settings are missing or invalid. */
public class GovernanceIdConfigurationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public GovernanceIdConfigurationException(String message) {
        super(message);
    }
}
