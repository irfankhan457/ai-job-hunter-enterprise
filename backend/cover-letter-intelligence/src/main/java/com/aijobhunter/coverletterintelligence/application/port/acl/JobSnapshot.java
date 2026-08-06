package com.aijobhunter.coverletterintelligence.application.port.acl;

import java.util.List;
import java.util.UUID;

/** Local ACL snapshot — Job Intelligence. */
public record JobSnapshot(UUID id, String title, String company, List<String> skills) {
}
