package com.educationalintelligence.reports;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(OutputCaptureExtension.class)
class ReportsServiceDiagnosticsTest {
    @Test
    void distinguishesModelAndPlanErrorsWithoutLoggingSensitiveText(CapturedOutput output) {
        var service = new ReportsService();
        var modelError = service.chat("synthetic-prompt-marker", new ReportPlanner(p -> {
            throw new IllegalStateException("synthetic-error-marker");
        }));
        assertEquals("FAILED", modelError.status());
        assertTrue(modelError.message().contains("Ollama"));
        assertTrue(modelError.reports().isEmpty());

        var planError = service.chat("synthetic-prompt-marker", new ReportPlanner(p -> "synthetic-output-marker"));
        assertEquals("FAILED", planError.status());
        assertTrue(planError.message().contains("plano inválido"));
        assertTrue(planError.reports().isEmpty());
        assertTrue(output.getAll().contains("stage=MODEL"));
        assertTrue(output.getAll().contains("stage=PLAN"));
        assertFalse(output.getAll().contains("synthetic-prompt-marker"));
        assertFalse(output.getAll().contains("synthetic-error-marker"));
        assertFalse(output.getAll().contains("synthetic-output-marker"));

        var successful = service.chat("matrículas", new ReportPlanner(p ->
                "{\"status\":\"REPORT\",\"reports\":[{\"query\":{\"metric\":\"ENROLLMENTS\",\"groupBy\":\"YEAR\"}}]}"));
        assertEquals("SUCCEEDED", successful.status());
        assertEquals(1, successful.reports().size());
        assertTrue(output.getAll().contains("reports=1, elapsedMs="));
    }
}
