package com.programming.anggit.shared_log_lib.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Builder
public class LogParam {

    private String tagService;

    private String transactionType;

    private String httpUrl;

    private Object request;

    private Object response;

    private String errorCode;

    private String errorRuntime;

    private Protocol protocol;

    private Exception exception;
}
