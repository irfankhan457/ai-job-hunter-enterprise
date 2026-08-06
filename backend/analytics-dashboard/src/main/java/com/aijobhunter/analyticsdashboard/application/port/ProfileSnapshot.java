package com.aijobhunter.analyticsdashboard.application.port;

import java.util.UUID;

public record ProfileSnapshot(UUID id, String displayName, String headline, Integer yearsExperience) {
}
