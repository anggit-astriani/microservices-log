package com.programming.anggit.shared_log_lib.model;

import com.programming.anggit.shared_log_lib.context.CorrelationContext;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T> {

    private String correlationId;
    private int status;
    private String message;
    private T data;

    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .correlationId(CorrelationContext.get())
                .status(200)
                .message("Success")
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> success(int status, String message, T data) {
        return ApiResponse.<T>builder()
                .correlationId(CorrelationContext.get())
                .status(status)
                .message(message)
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> error(int status, String message) {
        return ApiResponse.<T>builder()
                .correlationId(CorrelationContext.get())
                .status(status)
                .message(message)
                .data(null)
                .build();
    }

    public static <T> ApiResponse<T> error(int status, String message, T errorDetails) {
        return ApiResponse.<T>builder()
                .correlationId(CorrelationContext.get())
                .status(status)
                .message(message)
                .data(errorDetails)
                .build();
    }
}
