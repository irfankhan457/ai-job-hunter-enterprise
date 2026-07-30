package com.aijobhunter.resumeoptimizer.domain.model;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Optimized resume snapshot (never written back to Profile Intelligence).
 */
public final class OptimizedResume {

    private String displayName;
    private String headline;
    private String summary;
    private String email;
    private String phone;
    private String location;
    private final Set<String> skills = new LinkedHashSet<>();
    private final List<ExperienceBullet> experiences = new ArrayList<>();
    private final List<String> achievements = new ArrayList<>();
    private final List<String> atsKeywords = new ArrayList<>();

    public record ExperienceBullet(String title, String company, String enhancedBullets) {
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getHeadline() {
        return headline;
    }

    public void setHeadline(String headline) {
        this.headline = headline;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Set<String> getSkills() {
        return skills;
    }

    public List<ExperienceBullet> getExperiences() {
        return experiences;
    }

    public List<String> getAchievements() {
        return achievements;
    }

    public List<String> getAtsKeywords() {
        return atsKeywords;
    }
}
