package com.aijobhunter.documentplatform.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.documentplatform.domain.model.DocumentLifecycleState;
import com.aijobhunter.documentplatform.domain.model.StorageProviderType;
import com.aijobhunter.documentplatform.domain.model.StoredDocument;
import com.aijobhunter.documentplatform.domain.model.VirusScanStatus;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class StoredDocumentTest {

    @Test
    void lifecycleAndVersioning() {
        StoredDocument doc = new StoredDocument(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                "a.pdf",
                "application/pdf",
                "pdf",
                10,
                "abc",
                StorageProviderType.LOCAL,
                "k");
        doc.markStored();
        doc.markScanning();
        doc.markAvailable(VirusScanStatus.SKIPPED);
        assertEquals(DocumentLifecycleState.AVAILABLE, doc.getLifecycleState());

        doc.replaceContent("k2", 20, "def", "application/pdf", UUID.randomUUID());
        assertEquals(2, doc.getVersionNumber());
        assertEquals(1, doc.getVersions().size());

        doc.softDeleteLifecycle();
        assertTrue(doc.isDeleted());
        assertEquals(DocumentLifecycleState.DELETED, doc.getLifecycleState());
    }
}
