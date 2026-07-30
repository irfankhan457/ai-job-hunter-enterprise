package com.aijobhunter.resumeparser.infrastructure.extract;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class TextExtractorsTest {

    @Test
    void plainTextUtf8() throws Exception {
        String text = new PlainTextExtractor()
                .extract(new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8)), "text/plain");
        assertTrue(text.contains("hello"));
    }

    @Test
    void pdfboxSupportsPdf() {
        assertTrue(new PdfBoxTextExtractor().supports("application/pdf", "pdf"));
    }

    @Test
    void poiSupportsDocx() {
        assertTrue(new PoiDocxTextExtractor().supports(
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "docx"));
    }
}
