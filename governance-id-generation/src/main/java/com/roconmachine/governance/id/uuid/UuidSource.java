package com.roconmachine.governance.id.uuid;

import java.util.UUID;

@FunctionalInterface
public interface UuidSource {

    UUID next();
}
