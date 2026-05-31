package com.example.resumeanalyser;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;

@RestController
@CrossOrigin(origins = "*") // Allows your frontend to connect
public class ResumeController {

    @Autowired
    private AnalyzerService analyzerService;

    @Autowired
    private CandidateRepository candidateRepository;

// Endpoint 1: Single Resume Upload
    @PostMapping("/analyze")
    public ResponseEntity<AnalysisResult> analyzeSingle(
            @RequestParam("file") MultipartFile file,
            @RequestParam("jobDescription") String jobDescription,
            @RequestParam(value = "candidateName", defaultValue = "Unknown Candidate") String candidateName,
            @RequestParam(value = "candidateEmail", defaultValue = "unknown@example.com") String candidateEmail) throws IOException {
        
        // If they upload a ZIP file here by mistake, route it to the bulk processor
        if (file.getOriginalFilename().toLowerCase().endsWith(".zip")) {
            analyzerService.analyzeBulkZip(file, jobDescription, candidateName, candidateEmail);
            return ResponseEntity.ok(new AnalysisResult(100, null, List.of("✅ ZIP file processed successfully. Check Admin Dashboard for results!"), null));
        }

        AnalysisResult result = analyzerService.analyzeSingle(file, jobDescription, candidateName, candidateEmail);
        return ResponseEntity.ok(result);
    }

    // Endpoint 2: Admin Dashboard Data Fetcher
    @GetMapping("/admin/records")
    public ResponseEntity<List<CandidateRecord>> getAllRecords() {
        return ResponseEntity.ok(candidateRepository.findAll());
    }
}