package com.educationalintelligence.analytics;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.educationalintelligence.analytics.ReportQuery.*;

class SyntheticAnalyticsTest {
    private final SyntheticAnalytics analytics = new SyntheticAnalytics();

    @Test
    void aggregatesAllYearsAndCalculatesRate() {
        var result = analytics.query(new ReportQuery(Metric.ENROLLMENTS, Dimension.YEAR, null, null, null));
        assertEquals(3, result.rows().size());
        assertEquals(54.0, result.rows().getFirst().value());
        assertEquals(90.0, result.rows().getLast().value());
        var rates = analytics.query(new ReportQuery(Metric.COMPLETION_RATE, Dimension.YEAR, null, null, null));
        assertEquals(66.67, rates.rows().getFirst().value());
        assertEquals(80.0, rates.rows().getLast().value());
    }

    @Test
    void combinesFiltersAndChangesDimension() {
        var result = analytics.query(new ReportQuery(Metric.COMPLETIONS, Dimension.COURSE, 2025, "Curso Alfa", "Unidade B"));
        assertEquals(1, result.rows().size());
        assertEquals(5.0, result.rows().getFirst().value());
        assertEquals(7, result.rows().getFirst().enrollments());
    }

    @Test
    void rejectsUnapprovedValues() {
        assertThrows(IllegalArgumentException.class, () -> new ReportQuery(Metric.ENROLLMENTS, Dimension.YEAR, 2020, null, null));
        assertThrows(IllegalArgumentException.class, () -> new ReportQuery(Metric.ENROLLMENTS, Dimension.YEAR, null, "' OR 1=1", null));
        assertThrows(NullPointerException.class, () -> new ReportQuery(null, Dimension.YEAR, null, null, null));
    }
}
