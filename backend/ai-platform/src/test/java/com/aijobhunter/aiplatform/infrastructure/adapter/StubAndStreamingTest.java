package com.aijobhunter.aiplatform.infrastructure.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.aiplatform.domain.AIRequest;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class StubAndStreamingTest {

    @Test
    void stubStreamsContent() {
        StubChatAdapter stub = new StubChatAdapter("echo:");
        AtomicReference<String> chunk = new AtomicReference<>();
        var response = stub.stream(AIRequest.builder().userPrompt("ping").build(), chunk::set);
        assertEquals("echo:ping", response.content());
        assertEquals("echo:ping", chunk.get());
        assertTrue(stub.capabilities().streaming());
    }
}
