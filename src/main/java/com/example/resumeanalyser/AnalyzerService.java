package com.example.resumeanalyser;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.*;

@Service
public class AnalyzerService {

    @Autowired
    private CandidateRepository candidateRepository;

    // A dictionary mapping industry skills to specific courses
    private static final Map<String, String> COURSE_CATALOG = new HashMap<>();
    static {
        COURSE_CATALOG.put("java", "Udemy: Java Programming Masterclass");
        COURSE_CATALOG.put("spring", "Coursera: Spring Boot Microservices");
        COURSE_CATALOG.put("sql", "Udemy: The Ultimate MySQL Bootcamp");
        COURSE_CATALOG.put("react", "Pluralsight: React Fundamentals");
        COURSE_CATALOG.put("python", "Coursera: Python for Everybody");
        COURSE_CATALOG.put("aws", "AWS Certified Cloud Practitioner");
        COURSE_CATALOG.put("docker", "Udemy: Docker & Kubernetes Bootcamp");
        COURSE_CATALOG.put("agile", "Coursera: Agile with Atlassian Jira");
        COURSE_CATALOG.put("git", "Codecademy: Learn Git & GitHub");
    }

    public AnalysisResult analyze(MultipartFile file, String jobDescription) throws IOException {
        String resumeText = extractText(file).toLowerCase().replaceAll("[^a-z0-9 ]", " ");
        String jdText = jobDescription.toLowerCase().replaceAll("[^a-z0-9 ]", " ");

        // 1. Calculate ATS Score using Cosine Similarity
        double cosineSimilarity = calculateCosineSimilarity(resumeText, jdText);
        int finalAtsScore = (int) Math.round(cosineSimilarity * 100);

        List<String> foundSkills = new ArrayList<>();
        List<String> suggestions = new ArrayList<>();
        List<String> courses = new ArrayList<>();

        // 2. Dynamic Skills Gap Analysis
        Set<String> resumeWords = new HashSet<>(Arrays.asList(resumeText.split("\\s+")));
        Set<String> jdWords = new HashSet<>(Arrays.asList(jdText.split("\\s+")));

        // Iterate through our catalog to see what the JD asks for, but the Resume lacks
        for (String skill : COURSE_CATALOG.keySet()) {
            if (jdWords.contains(skill)) { // If the job requires this skill
                if (resumeWords.contains(skill)) {
                    foundSkills.add(skill.toUpperCase()); // Candidate has it
                } else {
                    // Candidate is missing it! Add dynamic suggestions and courses
                    suggestions.add("⚠️ Missing Requirement: The Job Description explicitly mentions '" + skill.toUpperCase() + "', but it is missing from your resume.");
                    courses.add(COURSE_CATALOG.get(skill));
                }
            }
        }

        // 3. Ensure we give plenty of feedback for a 4th Year Project standard
        if (suggestions.isEmpty() && finalAtsScore < 80) {
            suggestions.add("💡 Improve Keyword Density: Try using the exact phrasing from the Job Description.");
            suggestions.add("💡 Action Verbs: Ensure your experience bullet points start with strong action verbs (e.g., Developed, Engineered).");
            suggestions.add("💡 Quantify Impact: Add numbers and metrics to your achievements.");
        }
        
        // General formatting checks
        if (!resumeText.contains("com") && !resumeText.contains("edu")) {
            suggestions.add("📧 Critical: We could not detect a valid email address domain.");
        }

        // 4. Save to Database
        CandidateRecord record = new CandidateRecord(file.getOriginalFilename(), finalAtsScore,jobDescription);
        candidateRepository.save(record);

        return new AnalysisResult(finalAtsScore, foundSkills, suggestions, courses);
    }

    // --- MATHEMATICAL ALGORITHM: COSINE SIMILARITY ---
    private double calculateCosineSimilarity(String text1, String text2) {
        Map<String, Integer> wordFreq1 = getWordFrequency(text1);
        Map<String, Integer> wordFreq2 = getWordFrequency(text2);

        Set<String> uniqueWords = new HashSet<>();
        uniqueWords.addAll(wordFreq1.keySet());
        uniqueWords.addAll(wordFreq2.keySet());

        double dotProduct = 0.0;
        double magnitude1 = 0.0;
        double magnitude2 = 0.0;

        for (String word : uniqueWords) {
            int val1 = wordFreq1.getOrDefault(word, 0);
            int val2 = wordFreq2.getOrDefault(word, 0);

            dotProduct += val1 * val2;
            magnitude1 += val1 * val1;
            magnitude2 += val2 * val2;
        }

        magnitude1 = Math.sqrt(magnitude1);
        magnitude2 = Math.sqrt(magnitude2);

        if (magnitude1 == 0.0 || magnitude2 == 0.0) return 0.0;
        return dotProduct / (magnitude1 * magnitude2);
    }

    private Map<String, Integer> getWordFrequency(String text) {
        Map<String, Integer> map = new HashMap<>();
        String[] words = text.split("\\s+");
        for (String word : words) {
            if (word.length() > 2) { // Ignore tiny words like "a", "an", "is"
                map.put(word, map.getOrDefault(word, 0) + 1);
            }
        }
        return map;
    }

    private String extractText(MultipartFile file) throws IOException {
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }
}