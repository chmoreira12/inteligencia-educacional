package com.educationalintelligence.reports;

import com.educationalintelligence.analytics.*;
import com.educationalintelligence.harness.ToolRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public final class ReportsService {
    private static final Logger LOG = LoggerFactory.getLogger(ReportsService.class);
    private enum Stage { MODEL, PLAN, QUERY }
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
        long started = System.nanoTime();
        Stage stage = Stage.MODEL;
        try {
            var plan = planner.plan(prompt, context);
            if (plan.status() == ReportPlanner.Status.CLARIFY) {
                LOG.info("Report clarification requested: elapsedMs={}", elapsedMillis(started));
                return new ChatResponse("NEEDS_CLARIFICATION", "Especifique métricas, agrupamentos ou filtros do catálogo disponível (até quatro análises por solicitação).", null, null, List.of());
            }
            stage = Stage.QUERY;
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
            LOG.info("Report execution succeeded: reports={}, elapsedMs={}", results.size(), elapsedMillis(started));
            return new ChatResponse("SUCCEEDED", message, first.report(), first.chart(), results);
        } catch (ReportPlanner.InvalidPlanException ex) {
            return failure(Stage.PLAN, ex, started);
        } catch (RuntimeException ex) {
            return failure(stage, ex, started);
        } finally {
            inference.release();
        }
    }

    private static ChatResponse failure(Stage stage, RuntimeException error, long started) {
        // No prompt, generated text, result data, exception message or stack trace in shared logs.
        LOG.warn("Report execution failed: stage={}, exceptionType={}, elapsedMs={}",
                stage, error.getClass().getSimpleName(), elapsedMillis(started));
        String message = switch (stage) {
            case MODEL -> "Não foi possível consultar o modelo local. Verifique o Ollama e tente novamente.";
            case PLAN -> "A IA retornou um plano inválido. Reformule a solicitação ou divida a análise.";
            case QUERY -> "Não foi possível calcular os relatórios a partir dos dados disponíveis.";
        };
        return new ChatResponse("FAILED", message + " Nenhum relatório foi inventado.", null, null, List.of());
    }

    private static long elapsedMillis(long started) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started);
    }
}
