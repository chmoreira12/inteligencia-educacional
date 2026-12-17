package com.educationalintelligence.harness;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/** The allowlist comes from trusted application policy, never from a prompt. */
public final class ToolSession {
    private final Map<String, AgentTool<?, ?>> tools;
    private final Set<String> allowed;
    private final int maxCalls;
    private final AtomicInteger calls = new AtomicInteger();

    ToolSession(Map<String, AgentTool<?, ?>> tools, Set<String> allowed, int maxCalls) {
        if (maxCalls < 1 || maxCalls > 100) throw new IllegalArgumentException("Invalid tool budget");
        this.tools = Map.copyOf(tools);
        this.allowed = Set.copyOf(allowed);
        this.maxCalls = maxCalls;
    }

    public <O> O call(String id, Object input, Class<O> outputType) {
        if (id == null || !allowed.contains(id)) throw new SecurityException("Tool not allowed");
        var tool = tools.get(id);
        if (!tool.inputType().isInstance(input) || !tool.outputType().equals(outputType)) {
            throw new IllegalArgumentException("Invalid tool contract");
        }
        if (calls.getAndUpdate(n -> n < maxCalls ? n + 1 : n) >= maxCalls) {
            throw new IllegalStateException("Tool budget exhausted");
        }
        return outputType.cast(Objects.requireNonNull(invoke(tool, input)));
    }

    private static <I, O> O invoke(AgentTool<I, O> tool, Object input) {
        return tool.execute(tool.inputType().cast(input));
    }

    public int callsUsed() { return calls.get(); }
}
