package com.aijobhunter.aiplatform.domain;

import java.util.Collections;
import java.util.Set;

public final class AIProviderCapabilities {

    private final boolean chat;
    private final boolean completion;
    private final boolean embedding;
    private final boolean streaming;
    private final Set<String> models;

    public AIProviderCapabilities(
            boolean chat, boolean completion, boolean embedding, boolean streaming, Set<String> models) {
        this.chat = chat;
        this.completion = completion;
        this.embedding = embedding;
        this.streaming = streaming;
        this.models = models == null ? Set.of() : Collections.unmodifiableSet(Set.copyOf(models));
    }

    public static AIProviderCapabilities of(
            boolean chat, boolean completion, boolean embedding, boolean streaming, Set<String> models) {
        return new AIProviderCapabilities(chat, completion, embedding, streaming, models);
    }

    public boolean chat() {
        return chat;
    }

    public boolean completion() {
        return completion;
    }

    public boolean embedding() {
        return embedding;
    }

    public boolean streaming() {
        return streaming;
    }

    public Set<String> models() {
        return models;
    }
}
