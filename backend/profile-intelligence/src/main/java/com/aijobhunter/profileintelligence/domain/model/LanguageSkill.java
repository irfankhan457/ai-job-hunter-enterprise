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

@Entity(name = "PiLanguageSkill")
@Table(name = "pi_languages")
public class LanguageSkill {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profile_id", nullable = false)
    private CandidateProfile profile;

    @Column(nullable = false, length = 80)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private LanguageProficiency proficiency = LanguageProficiency.PROFESSIONAL;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    protected LanguageSkill() {
    }

    public LanguageSkill(UUID id, String name, LanguageProficiency proficiency, int sortOrder) {
        this.id = id == null ? UUID.randomUUID() : id;
        this.name = name;
        this.proficiency = proficiency == null ? LanguageProficiency.PROFESSIONAL : proficiency;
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

    public LanguageProficiency getProficiency() {
        return proficiency;
    }

    public int getSortOrder() {
        return sortOrder;
    }
}
