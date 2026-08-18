package com.programming.anggit.shared_log_lib.helper;

import com.programming.anggit.shared_log_lib.context.CorrelationContext;
import com.programming.anggit.shared_log_lib.model.LogEvent;
import com.programming.anggit.shared_log_lib.model.Protocol;
import com.programming.anggit.shared_log_lib.spi.LogWriter;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.core.JacksonException;

import java.time.LocalDateTime;

public class LogHelper {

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
                    .request(toJson(request))
                    .response(toJson(response))
                    .errorCode(errorCode)
                    .errorMessage(errorMessage)
                    .protocol(protocol)
                    .build();

            logWriter.write(event);

        } catch (Exception e) {
            // gagal menulis log jangan sampai
            // menggagalkan transaksi bisnis
            throw new RuntimeException(e);
        }
    }

    private String toJson(Object object)
            throws JacksonException {

        if (object == null) {
            return null;
        }

        return objectMapper.writeValueAsString(object);
    }

}
