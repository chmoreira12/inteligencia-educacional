package com.educationalintelligence.moodle;

import com.educationalintelligence.harness.AgentTool;
import java.sql.SQLException;

public final class MoodleCatalogTool implements AgentTool<MoodleCatalogTool.Request, MoodleSchemaExplorer.Catalog> {
    public record Request() {}
    private final MoodleDataSource source;
    public MoodleCatalogTool() { this(MoodleDataSource.fixture()); }
    MoodleCatalogTool(MoodleDataSource source) { this.source = source; }

    @Override public String id() { return "inspect-moodle"; }
    @Override public Class<Request> inputType() { return Request.class; }
    @Override public Class<MoodleSchemaExplorer.Catalog> outputType() { return MoodleSchemaExplorer.Catalog.class; }
    @Override public MoodleSchemaExplorer.Catalog execute(Request request) {
        try (var connection = source.open()) {
            return new MoodleSchemaExplorer().inspect(connection, source.prefix(), source.source());
        } catch (SQLException ex) {
            throw new IllegalStateException("Moodle catalog unavailable");
        }
    }
}
