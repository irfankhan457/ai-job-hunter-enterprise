package com.aijobhunter.coverletterintelligence.domain.model;

import com.aijobhunter.common.domain.TenantScopedEntity;
import com.aijobhunter.common.error.ApiException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.util.UUID;

@Entity(name = "ClCoverLetterTemplate")
@Table(name = "cl_templates")
public class CoverLetterTemplate extends TenantScopedEntity {

    @Id
    private UUID id;

    @Column(name = "owner_user_id")
    private UUID ownerUserId;

    @Column(nullable = false, length = 200)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "template_type", nullable = false, length = 32)
    private TemplateType templateType;

    @Column(nullable = false, columnDefinition = "text")
    private String bodyTemplate;

    @Enumerated(EnumType.STRING)
    @Column(length = 32)
    private Tone defaultTone;

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private Language defaultLanguage;

    @Column(name = "is_system", nullable = false)
    private boolean systemTemplate;

    @Version
    @Column(name = "row_version", nullable = false)
    private long rowVersion;

    protected CoverLetterTemplate() {
    }

    public CoverLetterTemplate(
            UUID id,
            UUID tenantId,
            UUID ownerUserId,
            String name,
            TemplateType templateType,
            String bodyTemplate,
            boolean systemTemplate) {
        if (tenantId == null) {
            throw new IllegalArgumentException("tenantId is required");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name is required");
        }
        if (bodyTemplate == null || bodyTemplate.isBlank()) {
            throw new IllegalArgumentException("bodyTemplate is required");
        }
        this.id = id == null ? UUID.randomUUID() : id;
        setTenantId(tenantId);
        this.ownerUserId = ownerUserId;
        this.name = name.trim();
        this.templateType = templateType == null ? TemplateType.GENERAL : templateType;
        this.bodyTemplate = bodyTemplate;
        this.systemTemplate = systemTemplate;
        this.defaultTone = Tone.PROFESSIONAL;
        this.defaultLanguage = Language.EN;
    }

    public void rename(String name) {
        if (name == null || name.isBlank()) {
            throw ApiException.badRequest("name is required");
        }
        this.name = name.trim();
    }

    public void updateBody(String bodyTemplate) {
        if (bodyTemplate == null || bodyTemplate.isBlank()) {
            throw ApiException.badRequest("bodyTemplate is required");
        }
        this.bodyTemplate = bodyTemplate;
    }

    public void updateDefaults(Tone tone, Language language) {
        if (tone != null) {
            this.defaultTone = tone;
        }
        if (language != null) {
            this.defaultLanguage = language;
        }
    }

    public void archive() {
        softDelete();
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwnerUserId() {
        return ownerUserId;
    }

    public String getName() {
        return name;
    }

    public TemplateType getTemplateType() {
        return templateType;
    }

    public String getBodyTemplate() {
        return bodyTemplate;
    }

    public Tone getDefaultTone() {
        return defaultTone;
    }

    public Language getDefaultLanguage() {
        return defaultLanguage;
    }

    public boolean isSystemTemplate() {
        return systemTemplate;
    }

    public long getRowVersion() {
        return rowVersion;
    }
}
