package com.educationalintelligence.harness;

import java.util.Objects;
import java.util.concurrent.Semaphore;

/**
 * Synchronous foundation only. Rejects concurrent work beyond the limit.
 * No external exposure until authorization, timeout and audit are implemented.
 */
public final class AgentExecutor {
    private final AgentRegistry registry;
    private final Semaphore permits;

    public AgentExecutor(AgentRegistry registry, int maxConcurrent) {
        this.registry = Objects.requireNonNull(registry);
        if (maxConcurrent < 1) {
            throw new IllegalArgumentException("maxConcurrent must be positive");
        }
        permits = new Semaphore(maxConcurrent);
    }

    public AgentResult execute(String agentId, AgentRequest request) {
        Objects.requireNonNull(request, "request");
        Agent agent = registry.find(agentId)
                .orElseThrow(() -> new IllegalArgumentException("unknown agent"));
        if (!permits.tryAcquire()) {
            return new AgentResult(AgentResult.Status.FAILED, "Execution capacity reached");
        }
        try {
            return Objects.requireNonNull(agent.execute(request));
        } catch (RuntimeException exception) {
            return new AgentResult(AgentResult.Status.FAILED, "Agent execution failed");
        } finally {
            permits.release();
        }
    }
}
