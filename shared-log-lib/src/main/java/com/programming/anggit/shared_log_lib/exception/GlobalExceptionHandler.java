package com.programming.anggit.shared_log_lib.exception;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.util.ContentCachingRequestWrapper;

import com.programming.anggit.shared_log_lib.helper.LogHelper;
import com.programming.anggit.shared_log_lib.model.ApiResponse;
import com.programming.anggit.shared_log_lib.model.LogParam;
import com.programming.anggit.shared_log_lib.model.Protocol;

import jakarta.servlet.http.HttpServletRequest;
import tools.jackson.databind.ObjectMapper;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final LogHelper logHelper;
    private final ObjectMapper objectMapper;

    public GlobalExceptionHandler(ObjectProvider<LogHelper> logHelperProvider, ObjectProvider<ObjectMapper> objectMapperProvider) {
        this.logHelper = logHelperProvider.getIfAvailable();
        this.objectMapper = objectMapperProvider.getIfAvailable();
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Object>> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException ex, HttpServletRequest request, HandlerMethod handlerMethod) {

        String functionName = resolveFunctionName(handlerMethod, request);

        Throwable rootCause = getRootCause(ex);
        String errorMessage = rootCause.getMessage() != null ? rootCause.getMessage() : ex.getMessage();

        ApiResponse<Object> response = ApiResponse.error(
                HttpStatus.BAD_REQUEST.value(),
                errorMessage
        );

        Object reqBody = extractRequestBody(request);
        logError(request, functionName, String.valueOf(HttpStatus.BAD_REQUEST.value()), ex, reqBody, response);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationExceptions(
            MethodArgumentNotValidException ex, HttpServletRequest request, HandlerMethod handlerMethod) {

        String functionName = resolveFunctionName(handlerMethod, request);

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorRuntime = error.getDefaultMessage();
            errors.put(fieldName, errorRuntime);
        });

        ApiResponse<Map<String, String>> response = ApiResponse.error(
                HttpStatus.BAD_REQUEST.value(),
                "Validation Failed",
                errors
        );

        Object reqBody = extractRequestBody(request);
        logError(request, functionName, String.valueOf(HttpStatus.BAD_REQUEST.value()), ex, reqBody, response);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Object>> handleBusinessException(
            BusinessException ex, HttpServletRequest request, HandlerMethod handlerMethod) {

        String functionName = resolveFunctionName(handlerMethod, request);

        ApiResponse<Object> response = ApiResponse.error(
                ex.getStatus().value(),
                ex.getMessage()
        );

        Object reqBody = extractRequestBody(request);
        logError(request, functionName, String.valueOf(ex.getStatus().value()), ex, reqBody, response);

        return ResponseEntity.status(ex.getStatus()).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGenericException(
            Exception ex, HttpServletRequest request, HandlerMethod handlerMethod) {

        String functionName = resolveFunctionName(handlerMethod, request);

        Throwable rootCause = getRootCause(ex);
        String runtimeErrorMessage = rootCause.getMessage();

        if (runtimeErrorMessage == null || runtimeErrorMessage.isBlank()) {
            runtimeErrorMessage = rootCause.getClass().getName();
        }

        ApiResponse<Object> response = ApiResponse.error(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                runtimeErrorMessage
        );

        Object reqBody = extractRequestBody(request);
        logError(request, functionName, String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()), ex, reqBody, response);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    /**
     * Ekstraksi payload request secara eksplisik dari Caching Wrapper / Parameter HTTP
     */
    private Object extractRequestBody(HttpServletRequest request) {
        if (request == null) {
            return null;
        }

        // 1. Ekstraksi Body dari ContentCachingRequestWrapper (POST, PUT, PATCH)
        if (request instanceof ContentCachingRequestWrapper wrapper) {
            byte[] buf = wrapper.getContentAsByteArray();

            // Jika buffer masih kosong, baca paksa dari InputStream wrapper
            if (buf.length == 0) {
                try {
                    buf = wrapper.getInputStream().readAllBytes();
                } catch (Exception ignored) {
                }
            }

            if (buf.length > 0) {
                try {
                    String json = new String(buf, StandardCharsets.UTF_8);
                    if (objectMapper != null) {
                        return objectMapper.readValue(json, Object.class);
                    }
                    return json;
                } catch (Exception e) {
                    return new String(buf, StandardCharsets.UTF_8);
                }
            }
        }

        // 2. Jika request memiliki Query Parameter (misal GET /api/products?search=baju)
        if (request.getParameterMap() != null && !request.getParameterMap().isEmpty()) {
            return request.getParameterMap();
        }

        // 3. Fallback hanya untuk request GET / DELETE murni yang memang tidak membawa body
        return request.getRequestURI();
    }

    private Throwable getRootCause(Throwable throwable) {
        Throwable cause = throwable;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        return cause;
    }

    private void logError(HttpServletRequest request, String functionName, String errorCode, Exception ex, Object reqBody, Object resBody) {
        if (logHelper != null && request != null) {
            String url = request.getRequestURI();
            String transactionType = resolveTransactionType(url);

            logHelper.log(LogParam.builder()
                    .tagService(functionName)
                    .transactionType(transactionType)
                    .httpUrl(url)
                    .request(reqBody)
                    .response(resBody)
                    .protocol(Protocol.REST)
                    .errorCode(errorCode)
                    .exception(ex)
                    .build());
        }
    }

    private String resolveFunctionName(HandlerMethod handlerMethod, HttpServletRequest request) {
        if (handlerMethod != null) {
            String className = handlerMethod.getBeanType().getSimpleName();
            String methodName = handlerMethod.getMethod().getName();
            return className + "-" + methodName;
        }
        if (request != null && request.getRequestURI() != null) {
            String url = request.getRequestURI();
            String lowerUrl = url.toLowerCase();
            if (lowerUrl.contains("product")) {
                return "ProductController-unknownMethod";
            } else if (lowerUrl.contains("order")) {
                return "OrderController-unknownMethod";
            }
        }
        return "GlobalExceptionHandler-unknownMethod";
    }

    private String resolveTransactionType(String url) {
        if (url != null) {
            String lowerUrl = url.toLowerCase();
            if (lowerUrl.contains("product")) {
                return "PRODUCT";
            }
            if (lowerUrl.contains("order")) {
                return "ORDER";
            }
        }
        return "UNKNOWN";
    }
}