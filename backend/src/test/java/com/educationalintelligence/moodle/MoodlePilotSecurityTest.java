package com.educationalintelligence.moodle;

import com.educationalintelligence.model.ModelPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.*;
import org.springframework.test.context.ActiveProfiles;

import java.net.*;
import java.net.http.*;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "RUN_MYSQL_FIXTURE_TEST", matches = "true")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "MOODLE_PILOT_APPROVED=true", "MOODLE_DB_NAME=moodle_fixture", "MOODLE_DB_USER=fixture_reader",
        "MOODLE_DB_PASSWORD=fixture-reader-only", "MOODLE_DB_PORT=3307", "MOODLE_DB_SSL_MODE=DISABLED",
        "PILOT_USERNAME=operator", "PILOT_PASSWORD=synthetic-test-password"
})
@ActiveProfiles({"moodle-pilot", "local-ai"})
@Import(MoodlePilotSecurityTest.TestModel.class)
class MoodlePilotSecurityTest {
    @LocalServerPort int port;

    @TestConfiguration(proxyBeanMethods = false)
    static class TestModel {
        @Bean @Primary ModelPort pilotModel() {
            return prompt -> """
                    {"status":"REPORT","query":{"root":"ENROLMENT","measure":{"operation":"COUNT_ROWS"},"groups":[],"filters":[]}}
                    """;
        }
    }

    @Test void authenticatesAndRequiresCsrfBeforeReadingSyntheticDatabase() throws Exception {
        var cookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
        var client = HttpClient.newBuilder().cookieHandler(cookies).build();
        assertEquals(302, get(client, "/api/moodle/catalog").statusCode());
        var login = get(client, "/login");
        assertEquals(200, login.statusCode());
        var token = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"").matcher(login.body());
        assertTrue(token.find());
        var form = "username=operator&password=synthetic-test-password&_csrf=" + URLEncoder.encode(token.group(1), java.nio.charset.StandardCharsets.UTF_8);
        assertEquals(302, client.send(HttpRequest.newBuilder(uri("/login"))
                .header("Content-Type", "application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(form)).build(),
                HttpResponse.BodyHandlers.ofString()).statusCode());
        assertEquals(200, client.send(HttpRequest.newBuilder(uri("/api/moodle/catalog"))
                .header("Accept", "application/json").build(), HttpResponse.BodyHandlers.ofString()).statusCode());
        var request = HttpRequest.newBuilder(uri("/api/moodle/chat")).header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"prompt\":\"matrículas\"}"));
        assertEquals(403, client.send(request.build(), HttpResponse.BodyHandlers.ofString()).statusCode());
        String csrf = cookies.getCookieStore().getCookies().stream().filter(c -> c.getName().equals("XSRF-TOKEN"))
                .findFirst().orElseThrow().getValue();
        var response = client.send(request.header("X-XSRF-TOKEN", csrf).build(), HttpResponse.BodyHandlers.ofString());
        assertEquals(200, response.statusCode(), response.body());
        assertTrue(response.body().contains("SUCCEEDED"), response.body());
        assertTrue(response.body().contains("homologação autorizada"));
        assertEquals(404, client.send(HttpRequest.newBuilder(uri("/api/demo/catalog")).build(), HttpResponse.BodyHandlers.ofString()).statusCode());
    }
    private URI uri(String path) { return URI.create("http://127.0.0.1:" + port + path); }
    private HttpResponse<String> get(HttpClient client, String path) throws Exception {
        return client.send(HttpRequest.newBuilder(uri(path)).header("Accept", "text/html").build(), HttpResponse.BodyHandlers.ofString());
    }
}
