package com.email.ingestion.validation;

import jakarta.inject.Singleton;
import com.email.ingestion.exception.ValidationException;
import com.security.emailingestionservice.dto.EmailRequest;

import java.util.regex.Pattern;
import java.util.List;
import java.util.Arrays;

@Singleton
public class EmailValidationService {
    
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
    );
    
    private static final long MAX_EMAIL_SIZE = 25 * 1024 * 1024; // 25MB
    private static final int MAX_SUBJECT_LENGTH = 255;
    private static final int MAX_BODY_LENGTH = 1024 * 1024; // 1MB
    
    private static final List<String> ALLOWED_ATTACHMENT_TYPES = Arrays.asList(
        "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", 
        "txt", "jpg", "jpeg", "png", "gif"
    );
    
    private static final List<String> DANGEROUS_PATTERNS = Arrays.asList(
        "<script", "javascript:", "vbscript:", "onload=", "onerror="
    );
    
    public void validateEmailRequest(EmailRequest request) {
        if (request == null) {
            throw new ValidationException("Email request cannot be null");
        }
        
        validateEmailAddresses(request);
        validateSubject(request.getSubject());
        validateBody(request.getBody());
        validateAttachments(request.getAttachments());
        sanitizeContent(request);
    }
    
    private void validateEmailAddresses(EmailRequest request) {
        if (request.getSender() == null || request.getSender().trim().isEmpty()) {
            throw new ValidationException("Sender email is required");
        }
        
        if (!EMAIL_PATTERN.matcher(request.getSender()).matches()) {
            throw new ValidationException("Invalid sender email format");
        }
        
        if (request.getRecipient() == null || request.getRecipient().trim().isEmpty()) {
            throw new ValidationException("Recipient email is required");
        }
        
        if (!EMAIL_PATTERN.matcher(request.getRecipient()).matches()) {
            throw new ValidationException("Invalid recipient email format");
        }
    }
    
    private void validateSubject(String subject) {
        if (subject != null && subject.length() > MAX_SUBJECT_LENGTH) {
            throw new ValidationException("Subject line too long (max " + MAX_SUBJECT_LENGTH + " characters)");
        }
        
        if (subject != null && containsDangerousPatterns(subject)) {
            throw new ValidationException("Subject contains potentially dangerous content");
        }
    }
    
    private void validateBody(String body) {
        if (body != null && body.length() > MAX_BODY_LENGTH) {
            throw new ValidationException("Email body too long (max " + MAX_BODY_LENGTH + " characters)");
        }
        
        if (body != null && containsDangerousPatterns(body)) {
            throw new ValidationException("Email body contains potentially dangerous content");
        }
    }
    
    private void validateAttachments(List<String> attachments) {
        if (attachments == null) return;
        
        for (String attachment : attachments) {
            String extension = getFileExtension(attachment);
            if (!ALLOWED_ATTACHMENT_TYPES.contains(extension.toLowerCase())) {
                throw new ValidationException("Attachment type not allowed: " + extension);
            }
        }
    }
    
    private void sanitizeContent(EmailRequest request) {
        // In production, implement proper content sanitization
        // Remove or escape potentially dangerous HTML/JavaScript
    }
    
    private boolean containsDangerousPatterns(String content) {
        String lowerContent = content.toLowerCase();
        return DANGEROUS_PATTERNS.stream()
            .anyMatch(lowerContent::contains);
    }
    
    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return "";
        }
        return filename.substring(lastDotIndex + 1);
    }
}