package com.educationalintelligence.moodle;

import org.junit.jupiter.api.Test;
import java.util.List;

import static com.educationalintelligence.moodle.MoodleQuery.*;
import static com.educationalintelligence.moodle.MoodleSchema.*;
import static org.junit.jupiter.api.Assertions.*;

class MoodleQueryCompilerTest {
    private final MoodleQueryCompiler compiler = new MoodleQueryCompiler();

    @Test
    void compilesOnlyNeededManyToOneJoinsAndBindsUntrustedText() {
        String attack = "Curso Alfa' OR 1=1 --";
        var query = new MoodleQuery(Table.ENROLMENT, new Measure(Operation.COUNT_ROWS, null),
                List.of(new Group(Field.CATEGORY_NAME, Grain.RAW)),
                List.of(new Filter(Field.COURSE_NAME, Grain.RAW, Operator.EQ, attack)), 10);
        var compiled = compiler.compile(query);
        assertTrue(compiled.sql().contains("LEFT JOIN `mdl_enrol`"));
        assertTrue(compiled.sql().contains("LEFT JOIN `mdl_course`"));
        assertTrue(compiled.sql().contains("LEFT JOIN `mdl_course_categories`"));
        assertFalse(compiled.sql().contains("LEFT JOIN `mdl_user`"));
        assertFalse(compiled.sql().contains(attack));
        assertEquals(List.of(attack, 11), compiled.parameters());
    }

    @Test
    void rejectsReverseJoinsAndPersonIdentifiersAsDimensionsOrFilters() {
        var measure = new Measure(Operation.COUNT_ROWS, null);
        assertThrows(IllegalArgumentException.class, () -> compiler.compile(new MoodleQuery(Table.COURSE,
                measure, List.of(new Group(Field.ENROLMENT_STATUS, Grain.RAW)), null, 10)));
        assertThrows(IllegalArgumentException.class, () -> new Group(Field.USER_ID, Grain.RAW));
        assertThrows(IllegalArgumentException.class, () -> new Filter(Field.ENROLMENT_USER, Grain.RAW, Operator.EQ, "101"));
        assertThrows(IllegalArgumentException.class, () -> new Group(Field.ENROLMENT_CREATED, Grain.RAW));
        assertThrows(IllegalArgumentException.class, () -> new MoodleQuery(Table.COURSE, measure, null, null, 101));
        assertThrows(IllegalArgumentException.class, () -> compiler.compile(new MoodleQuery(Table.COURSE,
                measure, null, List.of(new Filter(Field.COURSE_VISIBLE, Grain.RAW, Operator.EQ, "1 OR 1=1")), 10)));
    }
}
