package com.aijobhunter.ai.infrastructure;

import com.aijobhunter.ai.service.SkillExtractionService;
import com.aijobhunter.common.port.SkillExtractionPort;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class SkillExtractionPortAdapter implements SkillExtractionPort {

    private final SkillExtractionService skillExtractionService;

    public SkillExtractionPortAdapter(SkillExtractionService skillExtractionService) {
        this.skillExtractionService = skillExtractionService;
    }

    @Override
    public List<String> extractSkills(UUID tenantId, String text) {
        return skillExtractionService.extractSkills(tenantId, text);
    }
}
