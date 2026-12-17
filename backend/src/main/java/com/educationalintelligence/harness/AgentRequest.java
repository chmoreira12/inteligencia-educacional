package com.educationalintelligence.harness;

import java.util.Objects;
import java.util.UUID;

public record AgentRequest(UUID executionId, String principalId, String prompt) {
    public AgentRequest {
        Objects.requireNonNull(executionId, "executionId");
        if (principalId == null || principalId.isBlank()) {
            throw new IllegalArgumentException("principalId is required");
        }
        if (prompt == null || prompt.isBlank() || prompt.length() > 4000) {
            throw new IllegalArgumentException("prompt must contain 1 to 4000 characters");
        }
    }
}
