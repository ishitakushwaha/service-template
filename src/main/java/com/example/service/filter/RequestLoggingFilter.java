package com.example.service.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Servlet filter that:
 * <ol>
 *   <li>Assigns a unique {@code X-Request-ID} to every inbound request.</li>
 *   <li>Propagates the ID via MDC so every log line in the request's thread
 *       automatically includes the correlation ID—no manual plumbing required.</li>
 *   <li>Echoes the ID back in the response header for client-side tracing.</li>
 *   <li>Logs a concise access-log entry at the end of every request.</li>
 * </ol>
 *
 * <p>Why a filter and not an interceptor? Filters run earliest in the pipeline,
 * meaning MDC is set before Spring MVC code runs—so even framework-level
 * exceptions include the correlation ID in their log output.
 */
@Slf4j
@Component
@Order(1)
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final String REQUEST_ID_HEADER = "X-Request-ID";
    private static final String MDC_REQUEST_ID_KEY = "requestId";

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        String requestId = resolveRequestId(request);
        long startTime = System.currentTimeMillis();

        MDC.put(MDC_REQUEST_ID_KEY, requestId);
        response.setHeader(REQUEST_ID_HEADER, requestId);

        try {
            filterChain.doFilter(request, response);
        } finally {
            long durationMs = System.currentTimeMillis() - startTime;
            log.info("method={} uri={} status={} durationMs={}",
                    request.getMethod(),
                    request.getRequestURI(),
                    response.getStatus(),
                    durationMs);
            MDC.clear();
        }
    }

    /**
     * Honor a caller-supplied request ID (useful for distributed tracing),
     * otherwise generate a fresh one.
     */
    private String resolveRequestId(HttpServletRequest request) {
        String incoming = request.getHeader(REQUEST_ID_HEADER);
        return (incoming != null && !incoming.isBlank()) ? incoming : UUID.randomUUID().toString();
    }
}
