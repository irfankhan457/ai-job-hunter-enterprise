package com.aijobhunter.resumeparser.domain.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class ResumeParseResult {

    private final UUID parseId;
    private final UUID documentId;
    private final ParseStatus status;
    private final CandidateResumeModel resume;
    private final double confidenceScore;
    private final List<String> warnings;
    private final Map<String, Object> parsingMetadata;
    private final Instant completedAt;

    public ResumeParseResult(
            UUID parseId,
            UUID documentId,
            ParseStatus status,
            CandidateResumeModel resume,
            double confidenceScore,
            List<String> warnings,
            Map<String, Object> parsingMetadata,
            Instant completedAt) {
        this.parseId = parseId == null ? UUID.randomUUID() : parseId;
        this.documentId = documentId;
        this.status = status;
        this.resume = resume;
        this.confidenceScore = confidenceScore;
        this.warnings = warnings == null ? List.of() : List.copyOf(warnings);
        this.parsingMetadata =
                parsingMetadata == null ? Map.of() : Map.copyOf(new LinkedHashMap<>(parsingMetadata));
        this.completedAt = completedAt == null ? Instant.now() : completedAt;
    }

    public UUID parseId() {
        return parseId;
    }

    public UUID documentId() {
        return documentId;
    }

    public ParseStatus status() {
        return status;
    }

    public CandidateResumeModel resume() {
        return resume;
    }

    public double confidenceScore() {
        return confidenceScore;
    }

    public List<String> warnings() {
        return warnings;
    }

    public Map<String, Object> parsingMetadata() {
        return parsingMetadata;
    }

    public Instant completedAt() {
        return completedAt;
    }

    public static Builder builder(UUID documentId) {
        return new Builder(documentId);
    }

    public static final class Builder {
        private UUID parseId;
        private final UUID documentId;
        private ParseStatus status = ParseStatus.SUCCEEDED;
        private CandidateResumeModel resume = new CandidateResumeModel();
        private double confidenceScore;
        private final List<String> warnings = new ArrayList<>();
        private final Map<String, Object> metadata = new LinkedHashMap<>();
        private Instant completedAt;

        private Builder(UUID documentId) {
            this.documentId = documentId;
        }

        public Builder parseId(UUID parseId) {
            this.parseId = parseId;
            return this;
        }

        public Builder status(ParseStatus status) {
            this.status = status;
            return this;
        }

        public Builder resume(CandidateResumeModel resume) {
            this.resume = resume;
            return this;
        }

        public Builder confidenceScore(double confidenceScore) {
            this.confidenceScore = confidenceScore;
            return this;
        }

        public Builder warning(String warning) {
            if (warning != null && !warning.isBlank()) {
                warnings.add(warning);
            }
            return this;
        }

        public Builder warnings(List<String> more) {
            if (more != null) {
                warnings.addAll(more);
            }
            return this;
        }

        public Builder meta(String key, Object value) {
            metadata.put(key, value);
            return this;
        }

        public Builder completedAt(Instant completedAt) {
            this.completedAt = completedAt;
            return this;
        }

        public ResumeParseResult build() {
            return new ResumeParseResult(
                    parseId, documentId, status, resume, confidenceScore, warnings, metadata, completedAt);
        }
    }
}
