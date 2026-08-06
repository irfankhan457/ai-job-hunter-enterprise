package com.aijobhunter.companyintelligence.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import com.aijobhunter.common.error.ApiException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity(name = "CoCompanyNote")
@Table(name = "co_company_notes")
public class CompanyNote extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "company_id", nullable = false)
    private UUID companyId;

    @Column(name = "author_user_id", nullable = false)
    private UUID authorUserId;

    @Column(nullable = false, columnDefinition = "text")
    private String body;

    protected CompanyNote() {
    }

    public CompanyNote(UUID id, UUID tenantId, UUID companyId, UUID authorUserId, String body) {
        if (body == null || body.isBlank()) {
            throw ApiException.badRequest("note body is required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.companyId = companyId;
        this.authorUserId = authorUserId;
        this.body = body.trim();
    }

    public void updateBody(String body) {
        if (body == null || body.isBlank()) {
            throw ApiException.badRequest("note body is required");
        }
        this.body = body.trim();
    }

    public UUID getId() {
        return id;
    }

    public UUID getCompanyId() {
        return companyId;
    }

    public UUID getAuthorUserId() {
        return authorUserId;
    }

    public String getBody() {
        return body;
    }
}
