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
    void passesPreviousValidatedQueryAndPromptForRefinement() {
        var previous = new com.educationalintelligence.analytics.ReportQuery(
                com.educationalintelligence.analytics.ReportQuery.Metric.ENROLLMENTS,
                com.educationalintelligence.analytics.ReportQuery.Dimension.YEAR, null, "Curso Alfa", null);
        var context = new ReportPlanner.Context(previous, "matrículas por ano do Curso Alfa", ReportPlanner.ChartKind.BAR);
        var planner = new ReportPlanner(p -> {
            assertTrue(p.contains("Curso Alfa"));
            assertTrue(p.contains("previousQuery"));
            assertTrue(p.contains("matrículas por ano do Curso Alfa"));
            assertTrue(p.contains("Agora por unidade"));
            return """
                    {"status":"REPORT","query":{"metric":"ENROLLMENTS","groupBy":"ORGANIZATION","year":null,"course":"Curso Alfa","organization":null},"chart":"LINE"}
                    """;
        });
        var result = new ReportsService().chat("Agora por unidade", context, planner);
        assertEquals("SUCCEEDED", result.status());
        assertEquals("Curso Alfa", result.report().query().course());
        assertEquals(ReportPlanner.ChartKind.LINE, result.chart());
    }

    @Test
    void rejectsOverlongContextAndFallsBackFromPieForRates() {
        assertThrows(IllegalArgumentException.class, () -> new ReportPlanner.Context(null, "a".repeat(1001), null));
        var response = new ReportsService().chat("taxa", new ReportPlanner(p -> """
                {"status":"REPORT","query":{"metric":"COMPLETION_RATE","groupBy":"YEAR"},"chart":"PIE"}
                """));
        assertEquals(ReportPlanner.ChartKind.BAR, response.chart());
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
