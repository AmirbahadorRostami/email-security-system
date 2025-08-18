package com.example.threatanalysisservice.service;

import jakarta.inject.Singleton;
import com.example.threatanalysisservice.record.ScanRequestEvent;

public interface ThreatDetectors {
    Double detectPhishing(ScanRequestEvent event);
    Double detectMalware(ScanRequestEvent event);
    Double detectSpam(ScanRequestEvent event);
}

@Singleton
class BasicThreatDetectors implements ThreatDetectors {
    
    @Override
    public Double detectPhishing(ScanRequestEvent event) {
        // Basic phishing detection logic
        String subject = event.recipient(); // Using available field
        if (subject != null && subject.toLowerCase().contains("urgent")) {
            return 0.7;
        }
        return 0.1;
    }
    
    @Override
    public Double detectMalware(ScanRequestEvent event) {
        // Basic malware detection logic
        return 0.2; // Default low score
    }
    
    @Override
    public Double detectSpam(ScanRequestEvent event) {
        // Basic spam detection logic
        return 0.3; // Default low score
    }
}