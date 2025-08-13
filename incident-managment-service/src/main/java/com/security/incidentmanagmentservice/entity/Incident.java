package main.java.com.security.incidentmanagmentservice.entity;

import jakarta.persistence.*;
import java.util.UUID;
import java.util.List;
import java.time.Instant;

@Entity
@Table(name = "incident")
public class Incident {    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;    

    @Column(name = "email_id")
    private UUID emailId;

    @Enumerated(EnumType.STRING)
    private IncidentSeverity severity;

    @Enumerated(EnumType.STRING)
    private IncidentStatus status;

    @Column(name = "threat_type")
    private String threatType;

    @Column(name = "assigned_to")
    private String assignedTo;

    @OneToMany(cascade = CascadeType.ALL)
    private List<IncidentAction> actions;

    @Column(name = "created_at")
    private Instant createdAt;

    public Incident() {}

    // Getters and setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    
    public UUID getEmailId() { return emailId; }
    public void setEmailId(UUID emailId) { this.emailId = emailId; }
    
    public IncidentSeverity getSeverity() { return severity; }
    public void setSeverity(IncidentSeverity severity) { this.severity = severity; }
    
    public IncidentStatus getStatus() { return status; }
    public void setStatus(IncidentStatus status) { this.status = status; }
    
    public String getThreatType() { return threatType; }
    public void setThreatType(String threatType) { this.threatType = threatType; }
    
    public String getAssignedTo() { return assignedTo; }
    public void setAssignedTo(String assignedTo) { this.assignedTo = assignedTo; }
    
    public List<IncidentAction> getActions() { return actions; }
    public void setActions(List<IncidentAction> actions) { this.actions = actions; }
    
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
