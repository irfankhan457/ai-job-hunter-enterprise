package com.aijobhunter.aiplatform.infrastructure.prompt;

/**
 * Softens prompt-injection risk for untrusted template variables (resume text, job
 * descriptions, user instructions). Does not claim perfect isolation from LLM jailbreaks;
 * complements fixed system prompts and max-token limits.
 */
public final class PromptSafety {

    /** Default max characters per substituted variable. */
    public static final int DEFAULT_MAX_CHARS = 12_000;

    private PromptSafety() {
    }

    /**
     * Strip dangerous control characters, neutralize nested placeholder markers, and truncate.
     */
    public static String sanitizeUntrusted(String input) {
        return sanitizeUntrusted(input, DEFAULT_MAX_CHARS);
    }

    public static String sanitizeUntrusted(String input, int maxChars) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        int limit = Math.max(64, maxChars);
        StringBuilder sb = new StringBuilder(Math.min(input.length(), limit));
        for (int i = 0; i < input.length() && sb.length() < limit; i++) {
            char c = input.charAt(i);
            if (c == '\n' || c == '\r' || c == '\t') {
                sb.append(c == '\r' ? '\n' : c);
                continue;
            }
            // Drop other ISO control / null bytes
            if (Character.isISOControl(c)) {
                continue;
            }
            sb.append(c);
        }
        // Prevent accidental extra {{placeholders}} from user content during rendering
        String cleaned = sb.toString().replace("{{", "{ {").replace("}}", "} }");
        if (cleaned.length() > limit) {
            return cleaned.substring(0, limit);
        }
        return cleaned;
    }
}
