package com.aijobhunter.recruiterintelligence.application.port;

import com.aijobhunter.common.security.UserPrincipal;
import java.util.Optional;
import java.util.UUID;

public interface ApplicationQueryPort {

    Optional<ApplicationSnapshot> findApplication(UserPrincipal principal, UUID applicationId);
}
