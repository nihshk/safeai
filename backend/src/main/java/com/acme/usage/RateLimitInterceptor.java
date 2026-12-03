package com.acme.usage;

import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {
    private static final int LIMIT = 60;
    private static final long WINDOW_MS = 60_000;
    private record Bucket(long started, int count) {}
    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();
    @Override public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String key = request.getRemoteAddr(); long now = System.currentTimeMillis();
        Bucket bucket = buckets.compute(key, (ignored, current) -> current == null || now - current.started() >= WINDOW_MS ? new Bucket(now, 1) : new Bucket(current.started(), current.count() + 1));
        if (bucket.count() <= LIMIT) return true;
        response.setStatus(429); response.setContentType("application/problem+json");
        response.getWriter().write("{\"type\":\"about:blank\",\"title\":\"Too Many Requests\",\"status\":429,\"detail\":\"Request limit is 60 per minute.\",\"timestamp\":\"" + Instant.now() + "\"}");
        return false;
    }
}
