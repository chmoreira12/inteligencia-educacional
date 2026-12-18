package com.educationalintelligence.moodle;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Pilot connects only to a MySQL instance on the same host. Credentials never enter model context. */
final class MoodlePilotDatabase implements MoodleDataSource {
    private final String database, user, password, prefix, sslMode;
    private final int port;

    MoodlePilotDatabase(String database, String user, String password, String prefix, int port, String sslMode) {
        if (database == null || !database.matches("[A-Za-z0-9_]{1,64}")
                || user == null || !user.matches("[A-Za-z0-9_]{1,32}") || user.equalsIgnoreCase("root")
                || password == null || password.isBlank() || port < 1 || port > 65535
                || !java.util.Set.of("REQUIRED", "VERIFY_IDENTITY", "DISABLED").contains(sslMode)) {
            throw new IllegalArgumentException("Configuração MySQL de homologação inválida");
        }
        MoodleSchema.validatePrefix(prefix);
        this.database = database;
        this.user = user;
        this.password = password;
        this.prefix = prefix;
        this.port = port;
        this.sslMode = sslMode;
    }

    @Override public String prefix() { return prefix; }
    @Override public String source() { return "Moodle — base de homologação autorizada"; }
    @Override public Connection open() throws SQLException {
        var properties = new Properties();
        properties.setProperty("user", user);
        properties.setProperty("password", password);
        properties.setProperty("sslMode", sslMode);
        // Only for explicitly approved plaintext on the local loopback interface.
        properties.setProperty("allowPublicKeyRetrieval", Boolean.toString(sslMode.equals("DISABLED")));
        properties.setProperty("allowMultiQueries", "false");
        properties.setProperty("connectTimeout", "3000");
        properties.setProperty("socketTimeout", "5000");
        properties.setProperty("paranoid", "true");
        var connection = DriverManager.getConnection("jdbc:mysql://127.0.0.1:" + port + "/" + database, properties);
        try {
            connection.setReadOnly(true);
            return connection;
        } catch (SQLException ex) {
            connection.close();
            throw ex;
        }
    }
}
