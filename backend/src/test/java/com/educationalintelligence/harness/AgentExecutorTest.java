package com.educationalintelligence.harness;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

class AgentExecutorTest {
    private static Agent agent(Function<AgentRequest, AgentResult> action) {
        return new Agent() {
            public String id() { return "test-agent"; }
            public AgentResult execute(AgentRequest request) { return action.apply(request); }
        };
    }

    private static AgentRequest request() {
        return new AgentRequest(UUID.randomUUID(), "synthetic-user", "Test report");
    }

    @Test
    void delegatesToRegisteredAgent() {
        var executor = new AgentExecutor(new AgentRegistry(List.of(
                agent(r -> new AgentResult(AgentResult.Status.SUCCEEDED, r.prompt())))), 1);
        assertEquals("Test report", executor.execute("test-agent", request()).message());
        assertThrows(IllegalArgumentException.class, () -> executor.execute("missing", request()));
    }

    @Test
    void rejectsDuplicateIdsAndInvalidRequests() {
        var a = agent(r -> null);
        assertThrows(IllegalArgumentException.class, () -> new AgentRegistry(List.of(a, a)));
        assertThrows(IllegalArgumentException.class, () -> new AgentRequest(UUID.randomUUID(), "x", " "));
        assertThrows(IllegalArgumentException.class, () -> new AgentRequest(UUID.randomUUID(), "x", "a".repeat(4001)));
    }

    @Test
    void releasesPermitAfterFailureAndDoesNotExposeException() {
        var calls = new AtomicInteger();
        var executor = new AgentExecutor(new AgentRegistry(List.of(agent(r -> {
            if (calls.getAndIncrement() == 0) throw new IllegalStateException("sensitive detail");
            return new AgentResult(AgentResult.Status.SUCCEEDED, "ok");
        }))), 1);
        var failure = executor.execute("test-agent", request());
        assertEquals(AgentResult.Status.FAILED, failure.status());
        assertFalse(failure.message().contains("sensitive detail"));
        assertEquals(AgentResult.Status.SUCCEEDED, executor.execute("test-agent", request()).status());
    }

    @Test
    void rejectsConcurrentWorkBeyondCapacity() throws Exception {
        var started = new CountDownLatch(1);
        var release = new CountDownLatch(1);
        var executor = new AgentExecutor(new AgentRegistry(List.of(agent(r -> {
            started.countDown();
            try {
                if (!release.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("timeout");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(e);
            }
            return new AgentResult(AgentResult.Status.SUCCEEDED, "ok");
        }))), 1);
        try (var pool = Executors.newSingleThreadExecutor()) {
            var running = pool.submit(() -> executor.execute("test-agent", request()));
            try {
                assertTrue(started.await(5, TimeUnit.SECONDS));
                assertEquals("Execution capacity reached", executor.execute("test-agent", request()).message());
            } finally {
                release.countDown();
            }
            assertEquals(AgentResult.Status.SUCCEEDED, running.get(5, TimeUnit.SECONDS).status());
        }
    }
}
