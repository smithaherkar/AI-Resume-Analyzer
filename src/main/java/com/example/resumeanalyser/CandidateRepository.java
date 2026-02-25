package com.example.resumeanalyser;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CandidateRepository extends JpaRepository<CandidateRecord, Long> {
    // Spring Boot automatically gives us .save(), .findAll(), etc.
}