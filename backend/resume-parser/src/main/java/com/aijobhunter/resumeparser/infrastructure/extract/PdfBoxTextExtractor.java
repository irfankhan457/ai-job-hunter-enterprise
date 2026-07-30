package com.aijobhunter.resumeparser.infrastructure.extract;

import com.aijobhunter.resumeparser.application.port.TextExtractionPort;
import java.io.InputStream;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

@Component
public class PdfBoxTextExtractor implements TextExtractionPort {

    @Override
    public boolean supports(String contentType, String extension) {
        return "application/pdf".equalsIgnoreCase(contentType)
                || "pdf".equalsIgnoreCase(extension);
    }

    @Override
    public String extract(InputStream content, String contentType) throws Exception {
        try (PDDocument document = Loader.loadPDF(content.readAllBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            return stripper.getText(document);
        }
    }

    @Override
    public String adapterName() {
        return "pdfbox";
    }
}
