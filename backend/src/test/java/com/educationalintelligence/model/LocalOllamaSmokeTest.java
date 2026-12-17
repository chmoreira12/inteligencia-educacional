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
}
