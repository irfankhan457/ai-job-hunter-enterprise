package com.aijobhunter.billing.application;

import com.aijobhunter.common.error.ApiException;
import com.aijobhunter.common.error.ErrorCode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/**
 * Full Stripe-compatible webhook signature verification (HMAC SHA-256).
 * Spec: https://docs.stripe.com/webhooks/signatures
 */
@Component
public class StripeWebhookVerifier {

    private static final long DEFAULT_TOLERANCE_SECONDS = 300;

    public void verify(String payload, String signatureHeader, String webhookSecret, long nowEpochSeconds) {
        if (webhookSecret == null || webhookSecret.isBlank()) {
            throw new ApiException(
                    ErrorCode.BAD_REQUEST,
                    HttpStatus.BAD_REQUEST,
                    "Stripe webhook secret is not configured");
        }
        if (signatureHeader == null || signatureHeader.isBlank()) {
            throw ApiException.unauthorized("Missing Stripe-Signature header");
        }

        Map<String, String> parts = parseHeader(signatureHeader);
        String timestamp = parts.get("t");
        String signature = parts.get("v1");
        if (timestamp == null || signature == null) {
            throw ApiException.unauthorized("Invalid Stripe-Signature header format");
        }

        long eventTime;
        try {
            eventTime = Long.parseLong(timestamp);
        } catch (NumberFormatException ex) {
            throw ApiException.unauthorized("Invalid Stripe signature timestamp");
        }

        if (Math.abs(nowEpochSeconds - eventTime) > DEFAULT_TOLERANCE_SECONDS) {
            throw ApiException.unauthorized("Stripe webhook timestamp outside tolerance window");
        }

        String signedPayload = timestamp + "." + payload;
        String expected = hmacSha256Hex(webhookSecret, signedPayload);
        if (!MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                signature.getBytes(StandardCharsets.UTF_8))) {
            throw ApiException.unauthorized("Stripe webhook signature mismatch");
        }
    }

    public void verify(String payload, String signatureHeader, String webhookSecret) {
        verify(payload, signatureHeader, webhookSecret, Instant.now().getEpochSecond());
    }

    private static Map<String, String> parseHeader(String header) {
        java.util.HashMap<String, String> map = new java.util.HashMap<>();
        for (String item : header.split(",")) {
            String[] kv = item.trim().split("=", 2);
            if (kv.length == 2) {
                // keep first v1 if multiple
                map.putIfAbsent(kv[0], kv[1]);
            }
        }
        return map;
    }

    static String hmacSha256Hex(String secret, String payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] raw = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(raw);
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to compute HMAC-SHA256", ex);
        }
    }
}
