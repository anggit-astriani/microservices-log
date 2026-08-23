package com.programming.anggit.shared_log_lib.helper;

import java.time.LocalDateTime;

import com.programming.anggit.shared_log_lib.model.LogParam;
import jakarta.servlet.http.HttpServletRequest;
import org.postgresql.util.PGobject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.programming.anggit.shared_log_lib.context.CorrelationContext;
import com.programming.anggit.shared_log_lib.model.LogEvent;
import com.programming.anggit.shared_log_lib.spi.LogWriter;

import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import tools.jackson.databind.ObjectMapper;

public class LogHelper {

    private static final Logger LOGGER = LoggerFactory.getLogger(LogHelper.class);

    private static final String CREATED_BY = "SYSTEM";

    private final LogWriter logWriter;
    private final ObjectMapper objectMapper;
    private final String serviceName;

    public LogHelper(LogWriter logWriter, ObjectMapper objectMapper, String serviceName) {
        this.logWriter = logWriter;
        this.objectMapper = objectMapper;
        this.serviceName = serviceName;
    }

    public void log(LogParam logParam) {
        String functionName = "functionName";
        String httpUrl = (logParam.getHttpUrl() != null && !logParam.getHttpUrl().isBlank())
                ? logParam.getHttpUrl()
                : resolveCurrentEndpoint();
        String errorRuntime = (logParam.getErrorRuntime() != null && !logParam.getErrorRuntime().isBlank())
                ? logParam.getErrorRuntime()
                : (logParam.getException() != null ? logParam.getException().getMessage() : null);
        try {
            LogEvent event = LogEvent.builder()
                    .createdAt(LocalDateTime.now())
                    .createdBy(CREATED_BY)
                    .correlationId(CorrelationContext.get())
                    .tagService(logParam.getTagService())
                    .transactionType(logParam.getTransactionType())
                    .httpUrl(httpUrl)
                    .request(toPGobject(logParam.getRequest()))
                    .response(toPGobject(logParam.getResponse()))
                    .errorCode(logParam.getErrorCode())
                    .errorRuntime(errorRuntime)
                    .protocol(logParam.getProtocol())
                    .build();

            logWriter.write(event);
        } catch (Exception e) {
            LOGGER.error("Gagal menulis log [correlationId={}, tagService={}]: {}",
                    CorrelationContext.get(), serviceName + "-" + functionName, e.getMessage(), e);
        }
    }

    private String resolveCurrentEndpoint() {
        try {
            RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();

            if (requestAttributes instanceof ServletRequestAttributes servletAttributes) {
                HttpServletRequest request = servletAttributes.getRequest();
                return request.getRequestURI();
            }
        } catch (IllegalStateException e) {
            // Terjadi jika RequestContextHolder dipanggil di luar thread Web Request (misal: Async / Scheduled Task)
            LOGGER.debug("Di luar skop HTTP request context, URL tidak dapat diambil: {}", e.getMessage());
        } catch (Exception e) {
            // Menangkap kesalahan tak terduga lainnya tanpa menggagalkan flow utama
            LOGGER.warn("Gagal mendapatkan URI request saat ini: {}", e.getMessage());
        }

        return null;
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
