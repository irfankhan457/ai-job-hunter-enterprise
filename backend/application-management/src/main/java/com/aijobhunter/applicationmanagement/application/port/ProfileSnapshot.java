package com.aijobhunter.applicationmanagement.application.port;

import java.util.UUID;

/** Local anti-corruption snapshot of a candidate profile for application management. */
public record ProfileSnapshot(UUID id) {
}
