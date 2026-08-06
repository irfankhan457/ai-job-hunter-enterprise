package com.aijobhunter.coverletterintelligence.domain.model;

/**
 * Workspace lifecycle / review status.
 * Includes Part 5 review workflow values while retaining DRAFT/ACTIVE/ARCHIVED from Parts 1–2.
 */
public enum CoverLetterStatus {
    DRAFT,
    ACTIVE,
    GENERATED,
    OPTIMIZED,
    UNDER_REVIEW,
    APPROVED,
    REJECTED,
    ARCHIVED
}
