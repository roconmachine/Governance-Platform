package com.roconmachine.governance.id.resolver;

/**
 * Determines the instance id of this node. Replace by declaring your own bean
 * (e.g. Kubernetes StatefulSet ordinal) - the default reads an environment variable.
 */
@FunctionalInterface
public interface InstanceIdResolver {

    String resolve();
}
