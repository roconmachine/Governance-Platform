package com.roconmachine.governance.id.uuid;

public enum UuidVersion {

    /** Random. No time ordering: scatters inserts across database indexes. */
    V4,

    /** Time-ordered (RFC 9562). Default. */
    V7
}
