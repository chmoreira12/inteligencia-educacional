package com.educationalintelligence.moodle;

import java.sql.Connection;
import java.sql.SQLException;

interface MoodleDataSource {
    Connection open() throws SQLException;
    String prefix();
    String source();

    static MoodleDataSource fixture() {
        return new MoodleDataSource() {
            public Connection open() throws SQLException { return MoodleFixtureDatabase.open(); }
            public String prefix() { return "mdl_"; }
            public String source() { return "Fixture MySQL — subconjunto sintético do esquema Moodle 4.5"; }
        };
    }
}
