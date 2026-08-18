package com.programming.anggit.product_service.logging;

import com.programming.anggit.shared_log_lib.model.LogEvent;
import com.programming.anggit.shared_log_lib.spi.LogWriter;

public class DatabaseLogWriter implements LogWriter {

    private final LogDbClient logDbClient;

    public DatabaseLogWriter(LogDbClient logDbClient) {
        this.logDbClient = logDbClient;
    }

    @Override
    public void write(LogEvent event) {
        logDbClient.insert(event);
    }
}
