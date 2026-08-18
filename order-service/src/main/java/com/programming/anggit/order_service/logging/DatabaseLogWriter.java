package com.programming.anggit.order_service.logging;

import com.programming.anggit.order_service.logging.LogDbClient;
import com.programming.anggit.shared_log_lib.model.LogEvent;
import com.programming.anggit.shared_log_lib.spi.LogWriter;

public class DatabaseLogWriter implements LogWriter {

    private final com.programming.anggit.order_service.logging.LogDbClient logDbClient;

    public DatabaseLogWriter(LogDbClient logDbClient) {
        this.logDbClient = logDbClient;
    }

    @Override
    public void write(LogEvent event) {
        logDbClient.insert(event);
    }
}
