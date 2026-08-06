package com.aijobhunter.recruiterintelligence.application.port;

import java.util.UUID;

/** Local ACL snapshot — no foreign Company Intelligence types. */
public record CompanySnapshot(UUID id, String name, String domain) {
}
