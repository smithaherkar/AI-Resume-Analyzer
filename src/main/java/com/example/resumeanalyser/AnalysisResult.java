package com.example.resumeanalyser;

import java.util.List;

public class AnalysisResult {
    private int score;
    private List<String> skills;
    private List<String> suggestions;
    private List<String> courses; // <-- NEW

    public AnalysisResult(int score, List<String> skills, List<String> suggestions, List<String> courses) {
        this.score = score;
        this.skills = skills;
        this.suggestions = suggestions;
        this.courses = courses; // <-- NEW
    }

    public int getScore() { return score; }
    public List<String> getSkills() { return skills; }
    public List<String> getSuggestions() { return suggestions; }
    public List<String> getCourses() { return courses; } // <-- NEW
}