package com.aijobhunter.recruiterintelligence.application.port;

import com.aijobhunter.common.security.UserPrincipal;
import java.util.Optional;
import java.util.UUID;

public interface ProfileQueryPort {

    Optional<ProfileSnapshot> findProfile(UserPrincipal principal, UUID profileId);
}
