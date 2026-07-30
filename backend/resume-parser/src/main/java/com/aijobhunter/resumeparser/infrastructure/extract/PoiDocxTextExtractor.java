package com.aijobhunter.resumeparser.infrastructure.extract;

import com.aijobhunter.resumeparser.application.port.TextExtractionPort;
import java.io.InputStream;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Component;

@Component
public class PoiDocxTextExtractor implements TextExtractionPort {

    @Override
    public boolean supports(String contentType, String extension) {
        return contentType != null
                        && contentType.contains("wordprocessingml")
                || "docx".equalsIgnoreCase(extension);
    }

    @Override
    public String extract(InputStream content, String contentType) throws Exception {
        try (XWPFDocument doc = new XWPFDocument(content)) {
            StringBuilder sb = new StringBuilder(4096);
            for (XWPFParagraph p : doc.getParagraphs()) {
                String t = p.getText();
                if (t != null && !t.isBlank()) {
                    sb.append(t).append('\n');
                }
            }
            return sb.toString();
        }
    }

    @Override
    public String adapterName() {
        return "poi-docx";
    }
}
