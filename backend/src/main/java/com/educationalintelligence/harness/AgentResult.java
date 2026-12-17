package com.educationalintelligence.harness;

import java.util.Objects;

public record AgentResult(Status status, String message) {
    public enum Status { SUCCEEDED, NEEDS_CLARIFICATION, FAILED }

    public AgentResult {
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(message, "message");
    }
}
