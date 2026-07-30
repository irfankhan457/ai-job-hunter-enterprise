package com.aijobhunter.jobs.ingestion;

import com.aijobhunter.common.error.ApiException;
import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public final class RssFeedFetcher {

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private RssFeedFetcher() {
    }

    public static List<NormalizedJob> fetch(String feedUrl) {
        if (feedUrl == null || feedUrl.isBlank()) {
            throw ApiException.badRequest("RSS feed URL is required");
        }
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(feedUrl.trim()))
                    .timeout(Duration.ofSeconds(30))
                    .header("User-Agent", "AI-Job-Hunter-Enterprise/1.0")
                    .GET()
                    .build();
            HttpResponse<InputStream> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofInputStream());
            if (response.statusCode() >= 400) {
                throw ApiException.badRequest("RSS feed returned HTTP " + response.statusCode());
            }
            SyndFeed feed = new SyndFeedInput().build(new XmlReader(response.body()));
            List<NormalizedJob> jobs = new ArrayList<>();
            for (SyndEntry entry : feed.getEntries()) {
                String title = entry.getTitle();
                String description = entry.getDescription() != null ? entry.getDescription().getValue() : "";
                if (title == null || title.isBlank() || description == null || description.isBlank()) {
                    continue;
                }
                String company = feed.getTitle() != null ? feed.getTitle() : "Unknown";
                String link = entry.getLink();
                Instant posted = toInstant(entry.getPublishedDate());
                jobs.add(new NormalizedJob(
                        entry.getUri() != null ? entry.getUri() : link,
                        title.trim(),
                        company,
                        null,
                        title.toLowerCase().contains("remote") || description.toLowerCase().contains("remote"),
                        null,
                        null,
                        null,
                        null,
                        null,
                        description.trim(),
                        link,
                        null,
                        posted,
                        null));
            }
            if (jobs.isEmpty()) {
                throw ApiException.badRequest("RSS feed contained no usable job entries");
            }
            return jobs;
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw ApiException.badRequest("Failed to fetch/parse RSS feed: " + ex.getMessage());
        }
    }

    private static Instant toInstant(Date date) {
        return date == null ? Instant.now() : date.toInstant();
    }
}
