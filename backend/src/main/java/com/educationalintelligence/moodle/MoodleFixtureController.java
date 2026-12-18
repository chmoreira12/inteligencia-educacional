package com.educationalintelligence.moodle;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.sql.SQLException;

@RestController
@Profile("moodle-fixture")
@RequestMapping("/api/moodle-fixture")
public final class MoodleFixtureController {
    @GetMapping("/catalog")
    public MoodleSchemaExplorer.Catalog catalog() {
        try (var connection = MoodleFixtureDatabase.open()) {
            return new MoodleSchemaExplorer().inspect(connection);
        } catch (SQLException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Fixture Moodle indisponível ou esquema incompatível");
        }
    }
}
