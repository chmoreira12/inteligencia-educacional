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

    public record ChatResponse(String status, String message, ReportData report) {}

    public ChatResponse chat(String prompt, ReportPlanner planner) {
        if (!inference.tryAcquire()) return new ChatResponse("BUSY", "O agente está ocupado. Tente novamente.", null);
        try {
            var plan = planner.plan(prompt);
            if (plan.status() == ReportPlanner.Status.CLARIFY) {
                return new ChatResponse("NEEDS_CLARIFICATION", "Especifique uma métrica, agrupamento ou filtro do catálogo disponível.", null);
            }
            return new ChatResponse("SUCCEEDED", "Relatório calculado a partir da base sintética.", report(plan.query()));
        } catch (RuntimeException ex) {
            return new ChatResponse("FAILED", "Não foi possível validar o plano ou consultar o modelo local. Nenhum relatório foi inventado.", null);
        } finally {
            inference.release();
        }
    }
}
