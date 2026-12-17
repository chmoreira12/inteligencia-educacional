package com.educationalintelligence.reports;

import com.educationalintelligence.model.ModelPort;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("demo")
@Import(DemoChatContractTest.StubModelConfiguration.class)
class DemoChatContractTest {
    @LocalServerPort int port;

    @TestConfiguration(proxyBeanMethods = false)
    static class StubModelConfiguration {
        @Bean
        ModelPort modelPort() {
            return prompt -> """
                    {"status":"REPORT","reports":[
                      {"query":{"metric":"ENROLLMENTS","groupBy":"YEAR"},"chart":"BAR"},
                      {"query":{"metric":"COMPLETION_RATE","groupBy":"COURSE"},"chart":"LINE"}
                    ]}
                    """;
        }
    }

    @Test
    void serializesAllResultsAndKeepsSingleReportCompatibility() throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api/demo/chat"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"prompt\":\"Matrículas por ano e taxa por curso\"}"))
                .build();
        var response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode(), response.body());
        var json = JsonMapper.builder().build().readTree(response.body());
        assertEquals("SUCCEEDED", json.path("status").asText());
        assertEquals(2, json.path("reports").size());
        var first = json.path("reports").get(0);
        var second = json.path("reports").get(1);
        assertEquals(first.path("report"), json.path("report"));
        assertEquals(first.path("chart"), json.path("chart"));
        assertEquals(54.0, first.path("report").path("rows").get(0).path("value").asDouble());
        assertEquals(71.43, second.path("report").path("rows").get(0).path("value").asDouble());
        assertEquals("LINE", second.path("chart").asText());
    }
}
