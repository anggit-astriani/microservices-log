package com.programming.anggit.shared_log_lib.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogEvent {

    private LocalDateTime createdAt;

    private String createdBy;

    private String correlationId;

    private String tagService;

    private String transactionType;

    private String httpUrl;

    private String request;

    private String response;

    private String errorCode;

    private String errorMessage;

    private Protocol protocol;
}
