package com.aijobhunter.profileintelligence.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity(name = "PiProfileSkill")
@Table(name = "pi_skills")
public class ProfileSkill {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profile_id", nullable = false)
    private CandidateProfile profile;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 80)
    private String category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private SkillProficiency proficiency = SkillProficiency.INTERMEDIATE;

    @Column(name = "years_used")
    private Integer yearsUsed;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    protected ProfileSkill() {
    }

    public ProfileSkill(
            UUID id,
            String name,
            String category,
            SkillProficiency proficiency,
            Integer yearsUsed,
            int sortOrder) {
        this.id = id == null ? UUID.randomUUID() : id;
        this.name = name;
        this.category = category;
        this.proficiency = proficiency == null ? SkillProficiency.INTERMEDIATE : proficiency;
        this.yearsUsed = yearsUsed;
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

    public String getCategory() {
        return category;
    }

    public SkillProficiency getProficiency() {
        return proficiency;
    }

    public Integer getYearsUsed() {
        return yearsUsed;
    }

    public int getSortOrder() {
        return sortOrder;
    }
}
