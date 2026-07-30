package com.aijobhunter.aiplatform.infrastructure.prompt;

import com.aijobhunter.aiplatform.application.port.PromptRegistry;
import com.aijobhunter.aiplatform.domain.PromptTemplate;
import com.aijobhunter.aiplatform.domain.PromptVersion;
import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class InMemoryPromptRegistry implements PromptRegistry {

    private final ConcurrentHashMap<String, PromptTemplate> store = new ConcurrentHashMap<>();

    @Override
    public void register(PromptTemplate template) {
        store.put(key(template.name(), template.version()), template);
    }

    @Override
    public Optional<PromptTemplate> find(String name, PromptVersion version) {
        return Optional.ofNullable(store.get(key(name, version)));
    }

    @Override
    public Optional<PromptTemplate> findLatest(String name) {
        return store.values().stream()
                .filter(t -> t.name().equals(name))
                .max(Comparator.comparing(PromptTemplate::version));
    }

    @Override
    public Collection<PromptTemplate> list(String name) {
        return store.values().stream().filter(t -> t.name().equals(name)).toList();
    }

    private static String key(String name, PromptVersion version) {
        return name + "@" + version;
    }
}
