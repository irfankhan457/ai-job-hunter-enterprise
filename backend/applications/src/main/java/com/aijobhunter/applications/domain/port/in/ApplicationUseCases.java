package com.aijobhunter.applications.domain.port.in;

import com.aijobhunter.applications.domain.port.in.ApplicationCommands.ApplicationView;
import com.aijobhunter.applications.domain.port.in.ApplicationCommands.CreateCommand;
import com.aijobhunter.applications.domain.port.in.ApplicationCommands.PipelineView;
import com.aijobhunter.applications.domain.port.in.ApplicationCommands.TimelineView;
import com.aijobhunter.applications.domain.port.in.ApplicationCommands.TransitionCommand;
import com.aijobhunter.applications.domain.port.in.ApplicationCommands.UpdateCommand;
import com.aijobhunter.common.security.UserPrincipal;
import java.util.List;
import java.util.UUID;

/**
 * Inbound port (hexagonal driving side) for application tracking use-cases.
 */
public interface ApplicationUseCases {

    ApplicationView create(UserPrincipal principal, CreateCommand command);

    List<ApplicationView> list(UserPrincipal principal);

    ApplicationView get(UserPrincipal principal, UUID id);

    ApplicationView transition(UserPrincipal principal, UUID id, TransitionCommand command);

    ApplicationView update(UserPrincipal principal, UUID id, UpdateCommand command);

    List<TimelineView> events(UserPrincipal principal, UUID id);

    PipelineView pipeline(UserPrincipal principal);
}
