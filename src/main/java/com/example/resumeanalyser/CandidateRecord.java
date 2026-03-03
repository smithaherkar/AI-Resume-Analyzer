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
    
    // NEW: Save the Job Description as a large TEXT block in MySQL
    @Column(columnDefinition = "TEXT")
    private String jobDescription; 

    private LocalDateTime scanDate = LocalDateTime.now();

    // Default Constructor
    public CandidateRecord() {}

    // Updated Constructor
    public CandidateRecord(String fileName, int finalScore, String jobDescription) {
        this.fileName = fileName;
        this.finalScore = finalScore;
        this.jobDescription = jobDescription;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public int getFinalScore() { return finalScore; }
    public void setFinalScore(int finalScore) { this.finalScore = finalScore; }
    public String getJobDescription() { return jobDescription; }
    public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }
    public LocalDateTime getScanDate() { return scanDate; }
}