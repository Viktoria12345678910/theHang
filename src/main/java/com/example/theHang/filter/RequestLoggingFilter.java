package com.example.theHang.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String requestId = UUID.randomUUID().toString().substring(0, 8);
        long startNanos = System.nanoTime();

        String method = request.getMethod();
        String uri = request.getRequestURI();

        log.info("[{}] -> {} {}", requestId, method, uri);

        try {
            filterChain.doFilter(request, response);
            long durationMs = (System.nanoTime() - startNanos) / 1_000_000;
            int status = response.getStatus();

            if (status >= 500) {
                log.error("[{}] <- {} {} status={} ({} ms)", requestId, method, uri, status, durationMs);
            } else if (status >= 400 || durationMs > 1000) {
                log.warn("[{}] <- {} {} status={} ({} ms)", requestId, method, uri, status, durationMs);
            } else {
                log.info("[{}] <- {} {} status={} ({} ms)", requestId, method, uri, status, durationMs);
            }
        } catch (Exception ex) {
            long durationMs = (System.nanoTime() - startNanos) / 1_000_000;
            log.error("[{}] !! {} {} failed after {} ms: {}", requestId, method, uri, durationMs, ex.getMessage(), ex);
            throw ex;
        }
    }
}
