package com.aijobhunter.config;

import com.aijobhunter.common.error.ProblemDetailWriter;
import com.aijobhunter.common.port.RateLimiterPort;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Rate limiting filter for auth and AI endpoints. Delegates to {@link RateLimiterPort}
 * (Redis in production; no in-memory window map).
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
public class RateLimitFilter extends OncePerRequestFilter {

    private final ProblemDetailWriter problemDetailWriter;
    private final RateLimiterPort rateLimiter;
    private final int authLimitPerMinute;
    private final int aiLimitPerMinute;

    public RateLimitFilter(
            ProblemDetailWriter problemDetailWriter,
            RateLimiterPort rateLimiter,
            @Value("${app.rate-limit.auth-per-minute:30}") int authLimitPerMinute,
            @Value("${app.rate-limit.ai-per-minute:20}") int aiLimitPerMinute) {
        this.problemDetailWriter = problemDetailWriter;
        this.rateLimiter = rateLimiter;
        this.authLimitPerMinute = authLimitPerMinute;
        this.aiLimitPerMinute = aiLimitPerMinute;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = request.getRequestURI();
        Integer limit = null;
        String category = null;
        if (path.startsWith("/api/v1/auth/")) {
            limit = authLimitPerMinute;
            category = "auth";
        } else if (isAiHeavyPath(path)) {
            limit = aiLimitPerMinute;
            category = "ai";
        }
        if (limit != null) {
            String key = request.getRemoteAddr() + ":" + category;
            if (!rateLimiter.tryAcquire(key, limit, 60)) {
                problemDetailWriter.write(
                        request,
                        response,
                        429,
                        "RATE_LIMITED",
                        "Too Many Requests",
                        "Too many requests. Please retry later.");
                return;
            }
        }
        filterChain.doFilter(request, response);
    }

    /**
     * Gen-1 AI plus Gen-2 paths that trigger LLM or heavy parse/match work.
     */
    private static boolean isAiHeavyPath(String path) {
        return path.startsWith("/api/v1/ai/")
                || path.startsWith("/api/v1/job-intelligence/")
                || path.startsWith("/api/v1/candidate-intelligence/")
                || path.startsWith("/api/v1/resume-optimizer/")
                || path.startsWith("/api/v1/resume-parser/");
    }
}
