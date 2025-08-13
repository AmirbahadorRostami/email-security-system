package com.example.threatanalysisservice.model;

import io.micronaut.serde.annotation.Serdeable;
import io.micronaut.core.annotation.Introspected;
import java.time.Instant;

@Serdeable
@Introspected
public record ThreatAnalysisResult(
    String emailId,
    Double threatScore,
    String threatLevel,
    Instant analysisTime
) {}