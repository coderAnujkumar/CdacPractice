package com.resumeai.resume_shortlisting.service;

import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class ScoringService {

    // Clean text
    public String cleanText(String text) {
        return text.toLowerCase()
                .replaceAll("[^a-z0-9 ]", " ") // remove special chars
                .replaceAll("\\s+", " ")      // multiple spaces → single
                .trim();
    }

    // Convert "java, spring, sql" → ["java", "spring", "sql"]
    public List<String> extractKeywords(String keywordString) {
        return Arrays.stream(keywordString.toLowerCase().split(","))
                .map(String::trim)
                .filter(k -> !k.isEmpty())
                .toList();
    }

    // Score calculation
    public int calculateScore(String resumeText, List<String> keywords) {

        int score = 0;

        for (String keyword : keywords) {
            if (resumeText.contains(keyword)) {
                score += 10; // each keyword = 10 points
            }
        }

        return score;
    }
}
