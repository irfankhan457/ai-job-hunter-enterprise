package com.aijobhunter.coverletterintelligence.application.port.acl;

import java.util.List;
import java.util.UUID;

/** Local ACL snapshot — Profile Intelligence. */
public record ProfileSnapshot(
        UUID id, String displayName, String headline, Integer yearsExperience, List<String> skills) {
}
