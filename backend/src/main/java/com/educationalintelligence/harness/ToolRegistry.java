package com.educationalintelligence.harness;

import java.util.*;

public final class ToolRegistry {
    private final Map<String, AgentTool<?, ?>> tools;

    public ToolRegistry(Collection<AgentTool<?, ?>> registered) {
        Map<String, AgentTool<?, ?>> index = new HashMap<>();
        for (var tool : registered) {
            Objects.requireNonNull(tool);
            String id = tool.id();
            if (id == null || !id.matches("[a-z][a-z0-9-]{0,63}") || index.putIfAbsent(id, tool) != null) {
                throw new IllegalArgumentException("Invalid or duplicate tool id");
            }
            Objects.requireNonNull(tool.inputType());
            Objects.requireNonNull(tool.outputType());
        }
        tools = Map.copyOf(index);
    }

    public ToolSession openSession(Set<String> allowed, int maxCalls) {
        if (!tools.keySet().containsAll(allowed)) {
            throw new IllegalArgumentException("Unknown tool in policy");
        }
        return new ToolSession(tools, allowed, maxCalls);
    }
}
