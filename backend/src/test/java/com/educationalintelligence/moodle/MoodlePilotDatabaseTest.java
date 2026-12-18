package com.educationalintelligence.moodle;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MoodlePilotDatabaseTest {
    @Test void rejectsUnsafeConnectionConfiguration() {
        assertThrows(IllegalArgumentException.class, () -> new MoodlePilotDatabase("moodle?allowMultiQueries=true", "reader", "pw", "mdl_", 3306, "REQUIRED"));
        assertThrows(IllegalArgumentException.class, () -> new MoodlePilotDatabase("moodle", "root", "pw", "mdl_", 3306, "REQUIRED"));
        assertThrows(IllegalArgumentException.class, () -> new MoodlePilotDatabase("moodle", "reader", "pw", "evil`", 3306, "REQUIRED"));
        assertThrows(IllegalArgumentException.class, () -> new MoodlePilotDatabase("moodle", "reader", "pw", "mdl_", 3306, "PREFERRED"));
    }
    @Test void allowsConfiguredPrefixWithoutExposingCredentials() {
        var source = new MoodlePilotDatabase("moodle_test", "reports_reader", "example", "edu_", 3306, "REQUIRED");
        assertEquals("edu_", source.prefix());
        assertEquals("edu_course", MoodleSchema.physical(MoodleSchema.Table.COURSE, source.prefix()));
        assertFalse(source.toString().contains("example"));
    }
}
