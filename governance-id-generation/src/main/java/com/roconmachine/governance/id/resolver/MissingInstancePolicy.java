package com.roconmachine.governance.id.resolver;

public enum MissingInstancePolicy {

    /** Abort startup when the instance id is missing or blank (recommended for production). */
    FAIL_FAST,

    /** Use a random instance id and log a warning (dev/test only). */
    RANDOM
}
