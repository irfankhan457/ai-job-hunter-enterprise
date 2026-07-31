package com.aijobhunter.interviewintelligence.application.pipeline;

import com.aijobhunter.interviewintelligence.domain.model.Difficulty;
import com.aijobhunter.interviewintelligence.domain.model.ExperienceLevel;
import com.aijobhunter.interviewintelligence.domain.model.QuestionCategory;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * Selects interview questions from the catalog without AI.
 * Stable ordering by match score then catalogId; optional seed only reorders equal-score bands.
 */
@Component
public class DeterministicQuestionEngine {

    private final InterviewQuestionCatalog catalog;

    public DeterministicQuestionEngine(InterviewQuestionCatalog catalog) {
        this.catalog = catalog;
    }

    public List<SelectedCatalogQuestion> select(QuestionSelectionCriteria criteria) {
        List<Scored> scored = new ArrayList<>();
        Set<String> allSkills = criteria.allSkills();

        for (CatalogQuestionTemplate t : catalog.active()) {
            if (!criteria.categories().isEmpty() && !criteria.categories().contains(t.category())) {
                continue;
            }
            if (!criteria.difficulties().isEmpty() && !criteria.difficulties().contains(t.difficulty())) {
                continue;
            }
            if (!criteria.technologiesFilter().isEmpty()
                    && !t.technologies().isEmpty()
                    && t.technologies().stream().noneMatch(criteria.technologiesFilter()::contains)
                    && !bodyNeedsSkillPlaceholder(t)) {
                continue;
            }
            if (!t.experienceLevels().isEmpty() && !t.experienceLevels().contains(criteria.experienceLevel())) {
                continue;
            }

            int score = score(t, criteria, allSkills);
            if (score <= 0 && !isUniversal(t)) {
                // Still allow universal behavioral/company with base score
                continue;
            }
            if (score < 0) {
                continue;
            }

            List<String> renderedBodies = renderBodies(t, allSkills);
            for (String body : renderedBodies) {
                scored.add(new Scored(t, body, Math.max(score, isUniversal(t) ? 1 : score)));
            }
        }

        // Stable sort: score desc, catalogId asc, body asc
        scored.sort(Comparator.comparingInt(Scored::score)
                .reversed()
                .thenComparing(s -> s.template().catalogId())
                .thenComparing(Scored::body));

        if (criteria.seed() != null) {
            scored = applySeededBandShuffle(scored, criteria.seed());
        }

        // Deduplicate by catalogId + normalized body
        List<SelectedCatalogQuestion> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        int rank = 1;
        for (Scored s : scored) {
            String key = s.template().catalogId() + "|" + normalizeBody(s.body());
            if (!seen.add(key)) {
                continue;
            }
            // Prefer skill-specific variants when filter is set
            if (!criteria.technologiesFilter().isEmpty()
                    && !s.template().technologies().isEmpty()
                    && s.template().technologies().stream().noneMatch(criteria.technologiesFilter()::contains)
                    && !bodyContainsAny(s.body(), criteria.technologiesFilter())) {
                continue;
            }
            List<String> tags = new ArrayList<>(s.template().tags());
            tags.add("catalog:" + s.template().catalogId());
            out.add(new SelectedCatalogQuestion(
                    s.template().catalogId(),
                    s.template().category(),
                    s.template().difficulty(),
                    s.body(),
                    List.copyOf(tags),
                    s.score(),
                    rank++));
            if (out.size() >= criteria.maxQuestions()) {
                break;
            }
        }
        return out;
    }

    private static boolean isUniversal(CatalogQuestionTemplate t) {
        return t.technologies().isEmpty()
                && t.roleKeywords().isEmpty()
                && (t.category() == QuestionCategory.BEHAVIORAL
                        || t.category() == QuestionCategory.COMPANY
                        || t.category() == QuestionCategory.ROLE);
    }

    private int score(CatalogQuestionTemplate t, QuestionSelectionCriteria criteria, Set<String> allSkills) {
        int score = 0;
        String jobText = criteria.jobTextLower();

        // Technology overlap
        int techHits = 0;
        for (String tech : t.technologies()) {
            if (allSkills.contains(tech) || jobText.contains(tech)) {
                techHits++;
            }
        }
        if (!t.technologies().isEmpty()) {
            if (techHits == 0 && !bodyNeedsSkillPlaceholder(t)) {
                return -1;
            }
            score += techHits * 10;
        }

        // Role keywords
        int roleHits = 0;
        for (String kw : t.roleKeywords()) {
            if (jobText.contains(kw)) {
                roleHits++;
            }
        }
        if (!t.roleKeywords().isEmpty()) {
            if (roleHits == 0) {
                score -= 2;
            } else {
                score += roleHits * 5;
            }
        }

        // Experience exact match bonus
        if (t.experienceLevels().isEmpty()) {
            score += 1;
        } else if (t.experienceLevels().contains(criteria.experienceLevel())) {
            score += 4;
        }

        // Difficulty: mild preference for MEDIUM when unspecified
        if (criteria.difficulties().isEmpty() && t.difficulty() == Difficulty.MEDIUM) {
            score += 1;
        }

        // Skill placeholder templates need at least one skill
        if (bodyNeedsSkillPlaceholder(t) && allSkills.isEmpty()) {
            return -1;
        }
        if (bodyNeedsSkillPlaceholder(t)) {
            score += 8;
        }

        // Base for universal
        if (isUniversal(t)) {
            score = Math.max(score, 3);
        }

        return score;
    }

    private static boolean bodyNeedsSkillPlaceholder(CatalogQuestionTemplate t) {
        return t.bodyTemplate().contains("{skill}");
    }

    private List<String> renderBodies(CatalogQuestionTemplate t, Set<String> allSkills) {
        if (!bodyNeedsSkillPlaceholder(t)) {
            return List.of(t.bodyTemplate());
        }
        // Expand up to 3 top skills for placeholder templates
        List<String> skills = allSkills.stream().limit(3).toList();
        if (skills.isEmpty()) {
            return List.of();
        }
        List<String> bodies = new ArrayList<>();
        for (String skill : skills) {
            bodies.add(t.bodyTemplate().replace("{skill}", skill));
        }
        return bodies;
    }

    /**
     * Within each equal match-score band, shuffle with a seeded RNG then re-attach bands in score order.
     */
    private static List<Scored> applySeededBandShuffle(List<Scored> sorted, long seed) {
        Map<Integer, List<Scored>> bands = new LinkedHashMap<>();
        for (Scored s : sorted) {
            bands.computeIfAbsent(s.score(), k -> new ArrayList<>()).add(s);
        }
        Random random = new Random(seed);
        List<Scored> result = new ArrayList<>(sorted.size());
        // bands already insertion-ordered by first occurrence which followed score desc
        List<Integer> scoreKeys = new ArrayList<>(bands.keySet());
        scoreKeys.sort(Comparator.reverseOrder());
        for (Integer score : scoreKeys) {
            List<Scored> band = new ArrayList<>(bands.get(score));
            // Fisher-Yates with seed
            for (int i = band.size() - 1; i > 0; i--) {
                int j = random.nextInt(i + 1);
                Scored tmp = band.get(i);
                band.set(i, band.get(j));
                band.set(j, tmp);
            }
            // secondary stable order within shuffled band by catalogId for reproducibility of ties after shuffle step
            // keep shuffle order as-is (seeded)
            result.addAll(band);
        }
        return result;
    }

    private static String normalizeBody(String body) {
        return body == null ? "" : body.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }

    private static boolean bodyContainsAny(String body, Set<String> needles) {
        String lower = body.toLowerCase(Locale.ROOT);
        for (String n : needles) {
            if (lower.contains(n)) {
                return true;
            }
        }
        return false;
    }

    private record Scored(CatalogQuestionTemplate template, String body, int score) {
    }
}
