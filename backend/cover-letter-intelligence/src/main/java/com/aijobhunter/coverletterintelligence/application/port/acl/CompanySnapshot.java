package com.aijobhunter.coverletterintelligence.application.port.acl;

import java.util.UUID;

/** Local ACL snapshot — Company Intelligence. */
public record CompanySnapshot(UUID id, String name, String domain, String industry) {
}
