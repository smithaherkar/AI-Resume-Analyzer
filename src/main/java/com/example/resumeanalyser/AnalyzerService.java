package com.example.resumeanalyser;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.text.TextPosition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
public class AnalyzerService {

    @Autowired
    private CandidateRepository candidateRepository;

    private static final Map<String, String> COURSE_CATALOG = new HashMap<>();
    static {
        COURSE_CATALOG.put("java", "Udemy: Java Masterclass");
        COURSE_CATALOG.put("spring", "Coursera: Spring Boot");
        COURSE_CATALOG.put("sql", "Udemy: MySQL Bootcamp");
        COURSE_CATALOG.put("python", "Coursera: Python for Everybody");
    }

   // --- 1. SINGLE FILE PROCESSING ---
    public AnalysisResult analyzeSingle(MultipartFile file, String jobDescription, String candidateName, String candidateEmail) throws IOException {
        return processPdfData(file.getInputStream(), file.getOriginalFilename(), jobDescription, "SINGLE", candidateName, candidateEmail);
    }

// --- 2. BULK ZIP PROCESSING (Upgraded with Smart Name Extraction) ---
    public List<AnalysisResult> analyzeBulkZip(MultipartFile zipFile, String jobDescription, String uploaderName, String uploaderEmail) throws IOException {
        List<AnalysisResult> results = new ArrayList<>();
        
        try (ZipInputStream zis = new ZipInputStream(zipFile.getInputStream())) {
            ZipEntry zipEntry = zis.getNextEntry();
            
            while (zipEntry != null) {
                if (zipEntry.getName().toLowerCase().endsWith(".pdf")) {
                    
                    String rawFileName = zipEntry.getName();
                    
                    // SMART EXTRACTION: Turn "John_Doe_Resume.pdf" into "John Doe Resume"
                    String extractedName = rawFileName.replaceAll("(?i)\\.pdf$", "") // Remove .pdf
                                                      .replaceAll("[_-]", " ");      // Replace _ and - with spaces
                    
                    // Extract PDF from ZIP into memory
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    zis.transferTo(baos);
                    InputStream pdfStream = new ByteArrayInputStream(baos.toByteArray());
                    
                    // Process this specific PDF using the EXTRACTED name, not the HR's name!
                    AnalysisResult result = processPdfData(pdfStream, rawFileName, jobDescription, "ZIP_BULK", extractedName, "Bulk Upload");
                    results.add(result);
                }
                zipEntry = zis.getNextEntry();
            }
            zis.closeEntry();
        }
        return results;
    }

// --- THE CORE LOGIC ENGINE ---
    private AnalysisResult processPdfData(InputStream pdfStream, String fileName, String jdText, String type, String candidateName, String candidateEmail) throws IOException {
        boolean[] fraudFlag = {false}; 
        String resumeText = extractTextAndDetectFraud(pdfStream, fraudFlag).toLowerCase().replaceAll("[^a-z0-9 ]", " ");
        String cleanJd = jdText.toLowerCase().replaceAll("[^a-z0-9 ]", " ");

        double cosineSimilarity = calculateCosineSimilarity(resumeText, cleanJd);
        int finalScore = (int) Math.round(cosineSimilarity * 100);

        List<String> suggestions = new ArrayList<>();
        List<String> recommendedCourses = new ArrayList<>();
        
        if (fraudFlag[0]) {
            finalScore = 0;
            suggestions.add("🚨 FRAUD ALERT: Invisible or microscopic text detected. Score reduced to 0.");
        } else {
            // --- AI SKILLS GAP ANALYSIS ---
            Set<String> jdWords = getWordFrequency(cleanJd).keySet();
            Set<String> resumeWords = getWordFrequency(resumeText).keySet();

            int missingCount = 0;
            for (String jdWord : jdWords) {
                // If the JD has a word that the resume is missing...
                if (!resumeWords.contains(jdWord) && jdWord.length() > 3) {
                    if (missingCount < 5) { // Only show the top 5 missing keywords so we don't overwhelm them
                        suggestions.add("Missing Keyword: Consider adding '" + jdWord + "' to your resume.");
                    }
                    missingCount++;

                    // Check if we have a course for this missing skill!
                    for (Map.Entry<String, String> course : COURSE_CATALOG.entrySet()) {
                        if (jdWord.contains(course.getKey()) && !recommendedCourses.contains(course.getValue())) {
                            recommendedCourses.add(course.getValue());
                        }
                    }
                }
            }

            if (suggestions.isEmpty()) suggestions.add("✅ Excellent keyword match! No major gaps detected.");
            if (recommendedCourses.isEmpty()) recommendedCourses.add("LinkedIn Learning: Advanced Interview Preparation");
        }

        // Save to Database
        CandidateRecord record = new CandidateRecord(fileName, finalScore, jdText, type, fraudFlag[0], candidateName, candidateEmail);
        candidateRepository.save(record);

        // Send the ACTUAL data back to the frontend!
        return new AnalysisResult(finalScore, new ArrayList<>(), suggestions, recommendedCourses);
    }

    // --- 3. FRAUD DETECTION EXTRACTOR ---
    private String extractTextAndDetectFraud(InputStream stream, boolean[] fraudFlag) throws IOException {
        try (PDDocument document = PDDocument.load(stream)) {
            PDFTextStripper stripper = new PDFTextStripper() {
                @Override
                protected void processTextPosition(TextPosition text) {
                    // Detect tiny "invisible" font size hackers use to hide keywords
                    if (text.getFontSizeInPt() > 0 && text.getFontSizeInPt() < 4.0f) {
                        fraudFlag[0] = true;
                    }
                    super.processTextPosition(text);
                }
            };
            return stripper.getText(document);
        }
    }

    // --- MATH ALGORITHM ---
    private double calculateCosineSimilarity(String text1, String text2) {
        Map<String, Integer> wordFreq1 = getWordFrequency(text1);
        Map<String, Integer> wordFreq2 = getWordFrequency(text2);
        Set<String> uniqueWords = new HashSet<>();
        uniqueWords.addAll(wordFreq1.keySet());
        uniqueWords.addAll(wordFreq2.keySet());

        double dotProduct = 0.0, mag1 = 0.0, mag2 = 0.0;
        for (String word : uniqueWords) {
            int val1 = wordFreq1.getOrDefault(word, 0);
            int val2 = wordFreq2.getOrDefault(word, 0);
            dotProduct += val1 * val2;
            mag1 += val1 * val1;
            mag2 += val2 * val2;
        }
        mag1 = Math.sqrt(mag1);
        mag2 = Math.sqrt(mag2);
        return (mag1 == 0.0 || mag2 == 0.0) ? 0.0 : dotProduct / (mag1 * mag2);
    }

    private Map<String, Integer> getWordFrequency(String text) {
        Map<String, Integer> map = new HashMap<>();
        for (String word : text.split("\\s+")) {
            if (word.length() > 2) map.put(word, map.getOrDefault(word, 0) + 1);
        }
        return map;
    }
}