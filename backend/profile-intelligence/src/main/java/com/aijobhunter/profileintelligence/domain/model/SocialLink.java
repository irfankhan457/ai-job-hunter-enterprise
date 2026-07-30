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

@Entity(name = "PiSocialLink")
@Table(name = "pi_social_links")
public class SocialLink {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profile_id", nullable = false)
    private CandidateProfile profile;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private SocialPlatform platform;

    @Column(nullable = false, length = 1000)
    private String url;

    @Column(length = 120)
    private String label;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    protected SocialLink() {
    }

    public SocialLink(UUID id, SocialPlatform platform, String url, String label, int sortOrder) {
        this.id = id == null ? UUID.randomUUID() : id;
        this.platform = platform == null ? SocialPlatform.OTHER : platform;
        this.url = url;
        this.label = label;
        this.sortOrder = sortOrder;
    }

    void setProfile(CandidateProfile profile) {
        this.profile = profile;
    }

    public UUID getId() {
        return id;
    }

    public SocialPlatform getPlatform() {
        return platform;
    }

    public String getUrl() {
        return url;
    }

    public String getLabel() {
        return label;
    }

    public int getSortOrder() {
        return sortOrder;
    }
}
