package com.educationalintelligence.harness;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class AgentRegistry {
    private final Map<String, Agent> agents;

    public AgentRegistry(Collection<Agent> registeredAgents) {
        Map<String, Agent> index = new HashMap<>();
        for (Agent agent : registeredAgents) {
            Objects.requireNonNull(agent, "agent");
            String id = agent.id();
            if (id == null || !id.matches("[a-z][a-z0-9-]{0,63}")) {
                throw new IllegalArgumentException("invalid agent id");
            }
            if (index.putIfAbsent(id, agent) != null) {
                throw new IllegalArgumentException("duplicate agent id: " + id);
            }
        }
        agents = Map.copyOf(index);
    }

    public Optional<Agent> find(String id) {
        return id == null ? Optional.empty() : Optional.ofNullable(agents.get(id));
    }
}
