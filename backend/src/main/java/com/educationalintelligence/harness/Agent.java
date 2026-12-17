package com.educationalintelligence.harness;

public interface Agent {
    String id();
    AgentResult execute(AgentRequest request);
}
