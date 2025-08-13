package com.security.emailingestionservice.repository;

import java.util.List;
import java.util.UUID;

import com.security.emailingestionservice.domain.Email;
import com.security.emailingestionservice.domain.EmailStatus;

import io.micronaut.data.annotation.Query;
import io.micronaut.data.annotation.Repository;
import io.micronaut.data.repository.CrudRepository;
import io.micronaut.http.annotation.QueryValue;

@Repository
public interface EmailRepository extends CrudRepository<Email,UUID> {
    
    List<Email> findByStatus(EmailStatus status);   
    List<Email> findBySenderContaining(String sender);

    @Query("SELECT e FROM Email e WHERE e.threatScore > :threshold")
    List<Email> findHighRiskEmails(@QueryValue("threshold") double threshold);
    
    List<Email> findByThreatScoreGreaterThanEqual(Double threshold);
}
