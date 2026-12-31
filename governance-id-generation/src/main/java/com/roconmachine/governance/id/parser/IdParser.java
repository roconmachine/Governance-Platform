package com.roconmachine.governance.id.parser;

import com.roconmachine.governance.id.model.GovernanceId;

import java.time.Instant;
import java.util.Optional;

/**
 * Extracts the parts of a generated id. This is the only way to read an id apart;
 * the default implementation is {@link DefaultIdParser}. Declare your own bean to replace it:
 * only {@link #parse} has to be implemented, the other methods are derived from it.
 * All methods throw {@link IllegalArgumentException} if the text is not a valid governance id.
 */
public interface IdParser {

    /** UUID version whose first 48 bits hold a Unix-millisecond timestamp (RFC 9562). */
    int TIME_ORDERED_UUID_VERSION = 7;

    /** @return all parts of the id */
    GovernanceId parse(String id);

    /** @return the service id the id was generated for */
    default String serviceId(String id) {
        return parse(id).serviceId();
    }

    /** @return the instance id that generated the id */
    default String instanceId(String id) {
        return parse(id).instanceId();
    }

    /** @return the UUID version of the id (7 = time-ordered, 4 = random) */
    default int version(String id) {
        return parse(id).uuid().version();
    }

    /** @return the creation time, or empty if the UUID version carries none (e.g. V4) */
    default Optional<Instant> creationTime(String id) {
        var uuid = parse(id).uuid();
        return uuid.version() == TIME_ORDERED_UUID_VERSION
                ? Optional.of(Instant.ofEpochMilli(uuid.getMostSignificantBits() >>> 16))
                : Optional.empty();
    }
}
