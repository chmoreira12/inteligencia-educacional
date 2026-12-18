package com.educationalintelligence.moodle;

import java.util.List;
import java.util.Objects;

import static com.educationalintelligence.moodle.MoodleSchema.*;

/** A structured aggregate request; never contains executable SQL or identifiers supplied as strings. */
public record MoodleQuery(Table root, Measure measure, List<Group> groups, List<Filter> filters, Integer limit) {
    public enum Operation { COUNT_ROWS, COUNT_DISTINCT, COMPLETION_RATE }
    public enum Grain { RAW, YEAR }
    public enum Operator { EQ, GT, GTE, LT, LTE, IS_NULL, IS_NOT_NULL }

    public record Measure(Operation operation, Field field) {
        public Measure {
            Objects.requireNonNull(operation);
            if ((operation == Operation.COUNT_DISTINCT) != (field != null)) {
                throw new IllegalArgumentException("Invalid measure");
            }
        }
    }
    public record Group(Field field, Grain grain) {
        public Group {
            Objects.requireNonNull(field);
            grain = grain == null ? Grain.RAW : grain;
            if (!field.groupAndFilter || (grain == Grain.YEAR) != (field.kind == Kind.EPOCH)) {
                throw new IllegalArgumentException("Invalid group");
            }
        }
    }
    public record Filter(Field field, Grain grain, Operator operator, String value) {
        public Filter {
            Objects.requireNonNull(field);
            Objects.requireNonNull(operator);
            grain = grain == null ? Grain.RAW : grain;
            if (!field.groupAndFilter || (grain == Grain.YEAR && field.kind != Kind.EPOCH)) {
                throw new IllegalArgumentException("Invalid filter field");
            }
            boolean noValue = operator == Operator.IS_NULL || operator == Operator.IS_NOT_NULL;
            if (noValue != (value == null) || (value != null && value.length() > 254)) {
                throw new IllegalArgumentException("Invalid filter value");
            }
            if (!noValue && field.kind == Kind.TEXT && operator != Operator.EQ) {
                throw new IllegalArgumentException("Text filters support equality only");
            }
        }
    }
    public MoodleQuery {
        Objects.requireNonNull(root);
        Objects.requireNonNull(measure);
        groups = groups == null ? List.of() : List.copyOf(groups);
        filters = filters == null ? List.of() : List.copyOf(filters);
        limit = limit == null ? 50 : limit;
        if (measure.operation() == Operation.COMPLETION_RATE &&
                (root != Table.COMPLETION
                    || groups.stream().anyMatch(g -> g.field() == Field.COMPLETION_COMPLETED)
                    || filters.stream().anyMatch(f -> f.field() == Field.COMPLETION_COMPLETED))) {
            throw new IllegalArgumentException("Completion record rate requires an unbiased cohort");
        }
        if (groups.size() > 2 || groups.stream().distinct().count() != groups.size()
                || filters.size() > 6 || limit < 1 || limit > 100) {
            throw new IllegalArgumentException("Query budget exceeded");
        }
    }
}
