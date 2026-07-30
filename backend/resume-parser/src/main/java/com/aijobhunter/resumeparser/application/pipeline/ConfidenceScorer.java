package com.aijobhunter.resumeparser.application.pipeline;

import com.aijobhunter.resumeparser.domain.model.CandidateResumeModel;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ConfidenceScorer {

    public record Score(double value, List<String> warnings) {
    }

    public Score score(CandidateResumeModel m, int rawTextLength) {
        List<String> warnings = new ArrayList<>();
        double score = 0.15;
        if (rawTextLength < 50) {
            warnings.add("Extracted text is very short");
            return new Score(0.1, warnings);
        }
        if (m.getFullName() != null) {
            score += 0.12;
        } else {
            warnings.add("Full name not detected");
        }
        if (m.getEmail() != null) {
            score += 0.15;
        } else {
            warnings.add("Email not detected");
        }
        if (m.getPhone() != null) {
            score += 0.08;
        }
        if (m.getSummary() != null && !m.getSummary().isBlank()) {
            score += 0.08;
        }
        if (!m.getSkills().isEmpty() || !m.getTechnicalSkills().isEmpty()) {
            score += 0.12;
        } else {
            warnings.add("Skills section empty");
        }
        if (!m.getExperience().isEmpty()) {
            score += 0.15;
        } else {
            warnings.add("No experience entries detected");
        }
        if (!m.getEducation().isEmpty()) {
            score += 0.10;
        }
        if (m.getLinkedIn() != null || m.getGithub() != null || m.getPortfolio() != null) {
            score += 0.05;
        }
        return new Score(Math.min(0.99, score), warnings);
    }
}
