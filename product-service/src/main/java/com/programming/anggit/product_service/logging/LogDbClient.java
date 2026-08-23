package com.programming.anggit.product_service.logging;

import com.programming.anggit.shared_log_lib.model.LogEvent;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.SQLException;
import java.sql.Timestamp;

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
