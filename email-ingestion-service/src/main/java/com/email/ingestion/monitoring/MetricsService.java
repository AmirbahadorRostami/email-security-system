package com.email.ingestion.monitoring;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.inject.Singleton;
import jakarta.inject.Inject;

@Singleton
public class MetricsService {
    
    private final Counter emailsProcessedCounter;
    private final Counter emailsFailedCounter;
    private final Timer emailProcessingTimer;
    private final Counter threatsDetectedCounter;
    
    @Inject
    public MetricsService(MeterRegistry meterRegistry) {
        this.emailsProcessedCounter = Counter.builder("emails.processed.total")
            .description("Total number of emails processed")
            .register(meterRegistry);
            
        this.emailsFailedCounter = Counter.builder("emails.failed.total")
            .description("Total number of failed email processing")
            .register(meterRegistry);
            
        this.emailProcessingTimer = Timer.builder("email.processing.duration")
            .description("Time taken to process emails")
            .register(meterRegistry);
            
        this.threatsDetectedCounter = Counter.builder("threats.detected.total")
            .description("Total number of threats detected")
            .register(meterRegistry);
    }
    
    public void incrementEmailsProcessed() {
        emailsProcessedCounter.increment();
    }
    
    public void incrementEmailsFailed() {
        emailsFailedCounter.increment();
    }
    
    public Timer.Sample startEmailProcessingTimer() {
        return Timer.start();
    }
    
    public void stopEmailProcessingTimer(Timer.Sample sample) {
        sample.stop(emailProcessingTimer);
    }
    
    public void incrementThreatsDetected() {
        threatsDetectedCounter.increment();
    }
}