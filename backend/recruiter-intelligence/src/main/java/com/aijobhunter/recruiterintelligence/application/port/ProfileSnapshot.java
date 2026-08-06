package com.aijobhunter.recruiterintelligence.application.port;

import java.util.UUID;

public record ProfileSnapshot(UUID id, String displayName, String headline) {
}
