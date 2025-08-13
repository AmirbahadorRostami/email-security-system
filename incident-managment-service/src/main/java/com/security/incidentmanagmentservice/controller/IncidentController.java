package com.security.incidentmanagmentservice.controller;

import io.micronaut.http.annotation.*;
import io.micronaut.http.HttpResponse;
import jakarta.inject.Inject;
import com.security.incidentmanagmentservice.service.IncidentService;
import com.security.incidentmanagmentservice.entity.Incident;
import com.security.incidentmanagmentservice.entity.IncidentStatus;
import com.security.incidentmanagmentservice.entity.IncidentSeverity;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;
import java.util.UUID;

@Controller("/api/incidents")
public class IncidentController {
    
    private final IncidentService incidentService;
    
    @Inject
    public IncidentController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }
    
    @Post
    public Mono<HttpResponse<Incident>> createIncident(
            @Body CreateIncidentRequest request) {
        return incidentService.createIncident(
                UUID.fromString(request.emailId()),
                request.threatType(),
                IncidentSeverity.valueOf(request.severity())
        ).map(HttpResponse::created);
    }
    
    @Put("/{incidentId}/status")
    public Mono<HttpResponse<Incident>> updateStatus(
            @PathVariable UUID incidentId,
            @Body UpdateStatusRequest request) {
        return incidentService.updateIncidentStatus(
                incidentId,
                IncidentStatus.valueOf(request.status())
        ).map(HttpResponse::ok);
    }
    
    @Put("/{incidentId}/assign")
    public Mono<HttpResponse<Incident>> assignIncident(
            @PathVariable UUID incidentId,
            @Body AssignIncidentRequest request) {
        return incidentService.assignIncident(incidentId, request.assignedTo())
                .map(HttpResponse::ok);
    }
    
    @Get("/status/{status}")
    public Flux<Incident> getIncidentsByStatus(@PathVariable String status) {
        return incidentService.getIncidentsByStatus(IncidentStatus.valueOf(status));
    }
    
    @Get("/severity/{severity}")
    public Flux<Incident> getIncidentsBySeverity(@PathVariable String severity) {
        return incidentService.getIncidentsBySeverity(IncidentSeverity.valueOf(severity));
    }
}

record CreateIncidentRequest(String emailId, String threatType, String severity) {}
record UpdateStatusRequest(String status) {}
record AssignIncidentRequest(String assignedTo) {}