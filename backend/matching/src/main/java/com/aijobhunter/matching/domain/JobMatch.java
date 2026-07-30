package com.aijobhunter.matching.domain;

import com.aijobhunter.common.domain.TenantScopedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "job_matches")
public class JobMatch extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "profile_id", nullable = false)
    private UUID profileId;

    @Column(name = "job_id", nullable = false)
    private UUID jobId;

    @Column(nullable = false)
    private double score;

    @Column(columnDefinition = "text")
    private String explanation;

    @Column(name = "score_breakdown", columnDefinition = "text")
    private String scoreBreakdown;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private MatchStatus status = MatchStatus.NEW;

    protected JobMatch() {
    }

    public JobMatch(
            UUID id,
            UUID tenantId,
            UUID profileId,
            UUID jobId,
            double score,
            String explanation,
            String scoreBreakdown) {
        this.id = id;
        setTenantId(tenantId);
        this.profileId = profileId;
        this.jobId = jobId;
        this.score = score;
        this.explanation = explanation;
        this.scoreBreakdown = scoreBreakdown;
    }

    public UUID getId() {
        return id;
    }

    public UUID getProfileId() {
        return profileId;
    }

    public UUID getJobId() {
        return jobId;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public String getScoreBreakdown() {
        return scoreBreakdown;
    }

    public void setScoreBreakdown(String scoreBreakdown) {
        this.scoreBreakdown = scoreBreakdown;
    }

    public MatchStatus getStatus() {
        return status;
    }

    public void setStatus(MatchStatus status) {
        this.status = status;
    }
}
