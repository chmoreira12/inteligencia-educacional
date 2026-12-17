package com.educationalintelligence.analytics;

import java.util.Objects;

public record ReportQuery(Metric metric, Dimension groupBy, Integer year, String course, String organization) {
    public enum Metric { ENROLLMENTS, COMPLETIONS, COMPLETION_RATE }
    public enum Dimension { YEAR, COURSE, ORGANIZATION, STATUS }

    public ReportQuery {
        Objects.requireNonNull(metric, "metric");
        Objects.requireNonNull(groupBy, "groupBy");
        if (year != null && (year < 2024 || year > 2026)) throw new IllegalArgumentException("Unsupported year");
        if (course != null && !SyntheticCatalog.COURSES.contains(course)) throw new IllegalArgumentException("Unknown course");
        if (organization != null && !SyntheticCatalog.ORGANIZATIONS.contains(organization)) throw new IllegalArgumentException("Unknown organization");
    }
}
