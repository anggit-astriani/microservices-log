package com.programming.anggit.shared_log_lib.http;

import com.programming.anggit.shared_log_lib.constant.CorrelationHeader;
import com.programming.anggit.shared_log_lib.context.CorrelationContext;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

import java.io.IOException;

public class CorrelationRestTemplateInterceptor implements ClientHttpRequestInterceptor {

    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
        String correlationId = CorrelationContext.get();

        if (correlationId != null) {
            request.getHeaders().set(CorrelationHeader.CORRELATION_ID, correlationId);
        }

        return execution.execute(request, body);
    }
}
