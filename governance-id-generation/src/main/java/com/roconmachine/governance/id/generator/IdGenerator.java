package com.roconmachine.governance.id.generator;

import com.roconmachine.governance.id.model.GovernanceId;

/** Public API of the library. Thread-safe; no I/O on any call. */
public interface IdGenerator {

    /** @return the structured ID (service, instance, uuid) */
    GovernanceId nextId();

    /** @return the ID rendered in the configured format, e.g. {@code 0042-0003-018f...} */
    String nextIdAsString();
}
