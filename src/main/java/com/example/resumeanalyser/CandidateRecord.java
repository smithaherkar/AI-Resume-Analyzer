package com.example.resumeanalyser;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "scanned_resumes")
public class CandidateRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileName;
    private int finalScore;
    private LocalDateTime scanDate = LocalDateTime.now();

    // Default Constructor
    public CandidateRecord() {}

    public CandidateRecord(String fileName, int finalScore) {
        this.fileName = fileName;
        this.finalScore = finalScore;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public int getFinalScore() { return finalScore; }
    public void setFinalScore(int finalScore) { this.finalScore = finalScore; }
    public LocalDateTime getScanDate() { return scanDate; }
}