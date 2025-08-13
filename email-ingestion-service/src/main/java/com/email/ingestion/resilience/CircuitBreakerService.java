package com.email.ingestion.resilience;

import jakarta.inject.Singleton;
import reactor.core.publisher.Mono;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

@Singleton
public class CircuitBreakerService {
    
    private enum State {
        CLOSED, OPEN, HALF_OPEN
    }
    
    private static final int FAILURE_THRESHOLD = 5;
    private static final Duration RECOVERY_TIMEOUT = Duration.ofSeconds(30);
    
    private final AtomicInteger failureCount = new AtomicInteger(0);
    private final AtomicReference<State> state = new AtomicReference<>(State.CLOSED);
    private final AtomicReference<Instant> lastFailureTime = new AtomicReference<>();
    
    public <T> Mono<T> executeWithCircuitBreaker(Mono<T> operation, String operationName) {
        if (isCircuitOpen()) {
            return Mono.error(new RuntimeException("Circuit breaker is OPEN for " + operationName));
        }
        
        return operation
            .doOnSuccess(result -> onSuccess())
            .doOnError(error -> onFailure())
            .onErrorResume(error -> {
                if (state.get() == State.HALF_OPEN) {
                    state.set(State.OPEN);
                }
                return Mono.error(error);
            });
    }
    
    private boolean isCircuitOpen() {
        State currentState = state.get();
        
        if (currentState == State.CLOSED) {
            return false;
        }
        
        if (currentState == State.OPEN) {
            Instant lastFailure = lastFailureTime.get();
            if (lastFailure != null && 
                Duration.between(lastFailure, Instant.now()).compareTo(RECOVERY_TIMEOUT) > 0) {
                // Transition to HALF_OPEN
                state.compareAndSet(State.OPEN, State.HALF_OPEN);
                return false;
            }
            return true;
        }
        
        // HALF_OPEN state - allow one request through
        return false;
    }
    
    private void onSuccess() {
        failureCount.set(0);
        state.set(State.CLOSED);
    }
    
    private void onFailure() {
        int failures = failureCount.incrementAndGet();
        lastFailureTime.set(Instant.now());
        
        if (failures >= FAILURE_THRESHOLD) {
            state.set(State.OPEN);
        }
    }
    
    public String getStatus() {
        return String.format("State: %s, Failures: %d", 
            state.get(), failureCount.get());
    }
}