package com.programming.anggit.shared_log_lib.middleware;

import com.programming.anggit.shared_log_lib.constant.CorrelationHeader;
import com.programming.anggit.shared_log_lib.context.CorrelationContext;
import com.programming.anggit.shared_log_lib.correlation.CorrelationIdGenerator;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class CorrelationIdFilter extends OncePerRequestFilter {

    private final String servicePrefix;

    public CorrelationIdFilter(String servicePrefix) {
        this.servicePrefix = servicePrefix;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String correlationId = request.getHeader(CorrelationHeader.CORRELATION_ID);

        if (correlationId == null || correlationId.isBlank()) {
            correlationId = CorrelationIdGenerator.generate(servicePrefix);
        }

        try {
            CorrelationContext.set(correlationId);

            request.setAttribute("correlationId", correlationId);
            response.setHeader(CorrelationHeader.CORRELATION_ID, correlationId);

            filterChain.doFilter(request, response);

        } finally {
            CorrelationContext.clear();
        }
    }
}
