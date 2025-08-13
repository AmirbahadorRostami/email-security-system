package com.example.threatanalysisservice.service;

import jakarta.inject.Singleton;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import com.email.ingestion.event.ScanRequestEvent;
import com.example.threatanalysisservice.model.ThreatAnalysisResult;

@Singleton
public class ThreatAnalyzer {
   
    private final ThreatDetectors detectors;

    @Inject
    public ThreatAnalyzer(ThreatDetectors detectors) {
        this.detectors = detectors;
    }

    public ThreatAnalysisResult analyze(ScanRequestEvent event){
        
        CompletableFuture<Double> phishingScore = 
        CompletableFuture.supplyAsync(() -> {
            return detectors.detectPhishing(event);
        });

        CompletableFuture<Double> malwareScore = 
        CompletableFuture.supplyAsync(() -> {
            return detectors.detectMalware(event);
        });

        CompletableFuture<Double> spamScore = 
        CompletableFuture.supplyAsync(() -> {
            return detectors.detectSpam(event);
        });


        return CompletableFuture.allOf(
            phishingScore, malwareScore, spamScore
        ).thenApply( v -> {
            double totalScore = Stream.of(
                phishingScore.join(),
                malwareScore.join(),
                spamScore.join()
            ).mapToDouble(Double::doubleValue)
            .max()
            .orElse(0.0);

            return new ThreatAnalysisResult
            (
                event.emailId(),
                totalScore,
                determineThreatLevel(totalScore),
                Instant.now()
            );
        }).join();
    }

    private String determineThreatLevel(double totalScore) {
        if (totalScore >= 0.8) return "HIGH";
        if (totalScore >= 0.5) return "MEDIUM";
        return "LOW";
    }
}
