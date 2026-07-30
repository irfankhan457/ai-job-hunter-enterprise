package com.aijobhunter.agent.tools.domain;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Descriptive metadata for discovery, versioning, and capability catalogs.
 */
public final class ToolMetadata {

    private final ToolId id;
    private final String name;
    private final String description;
    private final ToolVersion version;
    private final ToolCategory category;
    private final Set<String> capabilities;
    private final ToolPermission permission;
    private final Map<String, Object> configurationSchema;
    private final Map<String, String> tags;

    private ToolMetadata(Builder b) {
        this.id = Objects.requireNonNull(b.id, "id");
        this.name = b.name == null ? b.id.value() : b.name;
        this.description = b.description == null ? "" : b.description;
        this.version = b.version == null ? ToolVersion.of(1, 0, 0) : b.version;
        this.category = b.category == null ? ToolCategory.CUSTOM : b.category;
        this.capabilities =
                b.capabilities == null ? Set.of() : Collections.unmodifiableSet(Set.copyOf(b.capabilities));
        this.permission = b.permission == null ? ToolPermission.open() : b.permission;
        this.configurationSchema =
                b.configurationSchema == null ? Map.of() : Collections.unmodifiableMap(Map.copyOf(b.configurationSchema));
        this.tags = b.tags == null ? Map.of() : Collections.unmodifiableMap(Map.copyOf(b.tags));
    }

    public static Builder builder(ToolId id) {
        return new Builder(id);
    }

    public ToolId id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String description() {
        return description;
    }

    public ToolVersion version() {
        return version;
    }

    public ToolCategory category() {
        return category;
    }

    public Set<String> capabilities() {
        return capabilities;
    }

    public ToolPermission permission() {
        return permission;
    }

    public Map<String, Object> configurationSchema() {
        return configurationSchema;
    }

    public Map<String, String> tags() {
        return tags;
    }

    public static final class Builder {
        private final ToolId id;
        private String name;
        private String description;
        private ToolVersion version;
        private ToolCategory category;
        private Set<String> capabilities;
        private ToolPermission permission;
        private Map<String, Object> configurationSchema;
        private Map<String, String> tags;

        private Builder(ToolId id) {
            this.id = id;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder version(ToolVersion version) {
            this.version = version;
            return this;
        }

        public Builder category(ToolCategory category) {
            this.category = category;
            return this;
        }

        public Builder capabilities(Set<String> capabilities) {
            this.capabilities = capabilities;
            return this;
        }

        public Builder permission(ToolPermission permission) {
            this.permission = permission;
            return this;
        }

        public Builder configurationSchema(Map<String, Object> configurationSchema) {
            this.configurationSchema = configurationSchema;
            return this;
        }

        public Builder tags(Map<String, String> tags) {
            this.tags = tags;
            return this;
        }

        public ToolMetadata build() {
            return new ToolMetadata(this);
        }
    }
}
