package com.aijobhunter.agent.orchestrator.support;

import com.aijobhunter.agent.runtime.domain.agent.Agent;
import com.aijobhunter.agent.runtime.domain.agent.AgentContext;
import com.aijobhunter.agent.runtime.domain.agent.AgentId;
import com.aijobhunter.agent.runtime.domain.agent.AgentResult;
import java.util.concurrent.atomic.AtomicInteger;

/** Test agents only — no business domain. */
public final class TestAgents {

    private TestAgents() {
    }

    public static Agent echo(String id) {
        return new Agent() {
            @Override
            public AgentId id() {
                return AgentId.of(id);
            }

            @Override
            public String name() {
                return id;
            }

            @Override
            public AgentResult execute(AgentContext context) {
                Object in = context.attribute("input").orElse("x");
                return AgentResult.success(id(), context.executionId(), id + ":" + in);
            }
        };
    }

    public static Agent counting(String id, AtomicInteger counter) {
        return new Agent() {
            @Override
            public AgentId id() {
                return AgentId.of(id);
            }

            @Override
            public String name() {
                return id;
            }

            @Override
            public AgentResult execute(AgentContext context) {
                counter.incrementAndGet();
                return AgentResult.success(id(), context.executionId(), counter.get());
            }
        };
    }

    public static Agent alwaysFail(String id) {
        return new Agent() {
            @Override
            public AgentId id() {
                return AgentId.of(id);
            }

            @Override
            public String name() {
                return id;
            }

            @Override
            public AgentResult execute(AgentContext context) {
                throw new IllegalStateException("fail-" + id);
            }
        };
    }

    public static Agent setMemoryFlag(String id, String key, Object value) {
        return new Agent() {
            @Override
            public AgentId id() {
                return AgentId.of(id);
            }

            @Override
            public String name() {
                return id;
            }

            @Override
            public AgentResult execute(AgentContext context) {
                // orchestrator shared memory is separate; agent writes via attributes path only
                return AgentResult.success(id(), context.executionId(), MapLike.of(key, value));
            }
        };
    }

    public record MapLike(String key, Object value) {
        static MapLike of(String k, Object v) {
            return new MapLike(k, v);
        }
    }
}
