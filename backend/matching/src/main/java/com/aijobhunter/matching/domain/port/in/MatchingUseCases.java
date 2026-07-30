package com.aijobhunter.matching.domain.port.in;

import com.aijobhunter.common.security.UserPrincipal;
import com.aijobhunter.matching.domain.port.in.MatchingCommands.MatchView;
import com.aijobhunter.matching.domain.port.in.MatchingCommands.RunCommand;
import com.aijobhunter.matching.domain.port.in.MatchingCommands.RunResult;
import com.aijobhunter.matching.domain.port.in.MatchingCommands.UpdateStatusCommand;
import java.util.List;
import java.util.UUID;

/**
 * Inbound port for the Matching bounded context.
 */
public interface MatchingUseCases {

    RunResult run(UserPrincipal principal, RunCommand command);

    List<MatchView> list(UserPrincipal principal);

    MatchView get(UserPrincipal principal, UUID matchId);

    MatchView updateStatus(UserPrincipal principal, UUID matchId, UpdateStatusCommand command);
}
