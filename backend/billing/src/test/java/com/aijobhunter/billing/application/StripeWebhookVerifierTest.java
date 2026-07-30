package com.aijobhunter.billing.application;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.aijobhunter.common.error.ApiException;
import org.junit.jupiter.api.Test;

class StripeWebhookVerifierTest {

    private final StripeWebhookVerifier verifier = new StripeWebhookVerifier();

    @Test
    void acceptsValidSignature() {
        String secret = "whsec_test_secret";
        String payload = "{\"type\":\"customer.subscription.updated\"}";
        long timestamp = 1_700_000_000L;
        String signature = StripeWebhookVerifier.hmacSha256Hex(secret, timestamp + "." + payload);
        String header = "t=" + timestamp + ",v1=" + signature;

        assertDoesNotThrow(() -> verifier.verify(payload, header, secret, timestamp));
    }

    @Test
    void rejectsTamperedPayload() {
        String secret = "whsec_test_secret";
        String payload = "{\"type\":\"customer.subscription.updated\"}";
        long timestamp = 1_700_000_000L;
        String signature = StripeWebhookVerifier.hmacSha256Hex(secret, timestamp + "." + payload);
        String header = "t=" + timestamp + ",v1=" + signature;

        assertThrows(
                ApiException.class,
                () -> verifier.verify(payload + "tamper", header, secret, timestamp));
    }

    @Test
    void rejectsExpiredTimestamp() {
        String secret = "whsec_test_secret";
        String payload = "{}";
        long timestamp = 1_000L;
        String signature = StripeWebhookVerifier.hmacSha256Hex(secret, timestamp + "." + payload);
        String header = "t=" + timestamp + ",v1=" + signature;

        assertThrows(ApiException.class, () -> verifier.verify(payload, header, secret, 1_700_000_000L));
    }
}
