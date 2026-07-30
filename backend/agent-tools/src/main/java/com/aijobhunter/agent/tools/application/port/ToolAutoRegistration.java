package com.aijobhunter.agent.tools.application.port;

/**
 * Discovers plugins/built-ins and registers them at startup.
 */
public interface ToolAutoRegistration {

    int registerAll();
}
