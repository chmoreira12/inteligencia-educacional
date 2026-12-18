package com.educationalintelligence.moodle;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Intentionally limited to the local synthetic database. No remote URL override. */
final class MoodleFixtureDatabase {
    private MoodleFixtureDatabase() {}

    static Connection open() throws SQLException {
        Properties properties = new Properties();
        properties.setProperty("user", "fixture_reader");
        properties.setProperty("password", "fixture-reader-only");
        properties.setProperty("sslMode", "DISABLED"); // loopback synthetic fixture only
        properties.setProperty("allowPublicKeyRetrieval", "true");
        properties.setProperty("allowMultiQueries", "false");
        properties.setProperty("connectTimeout", "3000");
        properties.setProperty("socketTimeout", "5000");
        var connection = DriverManager.getConnection("jdbc:mysql://127.0.0.1:3307/moodle_fixture", properties);
        try {
            connection.setReadOnly(true);
            return connection;
        } catch (SQLException ex) {
            connection.close();
            throw ex;
        }
    }
}
