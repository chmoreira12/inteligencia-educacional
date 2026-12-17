package com.educationalintelligence.analytics;

import java.util.*;
import static com.educationalintelligence.analytics.ReportQuery.*;

public final class SyntheticAnalytics {
    private record Enrollment(int year, String course, String organization, boolean completed) {}
    private static final String SOURCE = "Fixture sintética v1 — não contém dados do Moodle";
    private final List<Enrollment> enrollments;

    public SyntheticAnalytics() {
        List<Enrollment> seed = new ArrayList<>();
        for (int y : SyntheticCatalog.YEARS) {
            for (int c = 0; c < SyntheticCatalog.COURSES.size(); c++) {
                for (int o = 0; o < SyntheticCatalog.ORGANIZATIONS.size(); o++) {
                    int count = 4 + (y - 2024) * 2 + c + o;
                    for (int i = 0; i < count; i++) {
                        seed.add(new Enrollment(y, SyntheticCatalog.COURSES.get(c), SyntheticCatalog.ORGANIZATIONS.get(o),
                                i < count - 2));
                    }
                }
            }
        }
        enrollments = List.copyOf(seed);
    }

    public ReportData query(ReportQuery query) {
        Objects.requireNonNull(query);
        Map<String, long[]> groups = new TreeMap<>();
        for (var row : enrollments) {
            if (query.year() != null && row.year() != query.year()) continue;
            if (query.course() != null && !row.course().equals(query.course())) continue;
            if (query.organization() != null && !row.organization().equals(query.organization())) continue;
            String label = switch (query.groupBy()) {
                case YEAR -> Integer.toString(row.year());
                case COURSE -> row.course();
                case ORGANIZATION -> row.organization();
                case STATUS -> row.completed() ? "Concluída" : "Não concluída";
            };
            long[] totals = groups.computeIfAbsent(label, ignored -> new long[2]);
            totals[0]++;
            if (row.completed()) totals[1]++;
        }
        List<ReportData.Row> rows = groups.entrySet().stream().map(entry -> {
            long total = entry.getValue()[0], completed = entry.getValue()[1];
            double value = switch (query.metric()) {
                case ENROLLMENTS -> total;
                case COMPLETIONS -> completed;
                case COMPLETION_RATE -> Math.round(10000.0 * completed / total) / 100.0;
            };
            return new ReportData.Row(entry.getKey(), value, total, completed);
        }).toList();
        String definition = switch (query.metric()) {
            case ENROLLMENTS -> "Quantidade de matrículas, não alunos únicos.";
            case COMPLETIONS -> "Quantidade de matrículas concluídas.";
            case COMPLETION_RATE -> "100 × matrículas concluídas / matrículas no mesmo grupo e filtros.";
        };
        return new ReportData(query, rows, query.metric() == Metric.COMPLETION_RATE ? "%" : "matrículas", SOURCE, definition);
    }
}
