package com.aijobhunter.aiplatform.domain;

import java.util.Objects;

/**
 * Generic versioned prompt template. No business-specific content.
 */
public final class PromptTemplate {

    private final String name;
    private final PromptVersion version;
    private final String template;
    private final String description;

    public PromptTemplate(String name, PromptVersion version, String template, String description) {
        this.name = Objects.requireNonNull(name, "name");
        this.version = Objects.requireNonNull(version, "version");
        this.template = Objects.requireNonNull(template, "template");
        this.description = description == null ? "" : description;
    }

    public String name() {
        return name;
    }

    public PromptVersion version() {
        return version;
    }

    public String template() {
        return template;
    }

    public String description() {
        return description;
    }
}
