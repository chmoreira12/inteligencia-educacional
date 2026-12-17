package com.educationalintelligence.reports;

import com.educationalintelligence.analytics.*;
import com.educationalintelligence.harness.ToolRegistry;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Semaphore;

public final class ReportsService {
    private final ToolRegistry tools = new ToolRegistry(List.of(new ReportQueryTool(new SyntheticAnalytics())));
    private final Semaphore inference = new Semaphore(1);

    public ReportData report(ReportQuery query) {
        return tools.openSession(Set.of("query-education"), 1).call("query-education", query, ReportData.class);
    }

    public record Summary(long enrollments, long completions, double completionRate, String source) {}

    public Summary summary() {
        var result = report(new ReportQuery(ReportQuery.Metric.ENROLLMENTS, ReportQuery.Dimension.YEAR, null, null, null));
        long enrollments = result.rows().stream().mapToLong(ReportData.Row::enrollments).sum();
        long completions = result.rows().stream().mapToLong(ReportData.Row::completions).sum();
        double rate = enrollments == 0 ? 0 : Math.round(10000.0 * completions / enrollments) / 100.0;
        return new Summary(enrollments, completions, rate, result.source());
    }

    public record ReportResult(ReportData report, ReportPlanner.ChartKind chart) {}

    // The first result is exposed in the legacy fields for older clients.
    public record ChatResponse(String status, String message, ReportData report, ReportPlanner.ChartKind chart,
                               List<ReportResult> reports) {
        public ChatResponse {
            reports = List.copyOf(reports);
        }
    }

    public ChatResponse chat(String prompt, ReportPlanner planner) {
        return chat(prompt, null, planner);
    }

    public ChatResponse chat(String prompt, ReportPlanner.Context context, ReportPlanner planner) {
        if (!inference.tryAcquire()) return new ChatResponse("BUSY", "O agente está ocupado. Tente novamente.", null, null, List.of());
        try {
            var plan = planner.plan(prompt, context);
            if (plan.status() == ReportPlanner.Status.CLARIFY) {
                return new ChatResponse("NEEDS_CLARIFICATION", "Especifique métricas, agrupamentos ou filtros do catálogo disponível (até quatro análises por solicitação).", null, null, List.of());
            }
            var session = tools.openSession(Set.of("query-education"), ReportPlanner.MAX_REPORTS);
            var results = plan.reports().stream().map(item -> {
                var result = session.call("query-education", item.query(), ReportData.class);
                var chart = item.chart() != null ? item.chart()
                        : plan.reports().size() == 1 && context != null && context.previousChart() != null
                        ? context.previousChart() : ReportPlanner.ChartKind.BAR;
                if (result.unit().equals("%") && chart == ReportPlanner.ChartKind.PIE) chart = ReportPlanner.ChartKind.BAR;
                return new ReportResult(result, chart);
            }).toList();
            var first = results.getFirst();
            String message = results.size() == 1 ? "Relatório calculado a partir da base sintética."
                    : results.size() + " relatórios calculados a partir da base sintética.";
            return new ChatResponse("SUCCEEDED", message, first.report(), first.chart(), results);
        } catch (RuntimeException ex) {
            return new ChatResponse("FAILED", "Não foi possível validar o plano ou consultar o modelo local. Nenhum relatório foi inventado.", null, null, List.of());
        } finally {
            inference.release();
        }
    }
}
