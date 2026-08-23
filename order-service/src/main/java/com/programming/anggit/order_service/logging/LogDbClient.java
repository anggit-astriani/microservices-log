package com.programming.anggit.order_service.logging;

import java.sql.Timestamp;

import org.springframework.jdbc.core.JdbcTemplate;

import com.programming.anggit.shared_log_lib.model.LogEvent;

public class LogDbClient {

    private static final String INSERT_SQL = """
            INSERT INTO system_log.system_logs
                (created_at, created_by, correlation_id, tag_service, transaction_type,
                 http_url, request, response, error_code, error_runtime, protocol)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private final JdbcTemplate logJdbcTemplate;

    public LogDbClient(JdbcTemplate logJdbcTemplate) {
        this.logJdbcTemplate = logJdbcTemplate;
    }

    public void insert(LogEvent event) {
        logJdbcTemplate.update(INSERT_SQL,
                Timestamp.valueOf(event.getCreatedAt()),
                event.getCreatedBy(),
                event.getCorrelationId(),
                event.getTagService(),
                event.getTransactionType(),
                event.getHttpUrl(),
                event.getRequest(),
                event.getResponse(),
                event.getErrorCode(),
                event.getErrorRuntime(),
                event.getProtocol() != null ? event.getProtocol().name() : null
        );
    }
}
