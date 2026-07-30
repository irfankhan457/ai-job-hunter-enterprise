package com.aijobhunter.profile.domain;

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

@Entity
@Table(name = "profile_skills")
public class ProfileSkill {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profile_id", nullable = false)
    private CandidateProfile profile;

    @Column(nullable = false, length = 120)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private SkillProficiency proficiency = SkillProficiency.INTERMEDIATE;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    protected ProfileSkill() {
    }

    public ProfileSkill(UUID id, String name, SkillProficiency proficiency, int sortOrder) {
        this.id = id;
        this.name = name;
        this.proficiency = proficiency;
        this.sortOrder = sortOrder;
    }

    public UUID getId() {
        return id;
    }

    public CandidateProfile getProfile() {
        return profile;
    }

    public void setProfile(CandidateProfile profile) {
        this.profile = profile;
    }

    public String getName() {
        return name;
    }

    public SkillProficiency getProficiency() {
        return proficiency;
    }

    public int getSortOrder() {
        return sortOrder;
    }
}
