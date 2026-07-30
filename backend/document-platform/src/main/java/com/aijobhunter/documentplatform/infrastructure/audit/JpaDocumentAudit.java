package com.aijobhunter.documentplatform.infrastructure.audit;

import com.aijobhunter.documentplatform.application.port.DocumentAuditPort;
import com.aijobhunter.documentplatform.domain.model.DocumentAuditEntry;
import com.aijobhunter.documentplatform.infrastructure.persistence.SpringDataDocumentAuditRepository;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
public class JpaDocumentAudit implements DocumentAuditPort {

    private static final Logger log = LoggerFactory.getLogger(JpaDocumentAudit.class);

    private final SpringDataDocumentAuditRepository repository;

    public JpaDocumentAudit(SpringDataDocumentAuditRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(UUID documentId, UUID tenantId, UUID actorUserId, String action, String details) {
        repository.save(new DocumentAuditEntry(UUID.randomUUID(), documentId, tenantId, actorUserId, action, details));
        log.info("document-audit documentId={} tenantId={} action={} actor={}", documentId, tenantId, action, actorUserId);
    }
}
