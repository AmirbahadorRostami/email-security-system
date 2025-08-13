package com.security.incidentmanagmentservice.repository;

import io.micronaut.data.annotation.Repository;
import io.micronaut.data.repository.CrudRepository;
import com.security.incidentmanagmentservice.entity.Incident;
import com.security.incidentmanagmentservice.entity.IncidentStatus;
import com.security.incidentmanagmentservice.entity.IncidentSeverity;
import java.util.UUID;
import java.util.List;

@Repository
public interface IncidentRepository extends CrudRepository<Incident, UUID> {
    
    List<Incident> findByStatus(IncidentStatus status);
    
    List<Incident> findBySeverity(IncidentSeverity severity);
    
    List<Incident> findByAssignedTo(String assignedTo);
    
    List<Incident> findByEmailId(UUID emailId);
}