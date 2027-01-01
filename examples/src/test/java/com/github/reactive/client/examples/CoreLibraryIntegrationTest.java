package com.github.reactive.client.examples;

import com.github.reactive.client.api.GitHubClient;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class CoreLibraryIntegrationTest {

    @RegisterExtension
    static WireMockExtension wireMockServer = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    private GitHubClient client;

    @BeforeEach
    void setUp() {
        // Create a client that points to our local WireMock server
        client = GitHubClient.builder()
                .token("dummy-token")
                .baseUrl(wireMockServer.baseUrl())
                .timeout(Duration.ofSeconds(5))
                .build();
    }

    @AfterEach
    void tearDown() {
        wireMockServer.resetAll();
    }

    @Test
    void testGetRepository() {
        // Mock the GitHub API response
        String responseBody = "{\n" +
                "  \"id\": 1296269,\n" +
                "  \"name\": \"github-reactive-client\",\n" +
                "  \"full_name\": \"MonsoonLab/github-reactive-client\",\n" +
                "  \"owner\": {\n" +
                "    \"login\": \"MonsoonLab\",\n" +
                "    \"id\": 1\n" +
                "  }\n" +
                "}";

        wireMockServer.stubFor(get(urlEqualTo("/repos/MonsoonLab/github-reactive-client"))
                .withHeader("Authorization", equalTo("Bearer dummy-token"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(responseBody)));

        // Test the client
        StepVerifier.create(client.repositories().get("MonsoonLab", "github-reactive-client"))
                .assertNext(repo -> {
                    assertNotNull(repo);
                    assertEquals("github-reactive-client", repo.getName());
                    assertEquals("MonsoonLab/github-reactive-client", repo.getFullName());
                })
                .verifyComplete();
    }

    @Test
    void testCreateIssue() {
        // Mock the GitHub API response
        String requestBody = "{\"title\":\"Found a bug\",\"body\":\"I'm having a problem with this.\"}";
        String responseBody = "{\n" +
                "  \"id\": 1,\n" +
                "  \"number\": 1347,\n" +
                "  \"title\": \"Found a bug\",\n" +
                "  \"state\": \"open\"\n" +
                "}";

        wireMockServer.stubFor(post(urlEqualTo("/repos/MonsoonLab/github-reactive-client/issues"))
                .withHeader("Authorization", equalTo("Bearer dummy-token"))
                .withRequestBody(equalToJson(requestBody, true, true))
                .willReturn(aResponse()
                        .withStatus(201)
                        .withHeader("Content-Type", "application/json")
                        .withBody(responseBody)));

        Map<String, Object> issueData = Map.of(
                "title", "Found a bug",
                "body", "I'm having a problem with this."
        );

        // Test the client
        StepVerifier.create(client.issues().create("MonsoonLab", "github-reactive-client", issueData))
                .assertNext(issue -> {
                    assertNotNull(issue);
                    assertEquals(1347, issue.getNumber());
                    assertEquals("Found a bug", issue.getTitle());
                    assertEquals("open", issue.getState());
                })
                .verifyComplete();
    }
}
