package com.github.reactive.client.examples;

import com.github.reactive.client.api.GitHubClient;
import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.deleteRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.request;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExampleUsageTest {

    @RegisterExtension
    static final WireMockExtension GITHUB = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    private GitHubClient client;

    @BeforeEach
    void setUp() {
        client = GitHubClient.builder().baseUrl(GITHUB.baseUrl()).maxRetries(0)
                .enableCache(true).cacheExpiration(Duration.ofMinutes(1)).build();
        on("GET", "/repos/o/r", "{\"name\":\"r\",\"full_name\":\"o/r\",\"stargazers_count\":42,"
                + "\"default_branch\":\"main\"}");
    }

    private static void on(String method, String path, String json) {
        on(method, path, aResponse().withStatus(200).withBody(json));
    }

    private static void on(String method, String path, ResponseDefinitionBuilder response) {
        GITHUB.stubFor(request(method, urlPathEqualTo(path)).willReturn(response));
    }

    private static String outputOf(Runnable example) {
        PrintStream original = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
        try {
            example.run();
        } finally {
            System.setOut(original);
        }
        return output.toString(StandardCharsets.UTF_8);
    }

    private void assertOutput(String example, String... expected) {
        String output = outputOf(() -> ExampleUsage.run(client, example, "o/r"));
        for (String text : expected) {
            assertTrue(output.contains(text), output);
        }
    }

    @Test
    void printsUsage() {
        assertTrue(outputOf(() -> ExampleUsage.main(new String[0])).startsWith("Usage"));
        assertTrue(outputOf(() -> ExampleUsage.run(client, "quickstart", "no-slash")).startsWith("Usage"));
        assertOutput("unknown", "Usage");
    }

    @Test
    void quickStart() {
        on("GET", "/repos/o/r/commits", "[{\"sha\":\"abc\",\"commit\":{\"message\":\"Fix\"}}]");
        on("GET", "/repos/o/r/readme", "{\"path\":\"README.md\",\"encoding\":\"base64\",\"content\":\"SGVsbG8=\"}");
        on("GET", "/rate_limit", "{\"rate\":{\"remaining\":59}}");
        assertOutput("quickstart", "o/r has 42 stars", "abc Fix", "README.md: 5 characters", "59 requests left");
    }

    @Test
    void search() {
        on("GET", "/search/repositories", "{\"total_count\":3,\"items\":[{\"full_name\":\"o/r\"}]}");
        assertOutput("search", "3 repositories", "o/r");
    }

    @Test
    void composition() {
        on("GET", "/repos/o/r/languages", "{\"Java\":1}");
        on("GET", "/repos/o/r/issues", "[{\"number\":1},{\"number\":2,\"pull_request\":{}}]");
        on("GET", "/repos/o/r/pulls", "[{\"number\":2}]");
        on("GET", "/repos/o/r/pulls/2", "{\"number\":2,\"additions\":5,\"deletions\":3}");
        assertOutput("composition", "r uses [Java] and has 1 open issues", "#2 +5 -3");
    }

    @Test
    void errors() {
        String latest = "/repos/o/r/releases/latest";
        on("GET", latest, aResponse().withStatus(404));
        assertOutput("errors", "Latest release: none");

        on("GET", latest, aResponse().withStatus(403).withHeader("X-RateLimit-Remaining", "0")
                .withHeader("X-RateLimit-Reset", "" + Instant.now().plusSeconds(630).getEpochSecond()));
        assertOutput("errors", "try again in 10 minutes");

        on("GET", latest, aResponse().withStatus(500).withBody("{\"message\":\"Oops\"}"));
        assertOutput("errors", "status 500: Oops");

        on("GET", latest, "{\"tag_name\":\"v1\"}");
        assertOutput("errors", "Latest release: v1");
    }

    @Test
    void caching() {
        assertOutput("caching", "First request", "Second request", "After clearing");
        GITHUB.verify(2, getRequestedFor(urlEqualTo("/repos/o/r")));
    }

    @Test
    void customEndpoint() {
        on("GET", "/repos/o/r/deployments", "[{\"ref\":\"main\",\"created_at\":\"2024-01-31\"}]");
        assertOutput("custom", "main at 2024-01-31");
    }

    @Test
    void issue() {
        on("POST", "/repos/o/r/issues", "{\"number\":7,\"html_url\":\"https://issue\"}");
        on("POST", "/repos/o/r/issues/7/labels", "[]");
        on("POST", "/repos/o/r/issues/7/comments", "{}");
        on("PATCH", "/repos/o/r/issues/7", "{\"state\":\"closed\"}");
        assertOutput("issue", "Created https://issue", "State: closed");
    }

    @Test
    void pullRequest() {
        on("GET", "/repos/o/r/branches/main", "{\"commit\":{\"sha\":\"abc\"}}");
        on("POST", "/repos/o/r/git/refs", "{}");
        on("GET", "/repos/o/r/contents/example.txt", aResponse().withStatus(404));
        on("PUT", "/repos/o/r/contents/example.txt", "{}");
        on("POST", "/repos/o/r/pulls", "{\"number\":8,\"html_url\":\"https://pull\"}");
        on("GET", "/repos/o/r/pulls/8/files", "[{\"status\":\"added\",\"filename\":\"example.txt\"}]");
        on("PATCH", "/repos/o/r/pulls/8", "{}");
        String branch = "/repos/o/r/git/refs/heads/github-reactive-client-example";
        on("DELETE", branch, aResponse().withStatus(204));

        assertOutput("pullrequest", "Created https://pull", "added example.txt", "Cleaned up");
        GITHUB.verify(1, deleteRequestedFor(urlEqualTo(branch)));
    }
}
