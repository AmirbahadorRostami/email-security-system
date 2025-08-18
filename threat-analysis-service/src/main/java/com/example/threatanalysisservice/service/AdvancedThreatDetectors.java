package com.example.threatanalysisservice.service;

import jakarta.inject.Singleton;
import com.example.threatanalysisservice.record.ScanRequestEvent;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

@Singleton
public class AdvancedThreatDetectors implements ThreatDetectors {
    
    private static final List<String> PHISHING_KEYWORDS = Arrays.asList(
        "urgent", "verify", "suspend", "click", "confirm", "bank", "account",
        "security", "update", "expire", "immediately", "action required"
    );
    
    private static final List<String> SUSPICIOUS_DOMAINS = Arrays.asList(
        "bit.ly", "tinyurl", "t.co", "short.link", "suspicious.com"
    );
    
    private static final Pattern URL_PATTERN = Pattern.compile(
        "https?://[\\w\\-]+(\\.[\\w\\-]+)+([\\w\\-\\.,@?^=%&:/~\\+#]*[\\w\\-\\@?^=%&/~\\+#])?"
    );
    
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}"
    );
    
    @Override
    public Double detectPhishing(ScanRequestEvent event) {
        double score = 0.0;
        String content = event.recipient().toLowerCase(); // Using available field as content
        
        // Check for phishing keywords
        long keywordCount = PHISHING_KEYWORDS.stream()
            .mapToLong(keyword -> countOccurrences(content, keyword))
            .sum();
        score += Math.min(keywordCount * 0.15, 0.6);
        
        // Check for suspicious URLs
        if (containsSuspiciousUrls(content)) {
            score += 0.3;
        }
        
        // Check for urgency indicators
        if (content.contains("urgent") || content.contains("immediate")) {
            score += 0.2;
        }
        
        // Check for credential harvesting patterns
        if (content.contains("login") && content.contains("verify")) {
            score += 0.25;
        }
        
        return Math.min(score, 1.0);
    }
    
    @Override
    public Double detectMalware(ScanRequestEvent event) {
        double score = 0.0;
        String content = event.recipient().toLowerCase();
        
        // Check for malware-related keywords
        if (content.contains("attachment") || content.contains("download")) {
            score += 0.3;
        }
        
        // Check for executable file extensions in content
        if (containsExecutableReferences(content)) {
            score += 0.4;
        }
        
        // Check for suspicious file sharing services
        if (content.contains("dropbox") || content.contains("drive.google")) {
            score += 0.2;
        }
        
        return Math.min(score, 1.0);
    }
    
    @Override
    public Double detectSpam(ScanRequestEvent event) {
        double score = 0.0;
        String content = event.recipient().toLowerCase();
        
        // Check for spam indicators
        if (content.contains("free") || content.contains("offer") || content.contains("deal")) {
            score += 0.2;
        }
        
        // Check for excessive caps or exclamation marks
        if (hasExcessiveCapsOrExclamation(content)) {
            score += 0.3;
        }
        
        // Check for typical spam phrases
        if (content.contains("click here") || content.contains("limited time")) {
            score += 0.25;
        }
        
        // Check for suspicious sender patterns
        if (content.contains("no-reply") || content.contains("noreply")) {
            score += 0.15;
        }
        
        return Math.min(score, 1.0);
    }
    
    private long countOccurrences(String text, String substring) {
        return (text.length() - text.replace(substring, "").length()) / substring.length();
    }
    
    private boolean containsSuspiciousUrls(String content) {
        return SUSPICIOUS_DOMAINS.stream()
            .anyMatch(content::contains);
    }
    
    private boolean containsExecutableReferences(String content) {
        return content.contains(".exe") || content.contains(".bat") || 
               content.contains(".scr") || content.contains(".com") ||
               content.contains(".pif") || content.contains(".jar");
    }
    
    private boolean hasExcessiveCapsOrExclamation(String content) {
        long capsCount = content.chars().filter(Character::isUpperCase).count();
        long exclamationCount = content.chars().filter(ch -> ch == '!').count();
        
        return (capsCount > content.length() * 0.3) || (exclamationCount > 3);
    }
}