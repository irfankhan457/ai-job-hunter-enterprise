package com.aijobhunter.common.port;

import java.util.List;
import java.util.UUID;

/**
 * Outbound port for AI-assisted skill extraction from free text.
 * Implemented by the ai module; consumed by profile without depending on ai types.
 */
public interface SkillExtractionPort {

    List<String> extractSkills(UUID tenantId, String text);
}
