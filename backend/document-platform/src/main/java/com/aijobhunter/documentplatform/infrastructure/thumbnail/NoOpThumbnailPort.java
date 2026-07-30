package com.aijobhunter.documentplatform.infrastructure.thumbnail;

import com.aijobhunter.documentplatform.application.port.ThumbnailPort;
import java.io.InputStream;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class NoOpThumbnailPort implements ThumbnailPort {

    @Override
    public Optional<byte[]> generateThumbnail(InputStream content, String contentType) {
        return Optional.empty();
    }
}
