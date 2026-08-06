package com.aijobhunter.aicareercoach.application.port.acl;

import com.aijobhunter.common.security.UserPrincipal;
import java.util.Optional;
import java.util.UUID;

/** ACL port — Profile Intelligence (adapter implemented in a later part). */
public interface ProfileQueryPort {

    Optional<ProfileSnapshot> findProfile(UserPrincipal principal, UUID profileId);

    Optional<ProfileSnapshot> findMyProfile(UserPrincipal principal);
}
