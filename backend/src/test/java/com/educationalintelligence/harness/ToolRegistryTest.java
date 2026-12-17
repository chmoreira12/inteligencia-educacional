package com.educationalintelligence.harness;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ToolRegistryTest {
    private final AgentTool<String, Integer> length = new AgentTool<>() {
        public String id() { return "length"; }
        public Class<String> inputType() { return String.class; }
        public Class<Integer> outputType() { return Integer.class; }
        public Integer execute(String input) { return input.length(); }
    };

    @Test
    void enforcesAllowlistTypesAndBudget() {
        var registry = new ToolRegistry(List.of(length));
        assertThrows(SecurityException.class, () -> registry.openSession(Set.of(), 1).call("length", "a", Integer.class));
        var session = registry.openSession(Set.of("length"), 1);
        assertThrows(IllegalArgumentException.class, () -> session.call("length", 1, Integer.class));
        assertThrows(IllegalArgumentException.class, () -> session.call("length", "a", String.class));
        assertEquals(0, session.callsUsed());
        assertEquals(3, session.call("length", "abc", Integer.class));
        assertThrows(IllegalStateException.class, () -> session.call("length", "a", Integer.class));
        assertEquals(1, session.callsUsed());
    }

    @Test
    void rejectsDuplicateAndUnknownTools() {
        assertThrows(IllegalArgumentException.class, () -> new ToolRegistry(List.of(length, length)));
        var registry = new ToolRegistry(List.of(length));
        assertThrows(IllegalArgumentException.class, () -> registry.openSession(Set.of("missing"), 1));
    }
}
