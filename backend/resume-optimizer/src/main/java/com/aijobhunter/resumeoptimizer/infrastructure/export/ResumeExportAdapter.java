package com.aijobhunter.resumeoptimizer.infrastructure.export;

import com.aijobhunter.resumeoptimizer.application.port.ResumeExportPort;
import com.aijobhunter.resumeoptimizer.domain.model.ExportFormat;
import com.aijobhunter.resumeoptimizer.domain.model.OptimizedResume;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class ResumeExportAdapter implements ResumeExportPort {

    private final ObjectMapper objectMapper;

    public ResumeExportAdapter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public String export(OptimizedResume resume, ExportFormat format) {
        if (resume == null) {
            return "";
        }
        ExportFormat f = format == null ? ExportFormat.MARKDOWN : format;
        return switch (f) {
            case JSON -> toJson(resume);
            case TEXT -> toText(resume);
            case MARKDOWN -> toMarkdown(resume);
        };
    }

    private String toJson(OptimizedResume resume) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(resume);
        } catch (Exception e) {
            return "{}";
        }
    }

    private static String toMarkdown(OptimizedResume r) {
        StringBuilder sb = new StringBuilder();
        sb.append("# ").append(nullToEmpty(r.getDisplayName())).append("\n\n");
        if (r.getHeadline() != null) {
            sb.append("**").append(r.getHeadline()).append("**\n\n");
        }
        if (r.getEmail() != null || r.getPhone() != null || r.getLocation() != null) {
            sb.append(nullToEmpty(r.getEmail()))
                    .append(" | ")
                    .append(nullToEmpty(r.getPhone()))
                    .append(" | ")
                    .append(nullToEmpty(r.getLocation()))
                    .append("\n\n");
        }
        if (r.getSummary() != null && !r.getSummary().isBlank()) {
            sb.append("## Summary\n").append(r.getSummary()).append("\n\n");
        }
        if (!r.getSkills().isEmpty()) {
            sb.append("## Skills\n");
            for (String s : r.getSkills()) {
                sb.append("- ").append(s).append('\n');
            }
            sb.append('\n');
        }
        if (!r.getExperiences().isEmpty()) {
            sb.append("## Experience\n");
            for (var e : r.getExperiences()) {
                sb.append("### ")
                        .append(nullToEmpty(e.title()))
                        .append(" — ")
                        .append(nullToEmpty(e.company()))
                        .append('\n');
                sb.append(nullToEmpty(e.enhancedBullets())).append("\n\n");
            }
        }
        if (!r.getAchievements().isEmpty()) {
            sb.append("## Achievements\n");
            for (String a : r.getAchievements()) {
                sb.append("- ").append(a).append('\n');
            }
            sb.append('\n');
        }
        if (!r.getAtsKeywords().isEmpty()) {
            sb.append("## ATS Keywords\n").append(String.join(", ", r.getAtsKeywords())).append('\n');
        }
        return sb.toString();
    }

    private static String toText(OptimizedResume r) {
        return toMarkdown(r).replace("#", "").replace("*", "").replaceAll("\\n{3,}", "\n\n");
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
