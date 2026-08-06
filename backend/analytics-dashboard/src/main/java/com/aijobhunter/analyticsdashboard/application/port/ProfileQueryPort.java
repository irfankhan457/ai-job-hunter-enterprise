package com.aijobhunter.analyticsdashboard.application.port;

import com.aijobhunter.common.security.UserPrincipal;
import java.util.Optional;

public interface ProfileQueryPort {

    Optional<ProfileSnapshot> findMyProfile(UserPrincipal principal);
}
