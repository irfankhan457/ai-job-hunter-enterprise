package com.aijobhunter.jobs.ingestion;

import com.aijobhunter.common.error.ApiException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class JsonJobParser {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private JsonJobParser() {
    }

    public static List<NormalizedJob> parse(String json) {
        try {
            JsonNode root = MAPPER.readTree(json);
            JsonNode array = root;
            if (root.isObject()) {
                if (root.has("jobs") && root.get("jobs").isArray()) {
                    array = root.get("jobs");
                } else if (root.has("items") && root.get("items").isArray()) {
                    array = root.get("items");
                } else if (root.has("results") && root.get("results").isArray()) {
                    array = root.get("results");
                } else {
                    return List.of(toJob(root));
                }
            }
            if (!array.isArray()) {
                throw ApiException.badRequest("JSON must be an array of jobs or an object with jobs/items/results");
            }
            List<NormalizedJob> jobs = new ArrayList<>();
            Iterator<JsonNode> elements = array.elements();
            while (elements.hasNext()) {
                jobs.add(toJob(elements.next()));
            }
            if (jobs.isEmpty()) {
                throw ApiException.badRequest("No jobs found in JSON payload");
            }
            return jobs;
        } catch (ApiException ex) {
            throw ex;
        } catch (Exception ex) {
            throw ApiException.badRequest("Failed to parse JSON jobs: " + ex.getMessage());
        }
    }

    private static NormalizedJob toJob(JsonNode node) {
        String title = text(node, "title", "job_title", "role");
        String company = text(node, "company", "company_name", "organization");
        String description = text(node, "description", "job_description", "content", "summary");
        if (isBlank(title) || isBlank(company) || isBlank(description)) {
            throw ApiException.badRequest("Each job requires title, company, and description");
        }
        return new NormalizedJob(
                text(node, "external_id", "id", "job_id", "guid"),
                title.trim(),
                company.trim(),
                text(node, "location", "city"),
                bool(node, "remote", "remote_allowed", "is_remote"),
                text(node, "seniority", "level", "experience_level"),
                text(node, "employment_type", "type"),
                integer(node, "salary_min", "min_salary"),
                integer(node, "salary_max", "max_salary"),
                text(node, "salary_currency", "currency"),
                description.trim(),
                text(node, "apply_url", "url", "link", "application_url"),
                text(node, "skills", "skills_text", "required_skills"),
                Instant.now(),
                node.toString());
    }

    private static String text(JsonNode node, String... fields) {
        for (String field : fields) {
            if (node.hasNonNull(field) && !node.get(field).asText().isBlank()) {
                return node.get(field).asText();
            }
        }
        return null;
    }

    private static boolean bool(JsonNode node, String... fields) {
        for (String field : fields) {
            if (node.has(field)) {
                JsonNode value = node.get(field);
                if (value.isBoolean()) {
                    return value.asBoolean();
                }
                String text = value.asText("");
                if (text.equalsIgnoreCase("true") || text.equalsIgnoreCase("yes") || text.equalsIgnoreCase("remote")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static Integer integer(JsonNode node, String... fields) {
        for (String field : fields) {
            if (node.has(field) && !node.get(field).isNull()) {
                if (node.get(field).isNumber()) {
                    return node.get(field).asInt();
                }
                try {
                    return Integer.parseInt(node.get(field).asText().replaceAll("[^0-9]", ""));
                } catch (NumberFormatException ignored) {
                    return null;
                }
            }
        }
        return null;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
