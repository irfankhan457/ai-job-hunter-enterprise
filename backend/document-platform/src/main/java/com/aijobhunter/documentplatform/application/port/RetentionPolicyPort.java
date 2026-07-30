package com.aijobhunter.documentplatform.application.port;

import com.aijobhunter.documentplatform.domain.model.StoredDocument;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

public interface RetentionPolicyPort {

    /**
     * @return optional purge-after instant for a document; empty means keep indefinitely.
     */
    Optional<Instant> retainUntil(StoredDocument document);

    Duration defaultRetention();
}
