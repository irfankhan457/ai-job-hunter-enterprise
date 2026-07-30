package com.aijobhunter.documentplatform.infrastructure.retention;

import com.aijobhunter.documentplatform.application.port.RetentionPolicyPort;
import com.aijobhunter.documentplatform.domain.model.StoredDocument;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DefaultRetentionPolicy implements RetentionPolicyPort {

    private final Duration retention;

    public DefaultRetentionPolicy(
            @Value("${app.documents.retention.days:365}") long retentionDays) {
        this.retention = Duration.ofDays(Math.max(1, retentionDays));
    }

    @Override
    public Optional<Instant> retainUntil(StoredDocument document) {
        if (document.getCreatedAt() == null) {
            return Optional.of(Instant.now().plus(retention));
        }
        return Optional.of(document.getCreatedAt().plus(retention));
    }

    @Override
    public Duration defaultRetention() {
        return retention;
    }
}
