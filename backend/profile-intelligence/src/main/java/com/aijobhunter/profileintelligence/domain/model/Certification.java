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

@Entity(name = "PiCertification")
@Table(name = "pi_certifications")
public class Certification {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profile_id", nullable = false)
    private CandidateProfile profile;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 200)
    private String authority;

    @Column(name = "credential_id", length = 120)
    private String credentialId;

    @Column(name = "credential_url", length = 1000)
    private String credentialUrl;

    @Column(name = "issued_on")
    private LocalDate issuedOn;

    @Column(name = "expires_on")
    private LocalDate expiresOn;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    protected Certification() {
    }

    public Certification(
            UUID id,
            String name,
            String authority,
            String credentialId,
            String credentialUrl,
            LocalDate issuedOn,
            LocalDate expiresOn,
            int sortOrder) {
        this.id = id == null ? UUID.randomUUID() : id;
        this.name = name;
        this.authority = authority;
        this.credentialId = credentialId;
        this.credentialUrl = credentialUrl;
        this.issuedOn = issuedOn;
        this.expiresOn = expiresOn;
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

    public String getAuthority() {
        return authority;
    }

    public String getCredentialId() {
        return credentialId;
    }

    public String getCredentialUrl() {
        return credentialUrl;
    }

    public LocalDate getIssuedOn() {
        return issuedOn;
    }

    public LocalDate getExpiresOn() {
        return expiresOn;
    }

    public int getSortOrder() {
        return sortOrder;
    }
}
