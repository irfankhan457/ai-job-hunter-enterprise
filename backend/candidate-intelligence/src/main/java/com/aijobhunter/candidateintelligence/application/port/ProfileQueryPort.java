package com.aijobhunter.candidateintelligence.application.port;

import com.aijobhunter.common.security.UserPrincipal;
import java.util.UUID;

public interface ProfileQueryPort {

    ProfileSnapshot getProfile(UserPrincipal principal, UUID profileId);
}
