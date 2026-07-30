package com.aijobhunter.aiplatform.application.port;

import com.aijobhunter.aiplatform.domain.AIProviderId;
import java.util.Map;

public interface AIProviderHealth {

    HealthStatus check(AIProviderId id);

    Map<AIProviderId, HealthStatus> checkAll();

    enum Status {
        UP,
        DOWN,
        DEGRADED,
        UNKNOWN
    }

    record HealthStatus(Status status, String detail) {
        public static HealthStatus up() {
            return new HealthStatus(Status.UP, "ok");
        }

        public static HealthStatus down(String detail) {
            return new HealthStatus(Status.DOWN, detail);
        }

        public static HealthStatus degraded(String detail) {
            return new HealthStatus(Status.DEGRADED, detail);
        }
    }
}
