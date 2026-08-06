package com.aijobhunter.recruiterintelligence.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import com.aijobhunter.common.error.ApiException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity(name = "RiRecruiterNote")
@Table(name = "ri_notes")
public class RecruiterNote extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "recruiter_id", nullable = false)
    private UUID recruiterId;

    @Column(name = "author_user_id", nullable = false)
    private UUID authorUserId;

    @Column(nullable = false, columnDefinition = "text")
    private String body;

    protected RecruiterNote() {
    }

    public RecruiterNote(UUID id, UUID tenantId, UUID recruiterId, UUID authorUserId, String body) {
        if (body == null || body.isBlank()) {
            throw ApiException.badRequest("note body is required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.recruiterId = recruiterId;
        this.authorUserId = authorUserId;
        this.body = body.trim();
    }

    public UUID getId() {
        return id;
    }

    public UUID getRecruiterId() {
        return recruiterId;
    }

    public UUID getAuthorUserId() {
        return authorUserId;
    }

    public String getBody() {
        return body;
    }
}
