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

    public record ChatResponse(String status, String message, ReportData report, ReportPlanner.ChartKind chart) {}

    public ChatResponse chat(String prompt, ReportPlanner planner) {
        return chat(prompt, null, planner);
    }

    public ChatResponse chat(String prompt, ReportPlanner.Context context, ReportPlanner planner) {
        if (!inference.tryAcquire()) return new ChatResponse("BUSY", "O agente está ocupado. Tente novamente.", null, null);
        try {
            var plan = planner.plan(prompt, context);
            if (plan.status() == ReportPlanner.Status.CLARIFY) {
                return new ChatResponse("NEEDS_CLARIFICATION", "Especifique uma métrica, agrupamento ou filtro do catálogo disponível.", null, null);
            }
            var result = report(plan.query());
            var chart = plan.chart() != null ? plan.chart() : context != null && context.previousChart() != null
                    ? context.previousChart() : ReportPlanner.ChartKind.BAR;
            if (result.unit().equals("%") && chart == ReportPlanner.ChartKind.PIE) chart = ReportPlanner.ChartKind.BAR;
            return new ChatResponse("SUCCEEDED", "Relatório calculado a partir da base sintética.", result, chart);
        } catch (RuntimeException ex) {
            return new ChatResponse("FAILED", "Não foi possível validar o plano ou consultar o modelo local. Nenhum relatório foi inventado.", null, null);
        } finally {
            inference.release();
        }
    }
}
