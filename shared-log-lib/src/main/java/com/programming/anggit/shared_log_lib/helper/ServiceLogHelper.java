package com.programming.anggit.shared_log_lib.helper;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.programming.anggit.shared_log_lib.exception.BusinessException;
import com.programming.anggit.shared_log_lib.model.LogParam;
import com.programming.anggit.shared_log_lib.model.Protocol;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ServiceLogHelper {

    private final LogHelper logHelper;

    public BusinessException logAndThrowServiceException(HttpStatus status, String tagService, String transactionType, String message) {
        BusinessException ex = new BusinessException(status, message);

        if (logHelper != null) {
            logHelper.log(LogParam.builder()
                    .tagService(tagService)
                    .transactionType(transactionType)
                    .httpUrl(null)
                    .protocol(Protocol.REST)
                    .errorCode(String.valueOf(status.value()))
                    .exception(ex)
                    .build());
        }

        return ex;
    }
}