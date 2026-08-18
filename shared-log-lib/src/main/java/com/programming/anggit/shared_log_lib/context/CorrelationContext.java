package com.programming.anggit.shared_log_lib.context;

public class CorrelationContext {

    private static final ThreadLocal<String> CONTEXT = new ThreadLocal<>();

    private CorrelationContext() {
    }

    public static void set(String correlationId) {
        CONTEXT.set(correlationId);
    }

    public static String get() {
        return CONTEXT.get();
    }

    public static void clear() {
        CONTEXT.remove();
    }

}
