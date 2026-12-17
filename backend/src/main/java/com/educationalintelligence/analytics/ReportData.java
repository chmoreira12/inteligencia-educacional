package com.educationalintelligence.analytics;

import java.util.List;

public record ReportData(ReportQuery query, List<Row> rows, String unit, String source, String definition) {
    public ReportData {
        rows = List.copyOf(rows);
    }
    public record Row(String label, double value, long enrollments, long completions) {}
}
