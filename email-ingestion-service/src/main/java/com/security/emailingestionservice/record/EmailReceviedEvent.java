package com.security.emailingestionservice.record;

import io.micronaut.serde.annotation.Serdeable;
import java.time.Instant;

@Serdeable
public record EmailReceviedEvent(
    String emailId,
    String sender,
    String recipient,
    String subject,
    Instant recivedAt
) {}