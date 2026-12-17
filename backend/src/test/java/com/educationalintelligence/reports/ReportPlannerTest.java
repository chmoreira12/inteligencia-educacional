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
    void executesMultipleQueriesInOrderWithIndependentCharts() {
        var result = new ReportsService().chat("Matrículas por ano e taxa de conclusão por curso", new ReportPlanner(p -> """
                {"status":"REPORT","reports":[
                  {"query":{"metric":"ENROLLMENTS","groupBy":"YEAR"},"chart":"LINE"},
                  {"query":{"metric":"COMPLETION_RATE","groupBy":"COURSE"},"chart":"PIE"}
                ]}
                """));
        assertEquals("SUCCEEDED", result.status());
        assertEquals(2, result.reports().size());
        assertEquals(result.report(), result.reports().getFirst().report());
        assertEquals(54.0, result.reports().getFirst().report().rows().getFirst().value());
        assertEquals(ReportPlanner.ChartKind.LINE, result.reports().getFirst().chart());
        assertEquals(71.43, result.reports().getLast().report().rows().getFirst().value());
        assertEquals(ReportPlanner.ChartKind.BAR, result.reports().getLast().chart());
    }

    @Test
    void rejectsEntireBatchIfAnyItemIsInvalidOrBudgetExceeded() {
        String valid = """
                {"query":{"metric":"ENROLLMENTS","groupBy":"YEAR"},"chart":"BAR"}""";
        String invalid = """
                {"query":{"metric":"ENROLLMENTS","groupBy":"COURSE","year":1900}}""";
        var service = new ReportsService();
        for (String bad : new String[] {
                "{\"status\":\"REPORT\",\"reports\":[" + valid + "," + invalid + "]}",
                "{\"status\":\"REPORT\",\"reports\":[" + String.join(",", java.util.Collections.nCopies(5, valid)) + "]}",
                "{\"status\":\"REPORT\",\"reports\":[]}",
                "{\"status\":\"REPORT\",\"reports\":[null]}",
                "{\"status\":\"CLARIFY\",\"reports\":[" + valid + "]}",
                "{\"status\":\"REPORT\",\"query\":{\"metric\":\"ENROLLMENTS\",\"groupBy\":\"YEAR\"},\"reports\":[" + valid + "]}"
        }) {
            var response = service.chat("teste", new ReportPlanner(p -> bad));
            assertEquals("FAILED", response.status());
            assertNull(response.report());
            assertTrue(response.reports().isEmpty());
        }
        var max = service.chat("teste", new ReportPlanner(p -> "{\"status\":\"REPORT\",\"reports\":[" + String.join(",", java.util.Collections.nCopies(4, valid)) + "]}"));
        assertEquals("SUCCEEDED", max.status());
        assertEquals(4, max.reports().size());
        var clarification = service.chat("teste", new ReportPlanner(p -> "{\"status\":\"CLARIFY\",\"reports\":[]}"));
        assertEquals("NEEDS_CLARIFICATION", clarification.status());
        assertTrue(clarification.reports().isEmpty());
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
