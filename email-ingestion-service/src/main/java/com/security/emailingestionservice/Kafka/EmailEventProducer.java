package com.security.emailingestionservice.Kafka;

import com.security.emailingestionservice.record.EmailReceviedEvent;
import com.security.emailingestionservice.record.ScanRequestEvent;

import io.micronaut.configuration.kafka.annotation.KafkaClient;
import io.micronaut.configuration.kafka.annotation.KafkaKey;
import io.micronaut.configuration.kafka.annotation.Topic;


@KafkaClient
public interface EmailEventProducer {
    
    @Topic("email-received")
    void sendEmailRecived(@KafkaKey String emailId, EmailReceviedEvent event);    

    @Topic("email-scan-request")
    void requestScan(@KafkaKey String emailID, ScanRequestEvent event);
}


