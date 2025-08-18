package com.example.threatanalysisservice.kafka;

import io.micronaut.configuration.kafka.annotation.KafkaListener;
import io.micronaut.configuration.kafka.annotation.KafkaKey;
import io.micronaut.configuration.kafka.annotation.Topic;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import com.example.threatanalysisservice.service.ThreatAnalyzer;
import com.example.threatanalysisservice.model.ThreatAnalysisResult;
import com.example.threatanalysisservice.record.ScanRequestEvent;

@Singleton
@KafkaListener(groupId = "threat-analysis-group")
public class EmailScanConsumer {
    private final ThreatAnalyzer analyzer;
    private final ThreatEventProducer producer;

    @Inject
    public EmailScanConsumer(ThreatAnalyzer analyzer, ThreatEventProducer producer) {
        this.analyzer = analyzer;
        this.producer = producer;
    }


    @Topic("scan-requests")
    public void processScanRequest(@KafkaKey String emailId, ScanRequestEvent event)
    {
        try
        {
            // perform threat analysis
            ThreatAnalysisResult result = analyzer.analyze(event);
            // Store result in MongoDb
            saveAnalysisResult(emailId, result);
            //publish result
            producer.publishResult(emailId,result);
            
        }
        catch(Exception e)
        {  
            handleError(emailId, e);
        }
    }

    private void saveAnalysisResult(String emailId, ThreatAnalysisResult result) {
        // TODO: Implement MongoDB save logic
    }

    private void handleError(String emailId, Exception e) {
        // TODO: Implement error handling
    }
}
