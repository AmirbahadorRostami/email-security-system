package com.email.ingestion.security;

import io.micronaut.core.annotation.Nullable;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.MutableHttpResponse;
import io.micronaut.http.annotation.Filter;
import io.micronaut.http.filter.HttpServerFilter;
import io.micronaut.http.filter.ServerFilterChain;
import jakarta.inject.Inject;
import org.reactivestreams.Publisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Filter("/api/**")
public class RateLimitingFilter implements HttpServerFilter {
    
    private static final Logger LOG = LoggerFactory.getLogger(RateLimitingFilter.class);
    private static final int DEFAULT_RATE_LIMIT = 100;
    private static final Duration WINDOW_DURATION = Duration.ofMinutes(1);
    
    private final ConcurrentHashMap<String, RateLimitBucket> rateLimitBuckets = new ConcurrentHashMap<>();
    
    @Override
    public Publisher<MutableHttpResponse<?>> doFilter(HttpRequest<?> request, ServerFilterChain chain) {
        String clientId = extractClientId(request);
        
        if (!isWithinRateLimit(clientId)) {
            LOG.warn("Rate limit exceeded for client: {}", clientId);
            return Mono.just(HttpResponse.status(HttpStatus.TOO_MANY_REQUESTS)
                .body("Rate limit exceeded. Please try again later."));
        }
        
        return chain.proceed(request);
    }
    
    private String extractClientId(HttpRequest<?> request) {
        // In production, use actual client identification
        return request.getRemoteAddress().getAddress().getHostAddress();
    }
    
    private boolean isWithinRateLimit(String clientId) {
        Instant now = Instant.now();
        RateLimitBucket bucket = rateLimitBuckets.computeIfAbsent(clientId, 
            k -> new RateLimitBucket(now));
        
        return bucket.isWithinLimit(now);
    }
    
    private static class RateLimitBucket {
        private volatile Instant windowStart;
        private final AtomicInteger requestCount;
        
        public RateLimitBucket(Instant windowStart) {
            this.windowStart = windowStart;
            this.requestCount = new AtomicInteger(0);
        }
        
        public synchronized boolean isWithinLimit(Instant now) {
            if (Duration.between(windowStart, now).compareTo(WINDOW_DURATION) > 0) {
                // Reset window
                windowStart = now;
                requestCount.set(0);
            }
            
            return requestCount.incrementAndGet() <= DEFAULT_RATE_LIMIT;
        }
    }
}