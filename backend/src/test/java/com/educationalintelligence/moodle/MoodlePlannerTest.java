package com.educationalintelligence.moodle;

import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static com.educationalintelligence.moodle.MoodleSchema.*;

class MoodlePlannerTest {
    private MoodleSchemaExplorer.Catalog catalog() {
        return new MoodleSchemaExplorer.Catalog("synthetic", Arrays.stream(Table.values()).map(table ->
                new MoodleSchemaExplorer.Entity(table, physical(table), table.description,
                        fields(table).stream().map(f -> new MoodleSchemaExplorer.Column(f, f.column, f.kind, f.groupAndFilter)).toList())).toList(),
                RELATIONS);
    }

    @Test
    void givesModelOnlyApprovedCatalogAndValidatesPlan() {
        var planner = new MoodleQueryPlanner(prompt -> {
            assertTrue(prompt.contains("ENROLMENT_CREATED@"));
            assertTrue(prompt.contains("ENROLMENT_USER*"));
            assertTrue(prompt.contains("ENROLMENT->ENROL"));
            assertFalse(prompt.contains("password"));
            return """
                    {"status":"REPORT","query":{"root":"ENROLMENT","measure":{"operation":"COUNT_ROWS"},"groups":[{"field":"ENROLMENT_CREATED","grain":"YEAR"}]}}
                    """;
        });
        assertEquals(Table.ENROLMENT, planner.plan("matrículas por ano", catalog()).query().root());
    }

    @Test
    void rejectsRawSqlUnknownFieldsIdentityDimensionsAndReverseJoins() {
        for (String invalid : List.of(
                "SELECT * FROM mdl_user",
                "{\"status\":\"REPORT\",\"query\":{\"root\":\"USER\",\"measure\":{\"operation\":\"COUNT_ROWS\"},\"sql\":\"SELECT password\"}}",
                "{\"status\":\"REPORT\",\"query\":{\"root\":\"USER\",\"measure\":{\"operation\":\"COUNT_ROWS\"},\"groups\":[{\"field\":\"USER_ID\"}]}}",
                "{\"status\":\"REPORT\",\"query\":{\"root\":\"COURSE\",\"measure\":{\"operation\":\"COUNT_ROWS\"},\"groups\":[{\"field\":\"ENROLMENT_STATUS\"}]}}",
                "{\"status\":0,\"query\":null}")) {
            assertThrows(IllegalArgumentException.class, () -> new MoodleQueryPlanner(p -> invalid).plan("test", catalog()));
        }
        assertEquals(MoodleQueryPlanner.Status.CLARIFY, new MoodleQueryPlanner(p ->
                "{\"status\":\"CLARIFY\",\"query\":null}").plan("notas", catalog()).status());
    }
}
