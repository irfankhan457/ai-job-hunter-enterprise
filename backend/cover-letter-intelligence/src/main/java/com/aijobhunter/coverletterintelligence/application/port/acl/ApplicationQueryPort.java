package com.aijobhunter.coverletterintelligence.application.port.acl;

import com.aijobhunter.common.security.UserPrincipal;
import java.util.Optional;
import java.util.UUID;

/** ACL port — Application Management (adapter in a later part). */
public interface ApplicationQueryPort {

    Optional<ApplicationSnapshot> findApplication(UserPrincipal principal, UUID applicationId);
}
