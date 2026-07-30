package com.aijobhunter.resumeparser.application.pipeline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

class TextNormalizerTest {

    @Test
    void collapsesWhitespace() {
        String out = new TextNormalizer().normalize("A\r\n\r\n\r\nB\t\tC\u00A0D");
        assertEquals("A\n\nB C D", out);
        assertFalse(out.contains("\r"));
    }
}
