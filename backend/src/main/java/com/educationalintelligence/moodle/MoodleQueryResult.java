package com.educationalintelligence.moodle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public record MoodleQueryResult(MoodleQuery query, String source, List<Row> rows, boolean truncated) {
    public MoodleQueryResult { rows = List.copyOf(rows); }
    public record Row(List<String> groups, long value) {
        // NULL is meaningful (unknown date/relationship), so preserve it.
        public Row { groups = Collections.unmodifiableList(new ArrayList<>(groups)); }
    }
}
