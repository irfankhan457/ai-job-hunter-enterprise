package com.aijobhunter.jobs.ingestion;

import com.aijobhunter.common.error.ApiException;
import com.fasterxml.jackson.databind.MappingIterator;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class CsvJobParser {

    private static final CsvMapper MAPPER = new CsvMapper();

    private CsvJobParser() {
    }

    public static List<NormalizedJob> parse(String csvContent) {
        if (csvContent == null || csvContent.isBlank()) {
            throw ApiException.badRequest("CSV content is empty");
        }
        try {
            CsvSchema schema = CsvSchema.emptySchema().withHeader();
            MappingIterator<Map<String, String>> iterator =
                    MAPPER.readerFor(Map.class).with(schema).readValues(csvContent);
            List<NormalizedJob> jobs = new ArrayList<>();
            while (iterator.hasNext()) {
                Map<String, String> row = iterator.next();
                String title = first(row, "title", "job_title", "role");
                String company = first(row, "company", "organization", "employer");
                String description = first(row, "description", "job_description", "details");
                if (isBlank(title) || isBlank(company) || isBlank(description)) {
                    continue;
                }
                jobs.add(new NormalizedJob(
                        first(row, "external_id", "id", "job_id"),
                        title.trim(),
                        company.trim(),
                        first(row, "location", "city"),
                        parseBoolean(first(row, "remote", "remote_allowed", "is_remote")),
                        first(row, "seniority", "level"),
                        first(row, "employment_type", "type"),
                        parseInt(first(row, "salary_min", "min_salary")),
                        parseInt(first(row, "salary_max", "max_salary")),
                        first(row, "salary_currency", "currency"),
                        description.trim(),
                        first(row, "apply_url", "url", "link"),
                        first(row, "skills", "skills_text"),
                        Instant.now(),
                        row.toString()));
            }
            if (jobs.isEmpty()) {
                throw ApiException.badRequest("No valid job rows found in CSV (need title, company, description)");
            }
            return jobs;
        } catch (ApiException ex) {
            throw ex;
        } catch (IOException ex) {
            throw ApiException.badRequest("Failed to parse CSV: " + ex.getMessage());
        }
    }

    private static String first(Map<String, String> row, String... keys) {
        for (String key : keys) {
            for (Map.Entry<String, String> entry : row.entrySet()) {
                if (entry.getKey() != null && entry.getKey().equalsIgnoreCase(key) && entry.getValue() != null) {
                    return entry.getValue();
                }
            }
        }
        return null;
    }

    private static boolean parseBoolean(String value) {
        if (value == null) {
            return false;
        }
        return value.equalsIgnoreCase("true")
                || value.equalsIgnoreCase("yes")
                || value.equalsIgnoreCase("1")
                || value.equalsIgnoreCase("remote");
    }

    private static Integer parseInt(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(value.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
