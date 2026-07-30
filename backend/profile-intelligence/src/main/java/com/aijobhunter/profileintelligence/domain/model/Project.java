package com.aijobhunter.profileintelligence.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.UUID;

@Entity(name = "PiProject")
@Table(name = "pi_projects")
public class Project {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profile_id", nullable = false)
    private CandidateProfile profile;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "text")
    private String description;

    @Column(length = 120)
    private String role;

    @Column(length = 1000)
    private String url;

    @Column(columnDefinition = "text")
    private String technologies;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    protected Project() {
    }

    public Project(
            UUID id,
            String name,
            String description,
            String role,
            String url,
            String technologies,
            LocalDate startDate,
            LocalDate endDate,
            int sortOrder) {
        this.id = id == null ? UUID.randomUUID() : id;
        this.name = name;
        this.description = description;
        this.role = role;
        this.url = url;
        this.technologies = technologies;
        this.startDate = startDate;
        this.endDate = endDate;
        this.sortOrder = sortOrder;
    }

    void setProfile(CandidateProfile profile) {
        this.profile = profile;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getRole() {
        return role;
    }

    public String getUrl() {
        return url;
    }

    public String getTechnologies() {
        return technologies;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public int getSortOrder() {
        return sortOrder;
    }
}
