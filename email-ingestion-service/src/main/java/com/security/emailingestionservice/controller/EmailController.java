package com.security.emailingestionservice.controller;

import com.security.emailingestionservice.Kafka.EmailEventProducer;
import com.security.emailingestionservice.service.EmailService;
import com.security.emailingestionservice.dto.EmailRequest;
import com.security.emailingestionservice.dto.EmailResponse;
import com.security.emailingestionservice.record.EmailReceviedEvent;
import com.security.emailingestionservice.record.ScanRequestEvent;

import io.micronaut.core.annotation.Nullable;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.annotation.PathVariable;
import io.micronaut.http.annotation.Post;
import io.micronaut.http.annotation.QueryValue;
import io.micronaut.http.annotation.Status;
import io.micronaut.http.annotation.Body;
import io.micronaut.validation.Validated;
import jakarta.validation.Valid;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.util.UUID;
import jakarta.inject.Inject;

@Controller("/api/v1/emails")
@Validated
public class EmailController 
{
    private final EmailService emailService;
    private final EmailEventProducer eventProducer;
    
    @Inject
    public EmailController(EmailService emailService, EmailEventProducer eventProducer) {
        this.emailService = emailService;
        this.eventProducer = eventProducer;
    }
    
    @Post
    @Status(HttpStatus.CREATED)
    public Mono<EmailResponse> receiveEmail(@Valid @Body EmailRequest request)
    {
        return emailService.processEmail(request)
        .doOnSuccess(email ->{
            // publish to Kafka for async processing
            eventProducer.sendEmailRecived(
                email.getId().toString(),
                new EmailReceviedEvent(
                    email.getId().toString(),
                    email.getSender(),
                    email.getRecipient(),
                    email.getSubject(),
                    email.getReceivedAt()
                )
            );
            
            // Also send scan request
            eventProducer.requestScan(
                email.getId().toString(),
                new ScanRequestEvent(
                    email.getId().toString(),
                    email.getRecipient()
                )
            );
        });
    }

    @Get("/{id}")
    public Mono<EmailResponse> getEmail(@PathVariable UUID id){
        return emailService.findById(id);
    }

    @Get
    public Flux<EmailResponse> getThreats(@QueryValue @Nullable Double minScore){
        return emailService.findThreats(minScore);
    }
}
