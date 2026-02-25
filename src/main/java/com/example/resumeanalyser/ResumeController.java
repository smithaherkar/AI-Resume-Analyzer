package com.example.resumeanalyser;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

@RestController
@CrossOrigin(origins = "*") // Allows your Frontend to connect
public class ResumeController {

    @Autowired
    private AnalyzerService analyzerService;

    @PostMapping("/analyze")
    public ResponseEntity<AnalysisResult> analyzeResume(@RequestParam("file") MultipartFile file) {
        try {
            AnalysisResult result = analyzerService.analyze(file);
            return ResponseEntity.ok(result);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}