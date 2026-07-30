package com.aijobhunter.resumeparser.config;

import com.aijobhunter.resumeparser.application.mapper.ResumeParseMapper;
import com.aijobhunter.resumeparser.application.pipeline.ConfidenceScorer;
import com.aijobhunter.resumeparser.application.pipeline.EntityExtractor;
import com.aijobhunter.resumeparser.application.pipeline.ResumeParsingPipeline;
import com.aijobhunter.resumeparser.application.pipeline.SectionDetector;
import com.aijobhunter.resumeparser.application.pipeline.TextNormalizer;
import com.aijobhunter.resumeparser.application.service.ResumeParserApplicationService;
import com.aijobhunter.resumeparser.infrastructure.document.DocumentPlatformContentAdapter;
import com.aijobhunter.resumeparser.infrastructure.extract.PdfBoxTextExtractor;
import com.aijobhunter.resumeparser.infrastructure.extract.PlainTextExtractor;
import com.aijobhunter.resumeparser.infrastructure.extract.PoiDocxTextExtractor;
import com.aijobhunter.resumeparser.infrastructure.persistence.ResumeParseRepositoryAdapter;
import com.aijobhunter.resumeparser.infrastructure.profile.ProfileIntelligenceSyncAdapter;
import com.aijobhunter.resumeparser.infrastructure.web.ResumeParserController;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackageClasses = {
        ResumeParserApplicationService.class,
        ResumeParseMapper.class,
        ResumeParsingPipeline.class,
        TextNormalizer.class,
        SectionDetector.class,
        EntityExtractor.class,
        ConfidenceScorer.class,
        DocumentPlatformContentAdapter.class,
        ResumeParseRepositoryAdapter.class,
        ProfileIntelligenceSyncAdapter.class,
        ResumeParserController.class,
        PdfBoxTextExtractor.class,
        PoiDocxTextExtractor.class,
        PlainTextExtractor.class
})
public class ResumeParserConfiguration {
}
