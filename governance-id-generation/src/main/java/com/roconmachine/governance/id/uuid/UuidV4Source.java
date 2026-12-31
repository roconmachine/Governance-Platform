package com.roconmachine.governance.id.uuid;

import java.util.UUID;

public class UuidV4Source implements UuidSource {

    @Override
    public UUID next() {
        return UUID.randomUUID();
    }
}
