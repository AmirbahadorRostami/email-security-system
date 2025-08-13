package com.security.emailingestionservice.dto;

import io.micronaut.serde.annotation.Serdeable;
import io.micronaut.core.annotation.Introspected;
import com.security.emailingestionservice.domain.EmailStatus;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Serdeable
@Introspected
public class EmailResponse {
    
    private UUID id;
    private String sender;
    private String recipient;
    private String subject;
    private String body;
    private List<String> attachments;
    private EmailStatus status;
    private Double threatScore;
    private Instant receivedAt;
    private Instant createdAt;

    public EmailResponse() {}

    public EmailResponse(UUID id, String sender, String recipient, String subject, 
                        String body, List<String> attachments, EmailStatus status, 
                        Double threatScore, Instant receivedAt) {
        this.id = id;
        this.sender = sender;
        this.recipient = recipient;
        this.subject = subject;
        this.body = body;
        this.attachments = attachments;
        this.status = status;
        this.threatScore = threatScore;
        this.receivedAt = receivedAt;
        this.createdAt = receivedAt; // Using receivedAt for createdAt initially
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public List<String> getAttachments() {
        return attachments;
    }

    public void setAttachments(List<String> attachments) {
        this.attachments = attachments;
    }

    public EmailStatus getStatus() {
        return status;
    }

    public void setStatus(EmailStatus status) {
        this.status = status;
    }

    public Double getThreatScore() {
        return threatScore;
    }

    public void setThreatScore(Double threatScore) {
        this.threatScore = threatScore;
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }

    public void setReceivedAt(Instant receivedAt) {
        this.receivedAt = receivedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}