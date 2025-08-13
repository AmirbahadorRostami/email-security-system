package com.email.ingestion.exception;

import io.micronaut.context.annotation.Requires;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.Produces;
import io.micronaut.http.server.exceptions.ExceptionHandler;
import jakarta.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.Map;

@Produces
@Singleton
@Requires(classes = {Exception.class, ExceptionHandler.class})
public class GlobalExceptionHandler implements ExceptionHandler<Exception, HttpResponse<ErrorResponse>> {
    
    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    
    @Override
    public HttpResponse<ErrorResponse> handle(HttpRequest request, Exception exception) {
        LOG.error("Unhandled exception in request: {} {}", request.getMethod(), request.getPath(), exception);
        
        HttpStatus status = determineHttpStatus(exception);
        ErrorResponse error = new ErrorResponse(
            status.getCode(),
            exception.getMessage(),
            request.getPath(),
            Instant.now()
        );
        
        return HttpResponse.status(status).body(error);
    }
    
    private HttpStatus determineHttpStatus(Exception exception) {
        if (exception instanceof ValidationException) {
            return HttpStatus.BAD_REQUEST;
        } else if (exception instanceof SecurityException) {
            return HttpStatus.FORBIDDEN;
        } else if (exception instanceof IllegalArgumentException) {
            return HttpStatus.BAD_REQUEST;
        } else if (exception instanceof RuntimeException && exception.getMessage().contains("not found")) {
            return HttpStatus.NOT_FOUND;
        }
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }
}

record ErrorResponse(
    int status,
    String message,
    String path,
    Instant timestamp
) {}