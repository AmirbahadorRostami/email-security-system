package com.security.emailingestionservice.dto;

import io.micronaut.serde.annotation.Serdeable;
import io.micronaut.core.annotation.Introspected;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import java.util.List;

@Serdeable
@Introspected
public class EmailRequest {
    
    @NotBlank(message = "Sender is required")
    @Email(message = "Sender must be a valid email address")
    private String sender;
    
    @NotBlank(message = "Recipient is required")
    @Email(message = "Recipient must be a valid email address")
    private String recipient;
    
    @Size(max = 500, message = "Subject must not exceed 500 characters")
    private String subject;
    
    @NotBlank(message = "Body is required")
    @Size(max = 50000, message = "Body must not exceed 50000 characters")
    private String body;
    
    private List<String> attachments;

    public EmailRequest() {}

    public EmailRequest(String sender, String recipient, String subject, String body, List<String> attachments) {
        this.sender = sender;
        this.recipient = recipient;
        this.subject = subject;
        this.body = body;
        this.attachments = attachments;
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
}