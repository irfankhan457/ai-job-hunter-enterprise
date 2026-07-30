package com.aijobhunter.jobs.ingestion;

import com.aijobhunter.common.text.TextNormalizer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public final class JobContentHasher {

    private JobContentHasher() {
    }

    public static String hash(NormalizedJob job) {
        String material = String.join(
                "|",
                TextNormalizer.normalize(job.title()),
                TextNormalizer.normalize(job.company()),
                TextNormalizer.normalize(job.location()),
                TextNormalizer.normalize(job.description()),
                job.externalId() == null ? "" : job.externalId().trim());
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(material.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
