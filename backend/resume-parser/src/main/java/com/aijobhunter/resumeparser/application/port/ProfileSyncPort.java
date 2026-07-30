package com.aijobhunter.resumeparser.application.port;

import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.resumeparser.domain.model.CandidateResumeModel;
import java.util.Optional;
import java.util.UUID;

public interface ProfileSyncPort {

    /**
     * Maps a parsed resume into the Profile Intelligence canonical profile (create or update).
     * @return profile id if synced
     */
    Optional<UUID> syncToProfile(UserPrincipal principal, CandidateResumeModel resume, UUID documentId);
}
