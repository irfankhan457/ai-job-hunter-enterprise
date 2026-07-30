package com.aijobhunter.aiplatform.domain.provider;

import com.aijobhunter.aiplatform.domain.AIRequest;
import com.aijobhunter.aiplatform.domain.AIResponse;
import java.util.function.Consumer;
import java.util.stream.Stream;

public interface StreamingProvider extends AIProvider {

    /**
     * Streams partial content chunks; returns the final aggregated response.
     */
    AIResponse stream(AIRequest request, Consumer<String> onChunk);

    /**
     * Alternative stream of text deltas.
     */
    default Stream<String> streamChunks(AIRequest request) {
        throw new UnsupportedOperationException("streamChunks not implemented for " + id());
    }
}
