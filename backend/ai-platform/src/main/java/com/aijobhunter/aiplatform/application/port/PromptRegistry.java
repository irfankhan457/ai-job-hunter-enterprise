package com.aijobhunter.aiplatform.application.port;

import com.aijobhunter.aiplatform.domain.PromptTemplate;
import com.aijobhunter.aiplatform.domain.PromptVersion;
import java.util.Collection;
import java.util.Optional;

public interface PromptRegistry {

    void register(PromptTemplate template);

    Optional<PromptTemplate> find(String name, PromptVersion version);

    Optional<PromptTemplate> findLatest(String name);

    Collection<PromptTemplate> list(String name);
}
