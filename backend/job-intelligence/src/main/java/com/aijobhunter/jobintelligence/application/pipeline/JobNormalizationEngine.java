package com.aijobhunter.jobintelligence.application.pipeline;

import com.aijobhunter.jobintelligence.domain.model.JobFamily;
import com.aijobhunter.jobintelligence.domain.model.JobSeniority;
import com.aijobhunter.jobintelligence.domain.model.NormalizedJob;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Deterministic job normalization / extraction (no AI).
 */
@Component
public class JobNormalizationEngine {

    private static final Pattern SALARY = Pattern.compile(
            "(?i)(?:USD|\\$|EUR|€|GBP|£)\\s*([0-9]{2,3}(?:,[0-9]{3})*(?:k)?)\\s*[-–—to]+\\s*(?:USD|\\$|EUR|€|GBP|£)?\\s*([0-9]{2,3}(?:,[0-9]{3})*(?:k)?)");
    private static final Pattern SALARY_SINGLE =
            Pattern.compile("(?i)(?:USD|\\$)\\s*([0-9]{2,3}(?:,[0-9]{3})*(?:k)?)\\s*(?:/\\s*year|per year|annually)?");
    private static final Pattern YEARS = Pattern.compile(
            "(?i)(\\d{1,2})\\s*[+]?\\s*(?:-|to)?\\s*(\\d{1,2})?\\s*\\+?\\s*years?(?:\\s+of)?\\s+experience");

    public NormalizedJob normalize(String title, String company, String location, String description) {
        NormalizedJob job = new NormalizedJob();
        job.setTitle(clean(title));
        job.setCompany(clean(company));
        job.setLocation(clean(location));
        job.setDescription(description == null ? "" : description.trim());
        job.setNormalizedTitle(normalizeTitle(job.getTitle()));
        job.audit("normalize.title");

        // company already set; extraction reinforces from description if blank
        if (job.getCompany() == null || job.getCompany().isBlank()) {
            job.setCompany(extractCompany(job.getDescription()));
            job.audit("extract.company");
        }

        job.getSkills().addAll(JobSkillCatalog.extractSkills(job.getTitle() + "\n" + job.getDescription()));
        job.audit("extract.skills count=" + job.getSkills().size());

        extractSalary(job);
        extractExperience(job);
        detectRemote(job);
        detectVisa(job);
        detectSeniority(job);
        classifyFamily(job);

        job.setContentHash(sha256(job.getTitle() + "|" + job.getCompany() + "|" + job.getDescription()));
        job.audit("hash=" + job.getContentHash());
        return job;
    }

    private void extractSalary(NormalizedJob job) {
        String text = job.getTitle() + "\n" + job.getDescription();
        Matcher m = SALARY.matcher(text);
        if (m.find()) {
            job.setSalaryMin(parseMoney(m.group(1)));
            job.setSalaryMax(parseMoney(m.group(2)));
            job.setSalaryCurrency(detectCurrency(m.group(0)));
            job.audit("extract.salary range");
            return;
        }
        Matcher s = SALARY_SINGLE.matcher(text);
        if (s.find()) {
            int v = parseMoney(s.group(1));
            job.setSalaryMin(v);
            job.setSalaryMax(v);
            job.setSalaryCurrency("USD");
            job.audit("extract.salary single");
        }
    }

    private void extractExperience(NormalizedJob job) {
        Matcher m = YEARS.matcher(job.getDescription());
        if (m.find()) {
            int a = Integer.parseInt(m.group(1));
            Integer b = m.group(2) == null ? null : Integer.parseInt(m.group(2));
            job.setExperienceYearsMin(a);
            job.setExperienceYearsMax(b == null ? a : b);
            job.audit("extract.experience");
        }
    }

    private void detectRemote(NormalizedJob job) {
        String t = (job.getLocation() + " " + job.getDescription() + " " + job.getTitle()).toLowerCase(Locale.ROOT);
        boolean remote = t.contains("remote")
                || t.contains("work from home")
                || t.contains("wfh")
                || t.contains("distributed team");
        job.setRemoteAllowed(remote);
        job.audit("detect.remote=" + remote);
    }

    private void detectVisa(NormalizedJob job) {
        String t = job.getDescription().toLowerCase(Locale.ROOT);
        boolean visa = t.contains("visa sponsorship")
                || t.contains("sponsor visa")
                || t.contains("h1b")
                || t.contains("work authorization sponsorship");
        if (t.contains("no sponsorship") || t.contains("without sponsorship") || t.contains("must be authorized")) {
            visa = false;
        }
        job.setVisaSponsorship(visa);
        job.audit("detect.visa=" + visa);
    }

    private void detectSeniority(NormalizedJob job) {
        String t = (job.getTitle() + " " + job.getDescription()).toLowerCase(Locale.ROOT);
        JobSeniority s = JobSeniority.UNKNOWN;
        if (containsAny(t, "intern", "internship")) {
            s = JobSeniority.INTERN;
        } else if (containsAny(t, "principal", "staff engineer", "distinguished")) {
            s = JobSeniority.PRINCIPAL;
        } else if (containsAny(t, "director", "vp ", "head of", "cto")) {
            s = JobSeniority.EXECUTIVE;
        } else if (containsAny(t, "lead ", " tech lead", "team lead")) {
            s = JobSeniority.LEAD;
        } else if (containsAny(t, "senior", "sr.", "sr ")) {
            s = JobSeniority.SENIOR;
        } else if (containsAny(t, "junior", "jr.", "entry level", "associate")) {
            s = JobSeniority.JUNIOR;
        } else if (containsAny(t, "mid-level", "mid level", "intermediate")) {
            s = JobSeniority.MID;
        } else if (job.getExperienceYearsMin() != null) {
            int y = job.getExperienceYearsMin();
            if (y >= 8) {
                s = JobSeniority.LEAD;
            } else if (y >= 5) {
                s = JobSeniority.SENIOR;
            } else if (y >= 2) {
                s = JobSeniority.MID;
            } else {
                s = JobSeniority.JUNIOR;
            }
        } else {
            s = JobSeniority.MID;
        }
        job.setSeniority(s);
        job.audit("detect.seniority=" + s);
    }

    private void classifyFamily(NormalizedJob job) {
        String title = job.getTitle() == null ? "" : job.getTitle().toLowerCase(Locale.ROOT);
        String skills = String.join(" ", job.getSkills()).toLowerCase(Locale.ROOT);
        String all = title + " " + skills;
        JobFamily f = JobFamily.OTHER;
        // Prefer explicit role words in the title over skill keywords.
        if (containsAny(title, "security engineer", "appsec")) {
            f = JobFamily.SECURITY;
        } else if (containsAny(title, "machine learning", "ml engineer", "ai engineer")) {
            f = JobFamily.ML;
        } else if (containsAny(title, "data engineer", "analytics engineer")) {
            f = JobFamily.DATA;
        } else if (containsAny(title, "devops", "sre", "platform engineer")) {
            f = JobFamily.DEVOPS;
        } else if (containsAny(title, "ios", "android", "mobile")) {
            f = JobFamily.MOBILE;
        } else if (containsAny(title, "product manager")) {
            f = JobFamily.PRODUCT;
        } else if (containsAny(title, "full stack", "fullstack")) {
            f = JobFamily.FULLSTACK;
        } else if (containsAny(title, "frontend", "front-end", "ui engineer")) {
            f = JobFamily.FRONTEND;
        } else if (containsAny(title, "backend", "back-end")) {
            f = JobFamily.BACKEND;
        } else if (containsAny(all, "security", "appsec")) {
            f = JobFamily.SECURITY;
        } else if (containsAny(all, "pytorch", "machine learning")) {
            f = JobFamily.ML;
        } else if (containsAny(all, "spark", "airflow", "data engineer")) {
            f = JobFamily.DATA;
        } else if (containsAny(all, "devops", "sre") && !containsAny(title, "backend", "java", "engineer")) {
            f = JobFamily.DEVOPS;
        } else if (containsAny(all, "react", "angular", "vue") && !containsAny(all, "java", "spring", "backend")) {
            f = JobFamily.FRONTEND;
        } else if (containsAny(all, "java", "spring", "backend", "api")) {
            f = JobFamily.BACKEND;
        } else if (containsAny(all, "kubernetes", "terraform", "devops")) {
            f = JobFamily.DEVOPS;
        }
        job.setJobFamily(f);
        job.setClassificationNotes("deterministic family=" + f);
        job.audit("classify.family=" + f);
    }

    private static String extractCompany(String description) {
        if (description == null) {
            return "Unknown";
        }
        Matcher m = Pattern.compile("(?i)(?:at|join)\\s+([A-Z][A-Za-z0-9 .,&-]{2,40})").matcher(description);
        if (m.find()) {
            return m.group(1).trim();
        }
        return "Unknown";
    }

    private static String normalizeTitle(String title) {
        if (title == null) {
            return "";
        }
        return title.toLowerCase(Locale.ROOT)
                .replaceAll("\\(remote\\)", "")
                .replaceAll("[^a-z0-9 +#./-]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private static int parseMoney(String raw) {
        String s = raw.toLowerCase(Locale.ROOT).replace(",", "").trim();
        boolean k = s.endsWith("k");
        if (k) {
            s = s.substring(0, s.length() - 1);
        }
        int v = Integer.parseInt(s);
        return k ? v * 1000 : v;
    }

    private static String detectCurrency(String s) {
        if (s.contains("€") || s.toUpperCase(Locale.ROOT).contains("EUR")) {
            return "EUR";
        }
        if (s.contains("£") || s.toUpperCase(Locale.ROOT).contains("GBP")) {
            return "GBP";
        }
        return "USD";
    }

    private static boolean containsAny(String text, String... needles) {
        for (String n : needles) {
            if (text.contains(n)) {
                return true;
            }
        }
        return false;
    }

    private static String clean(String s) {
        return s == null ? null : s.trim();
    }

    private static String sha256(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            return Integer.toHexString(text.hashCode());
        }
    }
}
