package com.educationalintelligence.moodle;

import java.util.*;

import static com.educationalintelligence.moodle.MoodleSchema.*;
import static com.educationalintelligence.moodle.MoodleQuery.*;

/** Only emits SELECTs assembled from the trusted schema policy and bound values. */
final class MoodleQueryCompiler {
    record Compiled(String sql, List<Object> parameters) {
        Compiled { parameters = List.copyOf(parameters); }
    }

    private final String prefix;
    MoodleQueryCompiler() { this("mdl_"); }
    MoodleQueryCompiler(String prefix) { this.prefix = validatePrefix(prefix); }

    Compiled compile(MoodleQuery query) {
        Objects.requireNonNull(query);
        var referenced = EnumSet.of(query.root());
        if (query.measure().field() != null) referenced.add(query.measure().field().table);
        query.groups().forEach(group -> referenced.add(group.field().table));
        query.filters().forEach(filter -> referenced.add(filter.field().table));

        var parent = new EnumMap<Table, Relation>(Table.class);
        var visited = EnumSet.of(query.root());
        var ordered = new ArrayList<Relation>();
        var queue = new ArrayDeque<Table>();
        queue.add(query.root());
        while (!queue.isEmpty()) {
            Table table = queue.remove();
            for (Relation relation : RELATIONS) {
                if (relation.source() == table && visited.add(relation.target())) {
                    parent.put(relation.target(), relation);
                    ordered.add(relation);
                    queue.add(relation.target());
                }
            }
        }
        var needed = EnumSet.of(query.root());
        for (Table table : referenced) {
            if (!visited.contains(table)) throw new IllegalArgumentException("Unreachable related table");
            for (Table cursor = table; cursor != query.root(); cursor = parent.get(cursor).source()) {
                needed.add(cursor);
            }
        }

        List<String> selections = new ArrayList<>();
        List<String> aliases = new ArrayList<>();
        for (int i = 0; i < query.groups().size(); i++) {
            var group = query.groups().get(i);
            String alias = "g" + i;
            selections.add(expression(group.field(), group.grain()) + " AS " + alias);
            aliases.add(alias);
        }
        String aggregate = switch (query.measure().operation()) {
            case COUNT_ROWS -> "COUNT(*)";
            case COUNT_DISTINCT -> "COUNT(DISTINCT " + query.measure().field().sql() + ")";
            case COMPLETION_RATE -> "COALESCE(SUM(CASE WHEN " + Field.COMPLETION_COMPLETED.sql() + " > 0 THEN 1 ELSE 0 END), 0)";
        };
        selections.add(aggregate + " AS metric_value");
        if (query.measure().operation() == Operation.COMPLETION_RATE) {
            selections.add("COUNT(*) AS denominator");
        }
        StringBuilder sql = new StringBuilder("SELECT /*+ MAX_EXECUTION_TIME(3000) */ ")
                .append(String.join(", ", selections)).append(" FROM ").append(tableSql(query.root()));
        for (Relation relation : ordered) {
            if (needed.contains(relation.target())) {
                sql.append(" LEFT JOIN ").append(tableSql(relation.target())).append(" ON ")
                        .append(relation.from().sql()).append(" = ").append(relation.to().sql());
            }
        }
        List<Object> parameters = new ArrayList<>();
        List<String> predicates = new ArrayList<>();
        for (Filter filter : query.filters()) {
            String expr = expression(filter.field(), filter.grain());
            String operator = switch (filter.operator()) {
                case EQ -> " = ?";
                case GT -> " > ?";
                case GTE -> " >= ?";
                case LT -> " < ?";
                case LTE -> " <= ?";
                case IS_NULL -> " IS NULL";
                case IS_NOT_NULL -> " IS NOT NULL";
            };
            predicates.add(expr + operator);
            if (filter.value() != null) parameters.add(bindValue(filter));
        }
        if (!predicates.isEmpty()) sql.append(" WHERE ").append(String.join(" AND ", predicates));
        if (!aliases.isEmpty()) {
            sql.append(" GROUP BY ").append(String.join(", ", aliases))
                    .append(" ORDER BY ").append(String.join(", ", aliases));
        }
        sql.append(" LIMIT ?");
        parameters.add(query.limit() + 1);
        return new Compiled(sql.toString(), parameters);
    }

    private String tableSql(Table table) {
        return "`" + physical(table, prefix) + "` " + table.alias;
    }
    private static String expression(Field field, Grain grain) {
        if (grain == Grain.RAW) return field.sql();
        // Moodle timestamps are epoch seconds. Zero/NULL are not interpreted as calendar year 1970.
        // TIMESTAMPADD over a fixed datetime is independent of session timezone.
        return "CASE WHEN " + field.sql() + " > 0 THEN YEAR(TIMESTAMPADD(SECOND, "
                + field.sql() + ", '1970-01-01 00:00:00')) ELSE NULL END";
    }
    private static Object bindValue(Filter filter) {
        if (filter.field().kind == Kind.TEXT) return filter.value();
        try {
            long number = Long.parseLong(filter.value());
            if (number < 0 || (filter.grain() == Grain.YEAR && (number < 1970 || number > 9999))) {
                throw new IllegalArgumentException("Invalid numeric filter");
            }
            return number;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid numeric filter");
        }
    }
}
