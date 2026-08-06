package com.aijobhunter.companyintelligence.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aijobhunter.common.error.ApiException;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CompanyProfileTest {

    @Test
    void requiresName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CompanyProfile(null, UUID.randomUUID(), UUID.randomUUID(), "  "));
    }

    @Test
    void applyAiInsights() {
        CompanyProfile c = new CompanyProfile(null, UUID.randomUUID(), UUID.randomUUID(), "Acme");
        c.applyAiInsights("sum", "risk", "hire", 0.5, "stub", "p", "1.0.0");
        assertEquals("sum", c.getAiSummary());
        assertEquals("risk", c.getAiRiskAssessment());
        assertEquals("hire", c.getAiHiringInsights());
        assertTrue(c.getAiGeneratedAt() != null);
    }

    @Test
    void ownershipGuard() {
        UUID owner = UUID.randomUUID();
        CompanyProfile c = new CompanyProfile(null, UUID.randomUUID(), owner, "Acme");
        assertThrows(ApiException.class, () -> c.assertOwnedBy(UUID.randomUUID()));
        c.assertOwnedBy(owner);
    }
}
