package com.roconmachine.governance.id.generator;

import java.util.Objects;

/**
 * Only needed for JPA
 * 
 * Bridge between the Spring-managed {@link IdGenerator} and the JPA entity listener, which is
 * instantiated by the JPA provider outside the Spring container. Bound by the auto-configuration.
 */

public final class IdGeneratorHolder {

    private static volatile IdGenerator generator;

    private IdGeneratorHolder() {
    }

    public static void bind(IdGenerator idGenerator) {
        generator = Objects.requireNonNull(idGenerator, "idGenerator");
    }

    /** Clears the binding if it still points to the given generator (used on context shutdown). */
    public static void unbind(IdGenerator idGenerator) {
        if (generator == idGenerator) {
            generator = null;
        }
    }

    public static IdGenerator get() {
        IdGenerator current = generator;
        if (current == null) {
            throw new IllegalStateException("No IdGenerator available for @GenId. Is the governance-id-generation "
                    + "auto-configuration active (governance.id.enabled, governance.id.service-id)?");
        }
        return current;
    }
}
