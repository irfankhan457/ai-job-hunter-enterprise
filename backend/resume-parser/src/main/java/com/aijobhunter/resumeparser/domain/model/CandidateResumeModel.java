package com.aijobhunter.resumeparser.domain.model;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Deterministic structured resume model produced by the parsing pipeline.
 */
public final class CandidateResumeModel {

    private String fullName;
    private String email;
    private String phone;
    private String location;
    private String linkedIn;
    private String github;
    private String portfolio;
    private String summary;
    private final Set<String> skills = new LinkedHashSet<>();
    private final Set<String> technicalSkills = new LinkedHashSet<>();
    private final Set<String> softSkills = new LinkedHashSet<>();
    private final List<ExperienceItem> experience = new ArrayList<>();
    private final List<EducationItem> education = new ArrayList<>();
    private final List<String> certifications = new ArrayList<>();
    private final List<String> languages = new ArrayList<>();
    private final List<ProjectItem> projects = new ArrayList<>();
    private final List<String> awards = new ArrayList<>();
    private final List<String> publications = new ArrayList<>();
    private final List<String> patents = new ArrayList<>();
    private final List<String> achievements = new ArrayList<>();

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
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

    public String getLinkedIn() {
        return linkedIn;
    }

    public void setLinkedIn(String linkedIn) {
        this.linkedIn = linkedIn;
    }

    public String getGithub() {
        return github;
    }

    public void setGithub(String github) {
        this.github = github;
    }

    public String getPortfolio() {
        return portfolio;
    }

    public void setPortfolio(String portfolio) {
        this.portfolio = portfolio;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public Set<String> getSkills() {
        return skills;
    }

    public Set<String> getTechnicalSkills() {
        return technicalSkills;
    }

    public Set<String> getSoftSkills() {
        return softSkills;
    }

    public List<ExperienceItem> getExperience() {
        return experience;
    }

    public List<EducationItem> getEducation() {
        return education;
    }

    public List<String> getCertifications() {
        return certifications;
    }

    public List<String> getLanguages() {
        return languages;
    }

    public List<ProjectItem> getProjects() {
        return projects;
    }

    public List<String> getAwards() {
        return awards;
    }

    public List<String> getPublications() {
        return publications;
    }

    public List<String> getPatents() {
        return patents;
    }

    public List<String> getAchievements() {
        return achievements;
    }

    public record ExperienceItem(
            String company, String designation, String startDate, String endDate, String description) {
    }

    public record EducationItem(String institution, String degree, String field, String dates) {
    }

    public record ProjectItem(String name, String description, String technologies) {
    }
}
