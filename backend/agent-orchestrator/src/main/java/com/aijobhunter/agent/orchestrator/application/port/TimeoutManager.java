package com.aijobhunter.agent.orchestrator.application.port;

import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeoutException;

public interface TimeoutManager {

    <T> T runWithTimeout(Callable<T> task, Duration timeout) throws Exception, TimeoutException;
}
