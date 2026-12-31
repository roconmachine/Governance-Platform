package com.roconmachine.governance.id.generator;

import com.roconmachine.governance.id.annotation.GenId;
import com.roconmachine.governance.id.model.GovernanceIdConfigurationException;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Finds {@link GenId} fields (including inherited ones) and fills those that are still empty.
 * Shared by the Spring bean post-processor and the JPA entity listener.
 */
public final class GenIdPopulator {

    /** Scanned once per class. */
    private static final ClassValue<List<Field>> GEN_ID_FIELDS = new ClassValue<>() {
        @Override
        protected List<Field> computeValue(Class<?> type) {
            List<Field> fields = new ArrayList<>();
            for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field field : c.getDeclaredFields()) {
                    if (field.isAnnotationPresent(GenId.class)) {
                        if (field.getType() != String.class) {
                            throw new GovernanceIdConfigurationException("@GenId can only be used on a String field but "
                                    + field + " is of type " + field.getType().getName());
                        }
                        field.setAccessible(true);
                        fields.add(field);
                    }
                }
            }
            return List.copyOf(fields);
        }
    };

    private GenIdPopulator() {
    }

    /** The generator is only requested when at least one field actually needs a value. */
    public static void populate(Object target, Supplier<IdGenerator> generator) {
        for (Field field : GEN_ID_FIELDS.get(target.getClass())) {
            try {
                if (field.get(target) instanceof String s && !s.isBlank()) {
                    continue;
                }
                field.set(target, generator.get().nextIdAsString());
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("Cannot set @GenId field " + field, e);
            }
        }
    }
}
