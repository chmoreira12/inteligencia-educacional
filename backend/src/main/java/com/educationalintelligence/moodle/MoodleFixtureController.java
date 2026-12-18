package com.educationalintelligence.moodle;

import com.educationalintelligence.harness.ToolRegistry;
import com.educationalintelligence.model.ModelPort;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;
import java.util.concurrent.Semaphore;

@RestController
@Profile("(moodle-fixture | moodle-pilot) & !demo")
@RequestMapping({"/api/moodle", "/api/moodle-fixture"})
public final class MoodleFixtureController {
    private final ObjectProvider<ModelPort> model;
    public MoodleFixtureController(ObjectProvider<ModelPort> model, MoodleDataSource source) {
        this.model = model;
        this.tools = new ToolRegistry(List.of(new MoodleCatalogTool(source), new MoodleQueryTool(source)));
    }

    public record ChatRequest(String prompt, MoodleQuery previousQuery) {}
    public record ChatResponse(String status, String message, MoodleQueryResult result) {}

    private final ToolRegistry tools;
    private final Semaphore execution = new Semaphore(1);

    @GetMapping("/catalog")
    public MoodleSchemaExplorer.Catalog catalog() {
        if (!execution.tryAcquire()) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Agente ocupado");
        try {
            return tools.openSession(Set.of("inspect-moodle"), 1).call("inspect-moodle",
                    new MoodleCatalogTool.Request(), MoodleSchemaExplorer.Catalog.class);
        } catch (IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Moodle indisponível ou esquema incompatível");
        } finally {
            execution.release();
        }
    }

    @PostMapping("/query")
    public MoodleQueryResult query(@RequestBody MoodleQuery query) {
        if (!execution.tryAcquire()) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Agente ocupado");
        try {
            return tools.openSession(Set.of("query-moodle"), 1).call("query-moodle", query, MoodleQueryResult.class);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Plano de consulta não autorizado");
        } catch (IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Não foi possível consultar o Moodle");
        } finally {
            execution.release();
        }
    }

    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {
        if (request.prompt() == null || request.prompt().isBlank() || request.prompt().length() > 600) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Solicitação inválida");
        }
        var local = model.getIfAvailable();
        if (local == null) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Modelo local não configurado");
        if (!execution.tryAcquire()) return new ChatResponse("BUSY", "Agente ocupado", null);
        try {
            var session = tools.openSession(Set.of("inspect-moodle", "query-moodle"), 2);
            var catalog = session.call("inspect-moodle", new MoodleCatalogTool.Request(), MoodleSchemaExplorer.Catalog.class);
            var plan = new MoodleQueryPlanner(local).plan(request.prompt(), catalog, request.previousQuery());
            if (plan.status() == MoodleQueryPlanner.Status.CLARIFY) {
                return new ChatResponse("NEEDS_CLARIFICATION", "Não consegui definir uma consulta segura. Especifique a contagem, o período ou o curso. Posso consultar matrículas, participantes distintos, cursos, categorias, contas e conclusões.", null);
            }
            var result = session.call("query-moodle", plan.query(), MoodleQueryResult.class);
            return new ChatResponse("SUCCEEDED", "Resultado calculado a partir da fonte indicada.", result);
        } catch (IllegalArgumentException ex) {
            return new ChatResponse("FAILED", "Não consegui validar o plano. Reformule a pergunta; nenhum número foi inventado.", null);
        } catch (RuntimeException ex) {
            return new ChatResponse("FAILED", "Não foi possível consultar o modelo ou a base Moodle.", null);
        } finally {
            execution.release();
        }
    }
}
