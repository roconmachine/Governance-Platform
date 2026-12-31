package com.roconmachine.governance.id.parser;

import com.roconmachine.governance.id.model.GovernanceId;
import com.roconmachine.governance.id.uuid.UuidV4Source;
import com.roconmachine.governance.id.uuid.UuidV7Source;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DefaultIdParserTest {

    private static final UUID V7_FIXED = UUID.fromString("018f3c2a-7b1e-7c4d-9a2b-3e5f6a7b8c9d");
    private final IdParser parser = new DefaultIdParser();

    @Test
    void extractsServiceInstanceAndVersion() {
        String id = "0042-0003-" + V7_FIXED;
        assertThat(parser.serviceId(id)).isEqualTo("0042");
        assertThat(parser.instanceId(id)).isEqualTo("0003");
        assertThat(parser.version(id)).isEqualTo(7);
    }

    @Test
    void roundTripsWithToString() {
        GovernanceId id = new GovernanceId("9999", "0000", V7_FIXED);
        assertThat(parser.parse(id.toString())).isEqualTo(id);
    }

    @Test
    void creationTimeIsReadFromV7Timestamp() {
        long expectedMillis = V7_FIXED.getMostSignificantBits() >>> 16;
        assertThat(parser.creationTime("0042-0003-" + V7_FIXED))
                .contains(Instant.ofEpochMilli(expectedMillis));
    }

    @Test
    void creationTimeOfFreshV7IdIsNow() {
        String id = "0042-0003-" + new UuidV7Source().next();
        Instant created = parser.creationTime(id).orElseThrow();
        assertThat(Duration.between(created, Instant.now()).abs()).isLessThan(Duration.ofSeconds(5));
    }

    @Test
    void v4HasNoCreationTime() {
        String id = "0042-0003-" + new UuidV4Source().next();
        assertThat(parser.version(id)).isEqualTo(4);
        assertThat(parser.creationTime(id)).isEmpty();
    }

    @Test
    void rejectsGarbage() {
        assertThatThrownBy(() -> parser.parse(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> parser.parse("hello")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> parser.parse("0042-0003-not-a-uuid")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> parser.parse("0042-0003")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> parser.serviceId("-0003-" + V7_FIXED)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> parser.creationTime("nope")).isInstanceOf(IllegalArgumentException.class);
    }
}
