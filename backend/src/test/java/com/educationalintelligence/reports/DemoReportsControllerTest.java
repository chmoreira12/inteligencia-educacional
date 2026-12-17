package com.educationalintelligence.reports;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import java.net.URI;
import java.net.http.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("demo")
class DemoReportsControllerTest {
    @LocalServerPort int port;
    private final HttpClient client = HttpClient.newHttpClient();

    private HttpResponse<String> post(String route, String json) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api/demo/" + route))
                .header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(json)).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void catalogIncludesComputedSummary() throws Exception {
        var result = client.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api/demo/catalog")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, result.statusCode());
        assertTrue(result.body().contains("\"enrollments\":216"), result.body());
        assertTrue(result.body().contains("\"completions\":162"), result.body());
        assertTrue(result.body().contains("\"completionRate\":75.0"), result.body());
    }

    @Test
    void computesRealFixtureResultsWithoutModel() throws Exception {
        var result = post("report", "{\"metric\":\"ENROLLMENTS\",\"groupBy\":\"YEAR\"}");
        assertEquals(200, result.statusCode(), result.body());
        assertTrue(result.body().contains("\"value\":54.0"), result.body());
    }

    @Test
    void rejectsInvalidQueriesAndReportsMissingModel() throws Exception {
        assertEquals(400, post("report", "{\"metric\":\"ENROLLMENTS\",\"groupBy\":\"YEAR\",\"year\":2020}").statusCode());
        assertEquals(503, post("chat", "{\"prompt\":\"matrículas\"}").statusCode());
        assertEquals(400, post("chat", "{\"prompt\":\" \"}").statusCode());
    }
}
