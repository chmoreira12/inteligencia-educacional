package com.educationalintelligence.moodle;

import com.educationalintelligence.harness.ToolRegistry;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;
import java.util.concurrent.Semaphore;

@RestController
@Profile("moodle-fixture & !demo")
@RequestMapping("/api/moodle-fixture")
public final class MoodleFixtureController {
    private final ToolRegistry tools = new ToolRegistry(List.of(new MoodleCatalogTool(), new MoodleQueryTool()));
    private final Semaphore execution = new Semaphore(1);

    @GetMapping("/catalog")
    public MoodleSchemaExplorer.Catalog catalog() {
        if (!execution.tryAcquire()) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Fixture ocupada");
        try {
            return tools.openSession(Set.of("inspect-moodle"), 1).call("inspect-moodle",
                    new MoodleCatalogTool.Request(), MoodleSchemaExplorer.Catalog.class);
        } catch (IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Fixture Moodle indisponível ou esquema incompatível");
        } finally {
            execution.release();
        }
    }

    @PostMapping("/query")
    public MoodleQueryResult query(@RequestBody MoodleQuery query) {
        if (!execution.tryAcquire()) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Fixture ocupada");
        try {
            return tools.openSession(Set.of("query-moodle"), 1).call("query-moodle", query, MoodleQueryResult.class);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Plano de consulta não autorizado");
        } catch (IllegalStateException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Não foi possível consultar a fixture");
        } finally {
            execution.release();
        }
    }
}
