package com.aijobhunter.resumeparser.application.pipeline;

import org.springframework.stereotype.Component;

@Component
public class TextNormalizer {

    public String normalize(String raw) {
        if (raw == null || raw.isBlank()) {
            return "";
        }
        String s = raw.replace("\r\n", "\n").replace('\r', '\n');
        s = s.replace('\u00A0', ' ');
        s = s.replaceAll("[\\t\\x0B\\f]+", " ");
        // collapse 3+ newlines to 2
        s = s.replaceAll("\\n{3,}", "\n\n");
        // trim trailing spaces per line
        StringBuilder out = new StringBuilder(s.length());
        for (String line : s.split("\n", -1)) {
            out.append(line.stripTrailing()).append('\n');
        }
        return out.toString().trim();
    }
}
