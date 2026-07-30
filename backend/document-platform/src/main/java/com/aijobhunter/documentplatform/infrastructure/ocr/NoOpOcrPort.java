package com.aijobhunter.documentplatform.infrastructure.ocr;

import com.aijobhunter.documentplatform.application.port.OcrPort;
import java.io.InputStream;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class NoOpOcrPort implements OcrPort {

    @Override
    public Optional<String> extractText(InputStream content, String contentType) {
        return Optional.empty();
    }
}
