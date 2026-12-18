package com.educationalintelligence.moodle;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

import static com.educationalintelligence.moodle.MoodleSchema.*;

/** Exposes only approved columns that physically exist. Extra columns are never returned. */
public final class MoodleSchemaExplorer {
    public record Column(Field field, String column, Kind kind, boolean groupAndFilter) {}
    public record Entity(Table table, String physicalTable, String description, List<Column> columns) {
        public Entity { columns = List.copyOf(columns); }
    }
    public record Catalog(String source, List<Entity> entities, List<Relation> relations) {
        public Catalog { entities = List.copyOf(entities); relations = List.copyOf(relations); }
    }

    public Catalog inspect(Connection connection) throws SQLException {
        return inspect(connection, "mdl_", MoodleDataSource.fixture().source());
    }

    Catalog inspect(Connection connection, String prefix, String source) throws SQLException {
        List<Entity> entities = new ArrayList<>();
        try (var statement = connection.prepareStatement("""
                SELECT TABLE_NAME, COLUMN_NAME, DATA_TYPE
                FROM INFORMATION_SCHEMA.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ?
                """)) {
            statement.setQueryTimeout(3);
            statement.setMaxRows(500);
            for (Table table : Table.values()) {
                String physical = physical(table, prefix);
                statement.setString(1, physical);
                Map<String, String> actual = new HashMap<>();
                try (var rows = statement.executeQuery()) {
                    while (rows.next()) {
                        if (physical.equals(rows.getString(1))) actual.put(rows.getString(2), rows.getString(3));
                    }
                }
                List<Column> approved = new ArrayList<>();
                for (Field field : fields(table)) {
                    String type = actual.get(field.column);
                    if (!compatible(field.kind, type)) throw new SQLException("Approved schema incompatible");
                    approved.add(new Column(field, field.column, field.kind, field.groupAndFilter));
                }
                entities.add(new Entity(table, physical, table.description, approved));
            }
        }
        return new Catalog(source, entities, RELATIONS);
    }

    private static boolean compatible(Kind kind, String type) {
        if (type == null) return false;
        return kind == Kind.TEXT ? Set.of("varchar", "char").contains(type)
                : Set.of("bigint", "int", "smallint", "tinyint", "mediumint").contains(type);
    }
}
