package com.educationalintelligence.moodle;

import com.educationalintelligence.harness.AgentTool;
import java.sql.SQLException;

public final class MoodleCatalogTool implements AgentTool<MoodleCatalogTool.Request, MoodleSchemaExplorer.Catalog> {
    public record Request() {}
    @Override public String id() { return "inspect-moodle"; }
    @Override public Class<Request> inputType() { return Request.class; }
    @Override public Class<MoodleSchemaExplorer.Catalog> outputType() { return MoodleSchemaExplorer.Catalog.class; }
    @Override public MoodleSchemaExplorer.Catalog execute(Request request) {
        try (var connection = MoodleFixtureDatabase.open()) {
            return new MoodleSchemaExplorer().inspect(connection);
        } catch (SQLException ex) {
            throw new IllegalStateException("Fixture catalog unavailable");
        }
    }
}
