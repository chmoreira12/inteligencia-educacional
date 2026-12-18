package com.educationalintelligence.moodle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "RUN_MYSQL_FIXTURE_TEST", matches = "true")
class MoodleSchemaFixtureTest {
    @Test
    void discoversCoreColumnsAndDatabaseDeniesSensitiveColumnsAndWrites() throws Exception {
        try (var connection = MoodleFixtureDatabase.open()) {
            var catalog = new MoodleSchemaExplorer().inspect(connection);
            assertEquals(6, catalog.entities().size());
            assertEquals(6, catalog.relations().size());
            assertTrue(catalog.entities().stream().anyMatch(e -> e.physicalTable().equals("mdl_user_enrolments")));
            assertTrue(catalog.entities().stream().flatMap(e -> e.columns().stream())
                    .noneMatch(c -> c.column().equals("password") || c.column().equals("username")));
            assertTrue(connection.isReadOnly());
            try (var statement = connection.createStatement()) {
                assertThrows(SQLException.class, () -> statement.executeQuery("SELECT password FROM mdl_user"));
                assertThrows(SQLException.class, () -> statement.executeQuery("SELECT password FROM mdl_enrol"));
                // Disable the connection hint: database role must still deny writes independently.
                connection.setReadOnly(false);
                assertThrows(SQLException.class, () -> statement.executeUpdate("UPDATE mdl_course SET visible=0 WHERE id=2"));
            }
        }
    }
}
