package com.aijobhunter.resumeparser.infrastructure.extract;

import com.aijobhunter.resumeparser.application.port.TextExtractionPort;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Component;

@Component
public class PlainTextExtractor implements TextExtractionPort {

    @Override
    public boolean supports(String contentType, String extension) {
        return "text/plain".equalsIgnoreCase(contentType) || "txt".equalsIgnoreCase(extension);
    }

    @Override
    public String extract(InputStream content, String contentType) throws Exception {
        return new String(content.readAllBytes(), StandardCharsets.UTF_8);
    }

    @Override
    public String adapterName() {
        return "utf8-txt";
    }
}
