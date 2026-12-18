package com.educationalintelligence.moodle;

import java.util.Arrays;
import java.util.List;

/** Trusted policy derived from the public Moodle 4.5 schema, not from a prompt. */
public final class MoodleSchema {
    public enum Table {
        CATEGORY("course_categories", "cat", "Categorias"),
        COURSE("course", "c", "Cursos"),
        ENROL("enrol", "e", "Métodos de matrícula por curso"),
        ENROLMENT("user_enrolments", "ue", "Registros de matrícula por método, inclui participantes de diversos papéis"),
        USER("user", "u", "Contas; não equivale a alunos"),
        COMPLETION("course_completions", "cc", "Registros de conclusão por usuário e curso");

        final String suffix;
        final String alias;
        final String description;
        Table(String suffix, String alias, String description) {
            this.suffix = suffix; this.alias = alias; this.description = description;
        }
    }

    public enum Kind { NUMBER, TEXT, EPOCH, ID }
    public enum Field {
        CATEGORY_ID(Table.CATEGORY, "id", Kind.ID, true),
        CATEGORY_NAME(Table.CATEGORY, "name", Kind.TEXT, true),
        CATEGORY_PARENT(Table.CATEGORY, "parent", Kind.ID, true),
        CATEGORY_VISIBLE(Table.CATEGORY, "visible", Kind.NUMBER, true),
        COURSE_ID(Table.COURSE, "id", Kind.ID, true),
        COURSE_CATEGORY(Table.COURSE, "category", Kind.ID, true),
        COURSE_NAME(Table.COURSE, "fullname", Kind.TEXT, true),
        COURSE_SHORTNAME(Table.COURSE, "shortname", Kind.TEXT, true),
        COURSE_VISIBLE(Table.COURSE, "visible", Kind.NUMBER, true),
        COURSE_START(Table.COURSE, "startdate", Kind.EPOCH, true),
        COURSE_END(Table.COURSE, "enddate", Kind.EPOCH, true),
        ENROL_ID(Table.ENROL, "id", Kind.ID, false),
        ENROL_COURSE(Table.ENROL, "courseid", Kind.ID, true),
        ENROL_METHOD(Table.ENROL, "enrol", Kind.TEXT, true),
        ENROL_STATUS(Table.ENROL, "status", Kind.NUMBER, true),
        ENROLMENT_ID(Table.ENROLMENT, "id", Kind.ID, false),
        ENROLMENT_ENROL(Table.ENROLMENT, "enrolid", Kind.ID, false),
        ENROLMENT_USER(Table.ENROLMENT, "userid", Kind.ID, false),
        ENROLMENT_STATUS(Table.ENROLMENT, "status", Kind.NUMBER, true),
        ENROLMENT_START(Table.ENROLMENT, "timestart", Kind.EPOCH, true),
        ENROLMENT_END(Table.ENROLMENT, "timeend", Kind.EPOCH, true),
        ENROLMENT_CREATED(Table.ENROLMENT, "timecreated", Kind.EPOCH, true),
        USER_ID(Table.USER, "id", Kind.ID, false),
        USER_DELETED(Table.USER, "deleted", Kind.NUMBER, true),
        USER_SUSPENDED(Table.USER, "suspended", Kind.NUMBER, true),
        COMPLETION_ID(Table.COMPLETION, "id", Kind.ID, false),
        COMPLETION_USER(Table.COMPLETION, "userid", Kind.ID, false),
        COMPLETION_COURSE(Table.COMPLETION, "course", Kind.ID, true),
        COMPLETION_ENROLLED(Table.COMPLETION, "timeenrolled", Kind.EPOCH, true),
        COMPLETION_STARTED(Table.COMPLETION, "timestarted", Kind.EPOCH, true),
        COMPLETION_COMPLETED(Table.COMPLETION, "timecompleted", Kind.EPOCH, true);

        final Table table;
        final String column;
        final Kind kind;
        final boolean groupAndFilter;
        Field(Table table, String column, Kind kind, boolean groupAndFilter) {
            this.table = table; this.column = column; this.kind = kind;
            this.groupAndFilter = groupAndFilter;
        }
        String sql() { return table.alias + ".`" + column + "`"; }
    }

    public record Relation(Field from, Field to) {
        public Table source() { return from.table; }
        public Table target() { return to.table; }
    }

    // Only many-to-one edges. Reverse traversal is not allowed: it could multiply the base grain.
    static final List<Relation> RELATIONS = List.of(
            new Relation(Field.ENROLMENT_ENROL, Field.ENROL_ID),
            new Relation(Field.ENROLMENT_USER, Field.USER_ID),
            new Relation(Field.ENROL_COURSE, Field.COURSE_ID),
            new Relation(Field.COURSE_CATEGORY, Field.CATEGORY_ID),
            new Relation(Field.COMPLETION_COURSE, Field.COURSE_ID),
            new Relation(Field.COMPLETION_USER, Field.USER_ID)
    );
    static List<Field> fields(Table table) {
        return Arrays.stream(Field.values()).filter(f -> f.table == table).toList();
    }
    static String physical(Table table) { return physical(table, "mdl_"); }
    static String physical(Table table, String prefix) { return validatePrefix(prefix) + table.suffix; }
    static String validatePrefix(String prefix) {
        if (prefix == null || !prefix.matches("[A-Za-z0-9_]{0,32}")) {
            throw new IllegalArgumentException("Invalid Moodle table prefix");
        }
        return prefix;
    }
    private MoodleSchema() {}
}
