package com.aijobhunter.agent.tools.application.port;

import com.aijobhunter.agent.tools.domain.ToolId;
import java.util.Map;

public interface ToolHealthCheck {

    HealthStatus check(ToolId toolId);

    Map<ToolId, HealthStatus> checkAll();

    enum Status {
        UP,
        DOWN,
        UNKNOWN
    }

    record HealthStatus(Status status, String detail) {
        public static HealthStatus up() {
            return new HealthStatus(Status.UP, "ok");
        }

        public static HealthStatus down(String detail) {
            return new HealthStatus(Status.DOWN, detail);
        }

        public static HealthStatus unknown() {
            return new HealthStatus(Status.UNKNOWN, "unknown");
        }
    }
}
