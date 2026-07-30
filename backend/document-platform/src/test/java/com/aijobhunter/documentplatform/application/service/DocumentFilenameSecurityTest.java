package com.aijobhunter.documentplatform.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DocumentFilenameSecurityTest {

    @Test
    void stripsPathAndQuotesFromDisplayName() {
        assertEquals("resume.pdf", DocumentApplicationService.sanitizeDisplayName("../../evil/resume.pdf"));
        assertEquals("resume.pdf", DocumentApplicationService.sanitizeDisplayName("re\"sume.pdf"));
        assertFalse(DocumentApplicationService.sanitizeDisplayName("a\r\nSet-Cookie: x").contains("\r"));
        assertFalse(DocumentApplicationService.sanitizeDisplayName("a\r\nSet-Cookie: x").contains("\n"));
    }

    @Test
    void contentDispositionIsQuotedSafe() {
        String header = DocumentApplicationService.contentDispositionAttachment("re\"sume\r\n.pdf");
        assertTrue(header.startsWith("attachment; filename=\""));
        assertTrue(header.endsWith("\""));
        assertFalse(header.contains("\r"));
        assertFalse(header.contains("\n"));
        assertFalse(header.contains("Set-Cookie"));
        // Only the surrounding quotes — no injected quote from the filename
        assertEquals(2, header.chars().filter(c -> c == '"').count());
    }
}
