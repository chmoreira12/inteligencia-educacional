package com.educationalintelligence.moodle;

import com.educationalintelligence.model.ModelPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.*;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "RUN_MYSQL_FIXTURE_TEST", matches = "true")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("moodle-fixture")
@Import(MoodleFixtureChatTest.TestModel.class)
class MoodleFixtureChatTest {
    @LocalServerPort int port;

    @TestConfiguration(proxyBeanMethods = false)
    static class TestModel {
        @Bean ModelPort fixtureModel() {
            return prompt -> prompt.endsWith("notas individuais")
                    ? "{\"status\":\"CLARIFY\",\"query\":null}"
                    : """
                      {"status":"REPORT","query":{"root":"ENROLMENT","measure":{"operation":"COUNT_ROWS"},"groups":[{"field":"ENROLMENT_CREATED","grain":"YEAR"}],"filters":[]}}
                      """;
        }
    }

    @Test
    void executesModelPlanThroughRealMySqlAndClarifiesUnsupportedRequest() throws Exception {
        var mapper = JsonMapper.builder().build();
        var ok = mapper.readTree(post("matrículas por ano"));
        assertEquals("SUCCEEDED", ok.path("status").asText());
        assertEquals(3, ok.path("result").path("rows").size());
        assertEquals("2024", ok.path("result").path("rows").get(0).path("groups").get(0).asText());
        assertEquals(3, ok.path("result").path("rows").get(0).path("value").asLong());
        var clarify = mapper.readTree(post("notas individuais"));
        assertEquals("NEEDS_CLARIFICATION", clarify.path("status").asText());
        assertTrue(clarify.path("result").isNull());
    }

    private String post(String prompt) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api/moodle-fixture/chat"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"prompt\":\"" + prompt + "\"}"))
                .build();
        var response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode(), response.body());
        return response.body();
    }
}
