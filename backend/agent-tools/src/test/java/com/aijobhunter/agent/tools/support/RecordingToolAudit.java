package com.aijobhunter.agent.tools.support;

import com.aijobhunter.agent.tools.application.port.ToolAudit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/** Test double that records audit events. */
public final class RecordingToolAudit implements ToolAudit {

    public record Event(String level, String action, String correlationId, Map<String, Object> details, Throwable error) {
    }

    private final List<Event> events = new CopyOnWriteArrayList<>();

    @Override
    public void info(String action, String correlationId, Map<String, Object> details) {
        events.add(new Event("info", action, correlationId, details == null ? Map.of() : Map.copyOf(details), null));
    }

    @Override
    public void error(String action, String correlationId, Map<String, Object> details, Throwable error) {
        events.add(new Event("error", action, correlationId, details == null ? Map.of() : Map.copyOf(details), error));
    }

    public List<Event> events() {
        return Collections.unmodifiableList(new ArrayList<>(events));
    }

    public long count(String action) {
        return events.stream().filter(e -> action.equals(e.action())).count();
    }
}
