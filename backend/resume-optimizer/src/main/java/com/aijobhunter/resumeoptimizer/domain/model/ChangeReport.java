package com.aijobhunter.resumeoptimizer.domain.model;

import java.util.ArrayList;
import java.util.List;

public final class ChangeReport {

    private final List<ChangeItem> changes = new ArrayList<>();

    public record ChangeItem(String section, String changeType, String before, String after, String rationale) {
    }

    public List<ChangeItem> getChanges() {
        return changes;
    }

    public void add(String section, String changeType, String before, String after, String rationale) {
        changes.add(new ChangeItem(section, changeType, before, after, rationale));
    }

    public int size() {
        return changes.size();
    }
}
