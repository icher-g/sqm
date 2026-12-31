package io.sqm.core;

final class NodeInterfaceCache {
    private static final ClassValue<Class<? extends Node>> TYPES = new ClassValue<>() {
        @Override
        protected Class<? extends Node> computeValue(Class<?> implementation) {
            for (Class<?> candidate : implementation.getInterfaces()) {
                if (Node.class.isAssignableFrom(candidate)) {
                    return candidate.asSubclass(Node.class);
                }
            }
            return implementation.asSubclass(Node.class);
        }
    };

    private NodeInterfaceCache() {
    }

    static Class<? extends Node> get(Class<? extends Node> implementation) {
        return TYPES.get(implementation);
    }
}
