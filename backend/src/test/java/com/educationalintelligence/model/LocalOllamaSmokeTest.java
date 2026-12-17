package com.educationalintelligence.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertFalse;

@EnabledIfEnvironmentVariable(named = "RUN_LOCAL_AI_TEST", matches = "true")
@ActiveProfiles("local-ai")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class LocalOllamaSmokeTest {
    @Autowired
    ModelPort model;

    @Test
    void localModelProducesNonBlankText() {
        assertFalse(model.complete("Responda em português: quanto é dois mais dois?").isBlank());
    }
}
