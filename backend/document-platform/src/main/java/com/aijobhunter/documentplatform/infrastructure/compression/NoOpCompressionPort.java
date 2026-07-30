package com.aijobhunter.documentplatform.infrastructure.compression;

import com.aijobhunter.documentplatform.application.port.CompressionPort;
import java.io.InputStream;
import org.springframework.stereotype.Component;

@Component
public class NoOpCompressionPort implements CompressionPort {

    @Override
    public boolean enabled() {
        return false;
    }

    @Override
    public TransformResult compress(InputStream input) {
        return new TransformResult(input, false);
    }

    @Override
    public TransformResult decompress(InputStream input) {
        return new TransformResult(input, false);
    }
}
