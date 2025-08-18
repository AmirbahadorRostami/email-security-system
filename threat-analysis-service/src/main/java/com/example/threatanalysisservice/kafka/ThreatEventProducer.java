package com.example.threatanalysisservice.kafka;

import io.micronaut.configuration.kafka.annotation.KafkaClient;
import io.micronaut.configuration.kafka.annotation.Topic;
import com.example.threatanalysisservice.model.ThreatAnalysisResult;

@KafkaClient
public interface ThreatEventProducer {
    
    @Topic("threat-results")
    void publishResult(String emailId, ThreatAnalysisResult result);
}