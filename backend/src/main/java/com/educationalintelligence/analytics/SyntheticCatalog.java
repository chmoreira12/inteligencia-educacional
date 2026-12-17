package com.educationalintelligence.analytics;

import java.util.List;

/** Deliberately fictitious schema; not a representation of a private Moodle instance. */
public final class SyntheticCatalog {
    public static final List<String> COURSES = List.of("Curso Alfa", "Curso Beta", "Curso Gama");
    public static final List<String> ORGANIZATIONS = List.of("Unidade A", "Unidade B", "Unidade C");
    public static final List<Integer> YEARS = List.of(2024, 2025, 2026);

    private SyntheticCatalog() {}

    public static String modelContext() {
        return """
                Fonte sintética: matrículas (uma linha por matrícula, não por aluno).
                Métricas: ENROLLMENTS (contagem), COMPLETIONS (matrículas concluídas),
                COMPLETION_RATE (100 * concluídas / matrículas no grupo).
                Dimensões: YEAR, COURSE, ORGANIZATION, STATUS.
                Filtros opcionais: year (2024, 2025, 2026), course (Curso Alfa, Curso Beta, Curso Gama),
                organization (Unidade A, Unidade B, Unidade C).
                Não há notas, alunos individuais, certificados, datas mensais ou outras informações nesta fixture.
                """;
    }
}
