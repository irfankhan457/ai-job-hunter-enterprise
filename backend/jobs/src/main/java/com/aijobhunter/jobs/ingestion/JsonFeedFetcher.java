package com.aijobhunter.jobs.ingestion;

import com.aijobhunter.common.error.ApiException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public final class JsonFeedFetcher {

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private JsonFeedFetcher() {
    }

    public static List<NormalizedJob> fetch(String url) {
        if (url == null || url.isBlank()) {
            throw ApiException.badRequest("JSON feed URL is required");
        }
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url.trim()))
                    .timeout(Duration.ofSeconds(30))
                    .header("User-Agent", "AI-Job-Hunter-Enterprise/1.0")
                    .header("Accept", "application/json")
                    .GET()
                    .build();
            HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw ApiException.badRequest("JSON feed returned HTTP " + response.statusCode());
            }
            return JsonJobParser.parse(response.body());
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw ApiException.badRequest("Failed to fetch JSON feed: " + ex.getMessage());
        }
    }
}
