package com.educationalintelligence.reports;

import com.educationalintelligence.analytics.*;
import com.educationalintelligence.model.ModelPort;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@Profile("demo")
@RequestMapping("/api/demo")
public final class DemoReportsController {
    private final ObjectProvider<ModelPort> model;
    private final ReportsService reports = new ReportsService();

    public DemoReportsController(ObjectProvider<ModelPort> model) { this.model = model; }

    public record Catalog(List<String> courses, List<String> organizations, List<Integer> years, boolean modelAvailable, ReportsService.Summary summary) {}
    public record ChatRequest(String prompt, ReportPlanner.Context context) {}

    @GetMapping("/catalog")
    public Catalog catalog() {
        return new Catalog(SyntheticCatalog.COURSES, SyntheticCatalog.ORGANIZATIONS, SyntheticCatalog.YEARS, model.getIfAvailable() != null, reports.summary());
    }

    @PostMapping("/report")
    public ReportData report(@RequestBody ReportQuery query) {
        return reports.report(query);
    }

    @PostMapping("/chat")
    public ReportsService.ChatResponse chat(@RequestBody ChatRequest request) {
        if (request.prompt() == null || request.prompt().isBlank() || request.prompt().length() > 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid prompt");
        }
        var local = model.getIfAvailable();
        if (local == null) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Local model not configured");
        return reports.chat(request.prompt(), request.context(), new ReportPlanner(local));
    }
}
