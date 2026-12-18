package com.educationalintelligence.moodle;

import com.educationalintelligence.harness.AgentTool;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class MoodleQueryTool implements AgentTool<MoodleQuery, MoodleQueryResult> {
    private final MoodleDataSource source;
    public MoodleQueryTool() { this(MoodleDataSource.fixture()); }
    MoodleQueryTool(MoodleDataSource source) { this.source = source; }

    @Override public String id() { return "query-moodle"; }
    @Override public Class<MoodleQuery> inputType() { return MoodleQuery.class; }
    @Override public Class<MoodleQueryResult> outputType() { return MoodleQueryResult.class; }

    @Override
    public MoodleQueryResult execute(MoodleQuery query) {
        var compiled = new MoodleQueryCompiler(source.prefix()).compile(query);
        try (var connection = source.open()) {
            var catalog = new MoodleSchemaExplorer().inspect(connection, source.prefix(), source.source());
            try (var statement = connection.prepareStatement(compiled.sql())) {
                statement.setQueryTimeout(3);
                statement.setMaxRows(query.limit() + 1);
                for (int i = 0; i < compiled.parameters().size(); i++) {
                    statement.setObject(i + 1, compiled.parameters().get(i));
                }
                List<MoodleQueryResult.Row> rows = new ArrayList<>();
                boolean truncated = false;
                try (var result = statement.executeQuery()) {
                    while (result.next()) {
                        if (rows.size() == query.limit()) { truncated = true; break; }
                        List<String> groups = new ArrayList<>();
                        for (int i = 0; i < query.groups().size(); i++) groups.add(result.getString("g" + i));
                        Long denominator = query.measure().operation() == MoodleQuery.Operation.COMPLETION_RATE
                                ? result.getLong("denominator") : null;
                        rows.add(new MoodleQueryResult.Row(groups, result.getLong("metric_value"), denominator));
                    }
                }
                return new MoodleQueryResult(query, catalog.source(), rows, truncated);
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Moodle query unavailable");
        }
    }
}
