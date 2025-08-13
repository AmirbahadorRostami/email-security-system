package com.email.ingestion.health;

import io.micronaut.health.HealthStatus;
import io.micronaut.management.health.indicator.HealthIndicator;
import io.micronaut.management.health.indicator.HealthResult;
import jakarta.inject.Singleton;
import org.reactivestreams.Publisher;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;

@Singleton
public class EmailServiceHealthIndicator implements HealthIndicator {
    
    @Override
    public Publisher<HealthResult> getResult() {
        return Mono.fromCallable(() -> {
            try {
                // Check database connectivity
                boolean dbHealthy = checkDatabaseHealth();
                
                // Check Redis connectivity
                boolean redisHealthy = checkRedisHealth();
                
                // Check Kafka connectivity
                boolean kafkaHealthy = checkKafkaHealth();
                
                if (dbHealthy && redisHealthy && kafkaHealthy) {
                    return HealthResult.builder("email-service")
                        .status(HealthStatus.UP)
                        .details(Map.of(
                            "database", "UP",
                            "redis", "UP", 
                            "kafka", "UP",
                            "uptime", System.currentTimeMillis()
                        ))
                        .build();
                } else {
                    return HealthResult.builder("email-service")
                        .status(HealthStatus.DOWN)
                        .details(Map.of(
                            "database", dbHealthy ? "UP" : "DOWN",
                            "redis", redisHealthy ? "UP" : "DOWN",
                            "kafka", kafkaHealthy ? "UP" : "DOWN"
                        ))
                        .build();
                }
            } catch (Exception e) {
                return HealthResult.builder("email-service")
                    .status(HealthStatus.DOWN)
                    .exception(e)
                    .build();
            }
        })
        .timeout(Duration.ofSeconds(5))
        .onErrorReturn(HealthResult.builder("email-service")
            .status(HealthStatus.DOWN)
            .details(Map.of("error", "Health check timeout"))
            .build());
    }
    
    private boolean checkDatabaseHealth() {
        // In production, perform actual database connectivity check
        return true;
    }
    
    private boolean checkRedisHealth() {
        // In production, perform actual Redis connectivity check
        return true;
    }
    
    private boolean checkKafkaHealth() {
        // In production, perform actual Kafka connectivity check
        return true;
    }
}