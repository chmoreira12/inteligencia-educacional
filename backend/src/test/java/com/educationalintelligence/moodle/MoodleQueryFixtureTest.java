package com.educationalintelligence.moodle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import java.util.List;

import static com.educationalintelligence.moodle.MoodleSchema.*;
import static com.educationalintelligence.moodle.MoodleQuery.*;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "RUN_MYSQL_FIXTURE_TEST", matches = "true")
class MoodleQueryFixtureTest {
    private final MoodleQueryTool tool = new MoodleQueryTool();

    @Test
    void countsEnrolmentRecordsAndDistinctParticipantsSeparately() {
        var rows = tool.execute(new MoodleQuery(Table.ENROLMENT, new Measure(Operation.COUNT_ROWS, null),
                List.of(new Group(Field.ENROLMENT_CREATED, Grain.YEAR)), null, 50));
        assertEquals(List.of(new MoodleQueryResult.Row(List.of("2024"), 3),
                new MoodleQueryResult.Row(List.of("2025"), 2), new MoodleQueryResult.Row(List.of("2026"), 2)), rows.rows());
        var users = tool.execute(new MoodleQuery(Table.ENROLMENT, new Measure(Operation.COUNT_DISTINCT, Field.ENROLMENT_USER),
                List.of(new Group(Field.COURSE_NAME, Grain.RAW)), null, 50));
        assertEquals(List.of(new MoodleQueryResult.Row(List.of("Curso Alfa"), 2),
                new MoodleQueryResult.Row(List.of("Curso Beta"), 2), new MoodleQueryResult.Row(List.of("Curso Gama"), 2)), users.rows());
    }

    @Test
    void groupsCompletedRecordsByCategoryAndReportsTruncation() {
        var result = tool.execute(new MoodleQuery(Table.COMPLETION, new Measure(Operation.COUNT_ROWS, null),
                List.of(new Group(Field.CATEGORY_NAME, Grain.RAW)),
                List.of(new Filter(Field.COMPLETION_COMPLETED, Grain.RAW, Operator.GT, "0")), 50));
        assertEquals(List.of(new MoodleQueryResult.Row(List.of("Categoria Alfa"), 3)), result.rows());
        assertFalse(result.truncated());
        var limited = tool.execute(new MoodleQuery(Table.COURSE, new Measure(Operation.COUNT_ROWS, null),
                List.of(new Group(Field.COURSE_NAME, Grain.RAW)), null, 1));
        assertEquals(1, limited.rows().size());
        assertTrue(limited.truncated());
    }

    @Test
    void calculatesCompletionRateOnlyForTrackedCourseParticipantRecords() {
        var rate = tool.execute(new MoodleQuery(Table.COMPLETION, new Measure(Operation.COMPLETION_RATE, null),
                List.of(new Group(Field.COURSE_NAME, Grain.RAW)), null, 50));
        assertEquals(List.of(new MoodleQueryResult.Row(List.of("Curso Alfa"), 1, 2L),
                new MoodleQueryResult.Row(List.of("Curso Beta"), 2, 2L),
                new MoodleQueryResult.Row(List.of("Curso Gama"), 0, 1L)), rate.rows());
        assertThrows(IllegalArgumentException.class, () -> new MoodleQuery(Table.ENROLMENT,
                new Measure(Operation.COMPLETION_RATE, null), null, null, 50));
        assertThrows(IllegalArgumentException.class, () -> new MoodleQuery(Table.COMPLETION,
                new Measure(Operation.COMPLETION_RATE, null), null,
                List.of(new Filter(Field.COMPLETION_COMPLETED, Grain.RAW, Operator.GT, "0")), 50));
    }

    @Test
    void handlesUntrustedTextAsAValueAndNullDatesAsUnknown() {
        var result = tool.execute(new MoodleQuery(Table.COURSE, new Measure(Operation.COUNT_ROWS, null),
                null, List.of(new Filter(Field.COURSE_NAME, Grain.RAW, Operator.EQ, "Curso Alfa' OR 1=1 --")), 50));
        assertEquals(0, result.rows().getFirst().value());
        var dates = tool.execute(new MoodleQuery(Table.COMPLETION, new Measure(Operation.COUNT_ROWS, null),
                List.of(new Group(Field.COMPLETION_COMPLETED, Grain.YEAR)), null, 50));
        assertNull(dates.rows().getFirst().groups().getFirst());
        assertEquals(2, dates.rows().getFirst().value());
    }
}
