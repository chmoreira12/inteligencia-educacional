package com.educationalintelligence.harness;

public interface AgentTool<I, O> {
    String id();
    Class<I> inputType();
    Class<O> outputType();
    O execute(I input);
}
