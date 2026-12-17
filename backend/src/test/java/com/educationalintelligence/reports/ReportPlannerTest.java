package com.educationalintelligence.reports;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReportPlannerTest {
    @Test
    void parsesAndExecutesValidatedPlan() {
        var planner = new ReportPlanner(p -> """
                {"status":"REPORT","query":{"metric":"ENROLLMENTS","groupBy":"YEAR","year":null,"course":null,"organization":null}}
                """);
        var result = new ReportsService().chat("matrículas por ano", planner);
        assertEquals("SUCCEEDED", result.status());
        assertEquals(54.0, result.report().rows().getFirst().value());
    }

    @Test
    void clarifiesWithoutInventingData() {
        var result = new ReportsService().chat("notas de alunos", new ReportPlanner(p -> """
                {"status":"CLARIFY","query":null}
                """));
        assertEquals("NEEDS_CLARIFICATION", result.status());
        assertNull(result.report());
    }

    @Test
    void rejectsMalformedOrUnauthorizedPlan() {
        var service = new ReportsService();
        for (String bad : new String[] {"SELECT * FROM mdl_user", 
                "{\"status\":\"REPORT\",\"query\":null}",
                "{\"status\":\"CLARIFY\",\"query\":null,\"sql\":\"DROP TABLE x\"}",
                "{\"status\":\"CLARIFY\",\"query\":null} {}",
                "{\"status\":\"REPORT\",\"query\":{\"metric\":\"ENROLLMENTS\",\"groupBy\":\"YEAR\",\"year\":2020}}"}) {
            var result = service.chat("teste", new ReportPlanner(p -> bad));
            assertEquals("FAILED", result.status(), bad);
            assertNull(result.report());
        }
    }
}
