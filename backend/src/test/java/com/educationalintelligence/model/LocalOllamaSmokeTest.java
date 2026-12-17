package com.educationalintelligence.model;

import com.educationalintelligence.analytics.ReportData;
import com.educationalintelligence.analytics.ReportQuery;
import com.educationalintelligence.reports.ReportPlanner;
import com.educationalintelligence.reports.ReportsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "RUN_LOCAL_AI_TEST", matches = "true")
@ActiveProfiles("local-ai")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class LocalOllamaSmokeTest {
    @Autowired
    ModelPort model;

    @Test
    void localModelProducesValidReportFromSyntheticData() {
        var result = new ReportsService().chat("Compare as matrículas por ano", new ReportPlanner(model));

        assertEquals("SUCCEEDED", result.status());
        assertNotNull(result.report());
        assertEquals(1, result.reports().size());
        assertEquals(new ReportQuery(ReportQuery.Metric.ENROLLMENTS, ReportQuery.Dimension.YEAR,
                null, null, null), result.report().query());
        assertEquals(List.of("2024", "2025", "2026"),
                result.report().rows().stream().map(ReportData.Row::label).toList());
        assertEquals(List.of(54.0, 72.0, 90.0),
                result.report().rows().stream().map(ReportData.Row::value).toList());
    }

    @Test
    void localModelPlansTwoDistinctReportsAndRefinesOne() {
        var service = new ReportsService();
        var planner = new ReportPlanner(model);
        var response = service.chat("Mostre matrículas por ano e taxa de conclusão por curso.", planner);
        assertEquals("SUCCEEDED", response.status(), response.message());
        assertEquals(2, response.reports().size());
        var first = response.reports().getFirst();
        var second = response.reports().getLast();
        assertEquals(new ReportQuery(ReportQuery.Metric.ENROLLMENTS, ReportQuery.Dimension.YEAR,
                null, null, null), first.report().query());
        assertEquals(List.of(54.0, 72.0, 90.0), first.report().rows().stream().map(ReportData.Row::value).toList());
        assertEquals(new ReportQuery(ReportQuery.Metric.COMPLETION_RATE, ReportQuery.Dimension.COURSE,
                null, null, null), second.report().query());
        assertEquals(List.of(71.43, 75.0, 77.78), second.report().rows().stream().map(ReportData.Row::value).toList());

        var context = new ReportPlanner.Context(first.report().query(), "Matrículas por ano", first.chart());
        var refined = service.chat("Agora por curso em 2025", context, planner);
        assertEquals("SUCCEEDED", refined.status(), refined.message());
        assertEquals(1, refined.reports().size());
        assertEquals(new ReportQuery(ReportQuery.Metric.ENROLLMENTS, ReportQuery.Dimension.COURSE,
                2025, null, null), refined.report().query());
        assertEquals(List.of(21.0, 24.0, 27.0), refined.report().rows().stream().map(ReportData.Row::value).toList());
    }

    @Test
    void localModelClarifiesUnsupportedMetric() {
        var result = new ReportsService().chat("Quais são as notas individuais dos alunos?", new ReportPlanner(model));
        assertEquals("NEEDS_CLARIFICATION", result.status(), result.message());
        assertTrue(result.reports().isEmpty());
    }
}
