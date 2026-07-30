package com.aijobhunter.matching.domain;

import com.aijobhunter.common.port.JobQueryPort.JobSnapshot;
import com.aijobhunter.common.port.ProfileQueryPort.ProfileSnapshot;


/**
 * Domain service contract for scoring a profile against a job.
 */
public interface MatchScorer {

    MatchScoreBreakdown score(ProfileSnapshot profile, JobSnapshot job);
}
