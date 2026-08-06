package com.aijobhunter.coverletterintelligence.application.port.acl;

import com.aijobhunter.common.security.UserPrincipal;
import java.util.Optional;
import java.util.UUID;

/** ACL port — Company Intelligence (adapter in a later part). */
public interface CompanyQueryPort {

    Optional<CompanySnapshot> findCompany(UserPrincipal principal, UUID companyId);
}
