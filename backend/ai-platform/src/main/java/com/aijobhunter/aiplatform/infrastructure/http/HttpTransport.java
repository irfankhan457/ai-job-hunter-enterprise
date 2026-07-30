package com.aijobhunter.aiplatform.infrastructure.http;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

/**
 * Thin HTTP client wrapper for provider adapters (injectable for tests).
 */
public interface HttpTransport {

    HttpResult postJson(String url, Map<String, String> headers, String jsonBody, Duration timeout);

    record HttpResult(int status, String body) {
    }

    final class JdkHttpTransport implements HttpTransport {
        private final HttpClient client;

        public JdkHttpTransport() {
            this(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build());
        }

        public JdkHttpTransport(HttpClient client) {
            this.client = client;
        }

        @Override
        public HttpResult postJson(String url, Map<String, String> headers, String jsonBody, Duration timeout) {
            try {
                HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(url))
                        .timeout(timeout == null ? Duration.ofSeconds(30) : timeout)
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(jsonBody == null ? "{}" : jsonBody));
                if (headers != null) {
                    headers.forEach(b::header);
                }
                HttpResponse<String> response = client.send(b.build(), HttpResponse.BodyHandlers.ofString());
                return new HttpResult(response.statusCode(), response.body());
            } catch (IOException e) {
                throw new IllegalStateException("HTTP IO error: " + e.getMessage(), e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("HTTP interrupted", e);
            }
        }
    }
}
