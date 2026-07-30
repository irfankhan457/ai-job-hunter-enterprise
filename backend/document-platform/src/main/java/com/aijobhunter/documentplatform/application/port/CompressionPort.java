package com.aijobhunter.documentplatform.application.port;

import java.io.InputStream;

public interface CompressionPort {

    boolean enabled();

    TransformResult compress(InputStream input);

    TransformResult decompress(InputStream input);

    record TransformResult(InputStream stream, boolean transformed) {
    }
}
