package com.aijobhunter.resumeoptimizer.infrastructure.persistence;

import com.aijobhunter.resumeoptimizer.domain.model.OptimizationAiAuditEntry;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataOptimizationAiAuditRepository extends JpaRepository<OptimizationAiAuditEntry, UUID> {
}
