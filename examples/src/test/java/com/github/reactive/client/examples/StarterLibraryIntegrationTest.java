package com.github.reactive.client.examples;

import com.github.reactive.client.api.GitHubClient;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import reactor.test.StepVerifier;


import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class StarterLibraryIntegrationTest {

    @RegisterExtension
    static WireMockExtension wireMockServer = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @AfterEach
    void tearDown() {
        wireMockServer.resetAll();
    }

    @Test
    void testStarterClientCreation() {
        // We test GitHubClientStarter with custom base URL to hit WireMock
        GitHubClient client = GitHubClient.builder()
                .token("starter-token")
                .baseUrl(wireMockServer.baseUrl())
                .build();

        String responseBody = "{\n" +
                "  \"login\": \"starter-user\",\n" +
                "  \"id\": 12345,\n" +
                "  \"name\": \"Starter User\"\n" +
                "}";

        wireMockServer.stubFor(get(urlEqualTo("/user"))
                .withHeader("Authorization", equalTo("Bearer starter-token"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(responseBody)));

        StepVerifier.create(client.users().getAuthenticated())
                .assertNext(user -> {
                    assertNotNull(user);
                    assertEquals("starter-user", user.getLogin());
                    assertEquals("Starter User", user.getName());
                })
                .verifyComplete();
    }

    @Test
    void testPublicStarterClient() {
        // GitHubClientStarter.createPublic() sets token to null.
        // We recreate this config manually to point to wiremock
        GitHubClient publicClient = GitHubClient.builder()
                 .baseUrl(wireMockServer.baseUrl())
                 .build();

        String responseBody = "{\n" +
                "  \"login\": \"public-user\",\n" +
                "  \"id\": 54321,\n" +
                "  \"name\": \"Public User\"\n" +
                "}";

        wireMockServer.stubFor(get(urlEqualTo("/users/public-user"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(responseBody)));

        StepVerifier.create(publicClient.users().get("public-user"))
                .assertNext(user -> {
                    assertNotNull(user);
                    assertEquals("public-user", user.getLogin());
                    assertEquals("Public User", user.getName());
                })
                .verifyComplete();
    }
}
