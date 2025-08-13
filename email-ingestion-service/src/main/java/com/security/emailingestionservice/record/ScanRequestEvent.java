package com.security.emailingestionservice.record;

import io.micronaut.serde.annotation.Serdeable;

@Serdeable
public record ScanRequestEvent(
    String emailId,
    String recipient
) {}