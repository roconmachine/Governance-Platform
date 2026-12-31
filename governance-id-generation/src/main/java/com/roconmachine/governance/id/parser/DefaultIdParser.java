package com.roconmachine.governance.id.parser;

import com.roconmachine.governance.id.model.GovernanceId;

import java.util.UUID;

/**
 * Parses the default format {@code <service>-<instance>-<uuid>}. The UUID is last (and contains the
 * separator itself), so only the first two separators are located.
 */
public class DefaultIdParser implements IdParser {

    private static final int UUID_TEXT_LENGTH = 36;

    @Override
    public GovernanceId parse(String id) {
        if (id == null) {
            throw new IllegalArgumentException("id text is null");
        }
        int first = id.indexOf(GovernanceId.SEPARATOR);
        int second = first < 0 ? -1 : id.indexOf(GovernanceId.SEPARATOR, first + 1);
        if (second < 0 || id.length() - second - 1 != UUID_TEXT_LENGTH) {
            throw notAGovernanceId(id, null);
        }
        try {
            return new GovernanceId(id.substring(0, first), id.substring(first + 1, second),
                    UUID.fromString(id.substring(second + 1)));
        } catch (IllegalArgumentException e) {
            throw notAGovernanceId(id, e);
        }
    }

    private static IllegalArgumentException notAGovernanceId(String id, Throwable cause) {
        return new IllegalArgumentException("Not a governance id: '" + id + "'", cause);
    }
}
