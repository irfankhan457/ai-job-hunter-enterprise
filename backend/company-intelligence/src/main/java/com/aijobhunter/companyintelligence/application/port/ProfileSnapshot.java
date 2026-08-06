package com.aijobhunter.companyintelligence.application.port;

import java.util.UUID;

/** Local ACL snapshot — no foreign Profile Intelligence types. */
public record ProfileSnapshot(UUID id, String displayName, String headline) {
}
