package com.security.incidentmanagmentservice.service;

import jakarta.inject.Singleton;
import jakarta.inject.Inject;
import com.security.incidentmanagmentservice.entity.Incident;
import com.security.incidentmanagmentservice.entity.IncidentStatus;
import com.security.incidentmanagmentservice.entity.IncidentSeverity;
import com.security.incidentmanagmentservice.repository.IncidentRepository;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;
import java.util.UUID;
import java.time.Instant;

@Singleton
public class IncidentService {
    
    private final IncidentRepository incidentRepository;
    
    @Inject
    public IncidentService(IncidentRepository incidentRepository) {
        this.incidentRepository = incidentRepository;
    }
    
    public Mono<Incident> createIncident(UUID emailId, String threatType, IncidentSeverity severity) {
        return Mono.fromCallable(() -> {
            Incident incident = new Incident();
            incident.setEmailId(emailId);
            incident.setThreatType(threatType);
            incident.setSeverity(severity);
            incident.setStatus(IncidentStatus.OPEN);
            incident.setCreatedAt(Instant.now());
            return incidentRepository.save(incident);
        });
    }
    
    public Mono<Incident> updateIncidentStatus(UUID incidentId, IncidentStatus status) {
        return Mono.fromCallable(() -> {
            return incidentRepository.findById(incidentId)
                .map(incident -> {
                    incident.setStatus(status);
                    return incidentRepository.update(incident);
                })
                .orElseThrow(() -> new RuntimeException("Incident not found: " + incidentId));
        });
    }
    
    public Flux<Incident> getIncidentsByStatus(IncidentStatus status) {
        return Flux.fromIterable(incidentRepository.findByStatus(status));
    }
    
    public Flux<Incident> getIncidentsBySeverity(IncidentSeverity severity) {
        return Flux.fromIterable(incidentRepository.findBySeverity(severity));
    }
    
    public Mono<Incident> assignIncident(UUID incidentId, String assignedTo) {
        return Mono.fromCallable(() -> {
            return incidentRepository.findById(incidentId)
                .map(incident -> {
                    incident.setAssignedTo(assignedTo);
                    incident.setStatus(IncidentStatus.IN_PROGRESS);
                    return incidentRepository.update(incident);
                })
                .orElseThrow(() -> new RuntimeException("Incident not found: " + incidentId));
        });
    }
}