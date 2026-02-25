package com.example.resumeanalyser;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class AnalyzerService {

    @Autowired
    private CandidateRepository candidateRepository; // <-- Added Database Repository

    private static final List<String> KEY_SKILLS = Arrays.asList("Java", "Spring", "SQL", "React", "Python", "Data Structures", "Git");

    public AnalysisResult analyze(MultipartFile file) throws IOException {
        String text = extractText(file).toLowerCase();
        int score = 0;
        
        List<String> foundSkills = new ArrayList<>();
        List<String> suggestions = new ArrayList<>();
        List<String> courses = new ArrayList<>();

        for (String skill : KEY_SKILLS) {
            if (text.contains(skill.toLowerCase())) {
                score += 15;
                foundSkills.add(skill);
            } else {
                if (skill.equals("Java")) {
                    suggestions.add("Improvement: Your resume is missing core backend languages like Java.");
                    courses.add("Course: 'Java Programming Masterclass' on Udemy");
                }
                if (skill.equals("React")) {
                    suggestions.add("Improvement: Adding a modern frontend framework will boost your profile.");
                    courses.add("Course: 'React - The Complete Guide'");
                }
            }
        }

        if (!text.contains("@") || !text.contains(".com")) {
            suggestions.add("Critical: Ensure your Email ID is clearly visible.");
            score -= 20;
        }

        if (score > 100) score = 100;
        if (score < 0) score = 0;

        // --- DATABASE SAVE START ---
        CandidateRecord record = new CandidateRecord(file.getOriginalFilename(), score);
        candidateRepository.save(record);
        // --- DATABASE SAVE END ---

        return new AnalysisResult(score, foundSkills, suggestions, courses);
    }

    private String extractText(MultipartFile file) throws IOException {
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }
}