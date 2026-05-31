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
    private String candidateName;
    private String candidateEmail;
    private int finalScore;
    
    
    @Column(columnDefinition = "TEXT")
    private String jobDescription; 

    // --- 4TH YEAR UPGRADES ---
    private String submissionType; // "SINGLE" or "ZIP_BULK"
    private boolean fraudAlert;    // True if invisible/tiny text is detected
    // -------------------------

    private LocalDateTime scanDate = LocalDateTime.now();

    public CandidateRecord() {}

    public CandidateRecord(String fileName, int finalScore, String jobDescription, String submissionType, boolean fraudAlert, String candidateName, String candidateEmail) {
        this.fileName = fileName;
        this.finalScore = finalScore;
        this.jobDescription = jobDescription;
        this.submissionType = submissionType;
        this.fraudAlert = fraudAlert;
        this.candidateName = candidateName;
        this.candidateEmail = candidateEmail;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public int getFinalScore() { return finalScore; }
    public void setFinalScore(int finalScore) { this.finalScore = finalScore; }
    public String getJobDescription() { return jobDescription; }
    public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }
    public String getSubmissionType() { return submissionType; }
    public void setSubmissionType(String submissionType) { this.submissionType = submissionType; }
    public boolean isFraudAlert() { return fraudAlert; }
    public void setFraudAlert(boolean fraudAlert) { this.fraudAlert = fraudAlert; }
    public LocalDateTime getScanDate() { return scanDate; }
    // --- NEW GETTERS AND SETTERS ---
    
    public String getCandidateName() { 
        return candidateName; 
    }
    
    public void setCandidateName(String candidateName) { 
        this.candidateName = candidateName; 
    }
    
    public String getCandidateEmail() { 
        return candidateEmail; 
    }
    
    public void setCandidateEmail(String candidateEmail) { 
        this.candidateEmail = candidateEmail; 
    }
}