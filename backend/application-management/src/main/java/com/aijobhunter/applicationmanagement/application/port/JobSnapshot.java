package com.aijobhunter.applicationmanagement.application.port;

import java.util.UUID;

/** Local anti-corruption snapshot of a job for application management. */
public record JobSnapshot(UUID id, String title, String company) {
}
