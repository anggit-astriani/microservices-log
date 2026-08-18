package com.programming.anggit.shared_log_lib.helper;

import java.time.LocalDateTime;

import org.postgresql.util.PGobject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.programming.anggit.shared_log_lib.context.CorrelationContext;
import com.programming.anggit.shared_log_lib.model.LogEvent;
import com.programming.anggit.shared_log_lib.model.Protocol;
import com.programming.anggit.shared_log_lib.spi.LogWriter;

import tools.jackson.databind.ObjectMapper;

public class LogHelper {

    private static final Logger LOGGER = LoggerFactory.getLogger(LogHelper.class);

    private final LogWriter logWriter;
    private final ObjectMapper objectMapper;
    private final String serviceName;

    public LogHelper(LogWriter logWriter, ObjectMapper objectMapper, String serviceName) {
        this.logWriter = logWriter;
        this.objectMapper = objectMapper;
        this.serviceName = serviceName;
    }

    public void success(
            String functionName,
            String transactionType,
            String httpUrl,
            Object request,
            Object response,
            String createdBy,
            Protocol protocol
    ) {

        save(
                functionName,
                transactionType,
                httpUrl,
                request,
                response,
                createdBy,
                protocol,
                null,
                null
        );
    }

    public void error(
            String functionName,
            String transactionType,
            String httpUrl,
            Object request,
            String createdBy,
            Protocol protocol,
            String errorCode,
            Exception exception
    ) {

        save(
                functionName,
                transactionType,
                httpUrl,
                request,
                null,
                createdBy,
                protocol,
                errorCode,
                exception.getMessage()
        );
    }

    private void save(
            String functionName,
            String transactionType,
            String httpUrl,
            Object request,
            Object response,
            String createdBy,
            Protocol protocol,
            String errorCode,
            String errorMessage
    ) {
        try {
            LogEvent event = LogEvent.builder()
                    .createdAt(LocalDateTime.now())
                    .createdBy(createdBy)
                    .correlationId(CorrelationContext.get())
                    .tagService(serviceName + "-" + functionName)
                    .transactionType(transactionType)
                    .httpUrl(httpUrl)
                    .request(toPGobject(request))
                    .response(toPGobject(response))
                    .errorCode(errorCode)
                    .errorMessage(errorMessage)
                    .protocol(protocol)
                    .build();

            logWriter.write(event);

        } catch (Exception e) {
            LOGGER.error("Gagal menulis log [correlationId={}, tagService={}]: {}",
                    CorrelationContext.get(), serviceName + "-" + functionName, e.getMessage(), e);
        }
    }

    private PGobject toPGobject(Object object) {
        if (object == null) {
            return null;
        }
        try {
            String jsonString = objectMapper.writeValueAsString(object);

            PGobject pgObject = new PGobject();
            pgObject.setType("jsonb");
            pgObject.setValue(jsonString);

            return pgObject;
        } catch (Exception e) {
            throw new IllegalStateException("Gagal melakukan konversi objek ke format jsonb untuk database", e);
        }
    }

}
