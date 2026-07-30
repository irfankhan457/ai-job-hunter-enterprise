package com.aijobhunter.documentplatform.infrastructure.mime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MagicBytesMimeDetectorTest {

    private final MagicBytesMimeDetector detector = new MagicBytesMimeDetector();

    @Test
    void detectsPdf() {
        byte[] header = "%PDF-1.7".getBytes();
        var r = detector.detect("resume.pdf", header, "application/pdf");
        assertTrue(r.supported());
        assertEquals("application/pdf", r.contentType());
        assertEquals("pdf", r.extension());
    }

    @Test
    void detectsDocxZipMagic() {
        byte[] header = new byte[] {'P', 'K', 0x03, 0x04};
        var r = detector.detect("cv.docx", header, null);
        assertTrue(r.supported());
        assertEquals("docx", r.extension());
    }

    @Test
    void detectsTxt() {
        var r = detector.detect("notes.txt", "hello world".getBytes(), "text/plain");
        assertTrue(r.supported());
        assertEquals("text/plain", r.contentType());
    }

    @Test
    void rejectsUnsupportedExtension() {
        var r = detector.detect("image.png", new byte[] {(byte) 0x89, 'P', 'N', 'G'}, "image/png");
        assertFalse(r.supported());
    }

    @Test
    void rejectsExeEvenIfNamedTxtWhenMzMagic() {
        var r = detector.detect("notes.txt", new byte[] {'M', 'Z'}, "text/plain");
        assertFalse(r.supported());
    }

    @Test
    void rejectsPdfExtensionWithoutPdfMagic() {
        var r = detector.detect("file.pdf", new byte[] {'M', 'Z'}, "application/pdf");
        assertFalse(r.supported());
    }
}
