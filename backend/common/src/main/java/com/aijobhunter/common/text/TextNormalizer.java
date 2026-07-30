package com.aijobhunter.common.text;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public final class TextNormalizer {

    private TextNormalizer() {
    }

    public static String normalize(String input) {
        if (input == null) {
            return "";
        }
        String nfkc = Normalizer.normalize(input.trim(), Normalizer.Form.NFKC);
        return nfkc.replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    public static Set<String> tokenize(String input) {
        String normalized = normalize(input);
        if (normalized.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(normalized.split("[^a-z0-9+#.]"))
                .filter(token -> token.length() > 1)
                .collect(Collectors.toUnmodifiableSet());
    }

    public static double jaccard(Set<String> a, Set<String> b) {
        if (a.isEmpty() && b.isEmpty()) {
            return 0.0;
        }
        if (a.isEmpty() || b.isEmpty()) {
            return 0.0;
        }
        long intersection = a.stream().filter(b::contains).count();
        long union = a.size() + b.size() - intersection;
        if (union == 0) {
            return 0.0;
        }
        return (double) intersection / (double) union;
    }
}
