package com.aijobhunter.resumeparser.application.pipeline;

import com.aijobhunter.resumeparser.application.port.TextExtractionPort;
import com.aijobhunter.resumeparser.domain.model.CandidateResumeModel;
import com.aijobhunter.resumeparser.domain.model.ParseStatus;
import com.aijobhunter.resumeparser.domain.model.ResumeParseResult;
import com.aijobhunter.resumeparser.domain.model.ResumeSection;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class ResumeParsingPipeline {

    private final List<TextExtractionPort> extractors;
    private final TextNormalizer normalizer;
    private final SectionDetector sectionDetector;
    private final EntityExtractor entityExtractor;
    private final ConfidenceScorer confidenceScorer;

    public ResumeParsingPipeline(
            List<TextExtractionPort> extractors,
            TextNormalizer normalizer,
            SectionDetector sectionDetector,
            EntityExtractor entityExtractor,
            ConfidenceScorer confidenceScorer) {
        this.extractors = extractors;
        this.normalizer = normalizer;
        this.sectionDetector = sectionDetector;
        this.entityExtractor = entityExtractor;
        this.confidenceScorer = confidenceScorer;
    }

    public ResumeParseResult parse(
            UUID documentId, String contentType, String extension, byte[] bytes) {
        long start = System.nanoTime();
        TextExtractionPort extractor = extractors.stream()
                .filter(e -> e.supports(contentType, extension))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No text extractor for contentType=" + contentType + " extension=" + extension));

        try {
            String raw = extractor.extract(new ByteArrayInputStream(bytes), contentType);
            String normalized = normalizer.normalize(raw);
            List<ResumeSection> sections = sectionDetector.detect(normalized);
            CandidateResumeModel model = entityExtractor.extract(normalized, sections);
            var score = confidenceScorer.score(model, normalized.length());

            ParseStatus status = score.value() >= 0.45
                    ? ParseStatus.SUCCEEDED
                    : (normalized.length() > 50 ? ParseStatus.PARTIAL : ParseStatus.FAILED);

            long durationMs = (System.nanoTime() - start) / 1_000_000L;
            return ResumeParseResult.builder(documentId)
                    .status(status)
                    .resume(model)
                    .confidenceScore(score.value())
                    .warnings(score.warnings())
                    .meta("parserAdapter", extractor.adapterName())
                    .meta("contentType", contentType)
                    .meta("extension", extension)
                    .meta("rawTextLength", normalized.length())
                    .meta("sectionCount", sections.size())
                    .meta("durationMs", durationMs)
                    .meta("byteLength", bytes.length)
                    .completedAt(Instant.now())
                    .build();
        } catch (Exception ex) {
            long durationMs = (System.nanoTime() - start) / 1_000_000L;
            return ResumeParseResult.builder(documentId)
                    .status(ParseStatus.FAILED)
                    .resume(new CandidateResumeModel())
                    .confidenceScore(0.0)
                    .warning("Extraction failed: " + ex.getMessage())
                    .meta("parserAdapter", extractor.adapterName())
                    .meta("durationMs", durationMs)
                    .meta("error", ex.getClass().getSimpleName())
                    .completedAt(Instant.now())
                    .build();
        }
    }

    public ResumeParseResult parseStream(
            UUID documentId, String contentType, String extension, InputStream stream) throws Exception {
        return parse(documentId, contentType, extension, stream.readAllBytes());
    }
}
