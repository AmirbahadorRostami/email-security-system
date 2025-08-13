package com.security.emailingestionservice.service;

import java.time.Instant;
import java.util.UUID;

import com.security.emailingestionservice.repository.EmailRepository;
import com.security.emailingestionservice.domain.Email;
import com.security.emailingestionservice.domain.EmailStatus;
import com.security.emailingestionservice.dto.EmailRequest;
import com.security.emailingestionservice.dto.EmailResponse;

import io.lettuce.core.RedisClient;
import io.micronaut.cache.annotation.Cacheable;
import jakarta.inject.Singleton;
import jakarta.inject.Inject;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Singleton
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    
    private final EmailRepository emailRepository;
    private final RedisClient redisClient;

    @Inject
    public EmailService(EmailRepository emailRepository, 
                       RedisClient redisClient) {
        this.emailRepository = emailRepository;
        this.redisClient = redisClient;
    }

    @Cacheable("emails")
    public Mono<EmailResponse> findById(UUID id) {
        return Mono.fromCallable(() -> emailRepository.findById(id))
                .map(optional -> optional.orElseThrow(() -> 
                    new RuntimeException("Email not found with id: " + id)))
                .map(this::toResponse)
                .doOnError(error -> log.error("Error finding email by id: {}", id, error));
    }

    public Mono<EmailResponse> processEmail(@Valid EmailRequest request) {
        return Mono.fromCallable(() -> {
            // Validate email
            validateEmail(request);
            
            // Create email entity
            Email email = new Email();
            email.setSender(request.getSender());
            email.setRecipient(request.getRecipient());
            email.setSubject(request.getSubject());
            email.setBody(request.getBody());
            email.setAttachments(request.getAttachments());
            email.setStatus(EmailStatus.PENDING);
            email.setReceivedAt(Instant.now());
            
            // Save email
            Email savedEmail = emailRepository.save(email);
            
            // Metrics removed for simplicity
            
            return toResponse(savedEmail);
        })
        .doOnError(error -> {
            log.error("Error processing email from: {}", request.getSender(), error);
        });
    }

    public Flux<EmailResponse> findThreats(Double minScore) {
        if (minScore == null) {
            minScore = 0.5; // Default threshold
        }
        
        final Double threshold = minScore;
        return Flux.fromIterable(emailRepository.findByThreatScoreGreaterThanEqual(threshold))
                .map(this::toResponse)
                .doOnNext(email -> log.debug("Found threat email: {} with score: {}", 
                    email.getId(), email.getThreatScore()));
    }

    private EmailResponse toResponse(Email email) {
        return new EmailResponse(
            email.getId(),
            email.getSender(),
            email.getRecipient(),
            email.getSubject(),
            email.getBody(),
            email.getAttachments(),
            email.getStatus(),
            email.getThreatScore(),
            email.getReceivedAt()
        );
    }

    private void validateEmail(EmailRequest request) {
        if (request.getSender() == null || request.getSender().trim().isEmpty()) {
            throw new IllegalArgumentException("Sender is required");
        }
        if (request.getRecipient() == null || request.getRecipient().trim().isEmpty()) {
            throw new IllegalArgumentException("Recipient is required");
        }
        if (request.getBody() == null || request.getBody().trim().isEmpty()) {
            throw new IllegalArgumentException("Email body is required");
        }
        
        // Additional validations can be added here
        if (!isValidEmail(request.getSender())) {
            throw new IllegalArgumentException("Invalid sender email format");
        }
        if (!isValidEmail(request.getRecipient())) {
            throw new IllegalArgumentException("Invalid recipient email format");
        }
    }

    private boolean isValidEmail(String email) {
        // Simple email validation - in production, use a proper email validator
        return email != null && email.contains("@") && email.contains(".");
    }

    private Mono<Boolean> checkRateLimit(String sender) {
        // Simple rate limiting implementation
        // In production, this would use Redis for distributed rate limiting
        return Mono.just(true); // For now, allow all requests
    }
}