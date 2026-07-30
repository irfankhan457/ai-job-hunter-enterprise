package com.aijobhunter.agent.tools.application.port;

import com.aijobhunter.agent.tools.domain.ToolId;
import com.aijobhunter.agent.tools.domain.ToolLifecycleState;
import java.util.Optional;

public interface ToolLifecycleManager {

    void onRegistered(ToolId toolId);

    void onReady(ToolId toolId);

    void onDegraded(ToolId toolId, String reason);

    void onFailed(ToolId toolId, String reason);

    void onStopped(ToolId toolId);

    Optional<ToolLifecycleState> stateOf(ToolId toolId);
}
