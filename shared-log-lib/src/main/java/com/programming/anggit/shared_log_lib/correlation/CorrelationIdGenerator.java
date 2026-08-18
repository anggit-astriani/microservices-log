package com.programming.anggit.shared_log_lib.correlation;

import java.util.UUID;

public class CorrelationIdGenerator {

    private CorrelationIdGenerator() {
    }

    public static String generate(String servicePrefix) {

        String random = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 16);

        return servicePrefix + "-" + random;
    }
}
