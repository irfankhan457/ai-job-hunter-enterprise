package com.aijobhunter.agent.tools.infrastructure.discovery;

import com.aijobhunter.agent.tools.application.port.ToolCapabilityDiscovery;
import com.aijobhunter.agent.tools.application.port.ToolRegistry;
import com.aijobhunter.agent.tools.domain.ToolCategory;
import com.aijobhunter.agent.tools.domain.ToolMetadata;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class DefaultToolCapabilityDiscovery implements ToolCapabilityDiscovery {

    private final ToolRegistry registry;

    public DefaultToolCapabilityDiscovery(ToolRegistry registry) {
        this.registry = Objects.requireNonNull(registry);
    }

    @Override
    public Set<String> allCapabilities() {
        Set<String> caps = new LinkedHashSet<>();
        for (ToolMetadata m : registry.listMetadata()) {
            caps.addAll(m.capabilities());
        }
        return Set.copyOf(caps);
    }

    @Override
    public List<ToolMetadata> findByCapability(String capability) {
        return registry.findByCapability(capability).stream().map(t -> t.metadata()).toList();
    }

    @Override
    public List<ToolMetadata> findByCategory(ToolCategory category) {
        return registry.findByCategory(category).stream().map(t -> t.metadata()).toList();
    }

    @Override
    public List<ToolMetadata> catalog() {
        return registry.listMetadata();
    }
}
