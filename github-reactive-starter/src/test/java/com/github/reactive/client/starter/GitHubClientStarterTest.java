package com.github.reactive.client.starter;

import com.github.reactive.client.api.GitHubClient;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.time.Duration;

import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GitHubClientStarterTest {

    @RegisterExtension
    static final WireMockExtension GITHUB = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @Test
    void testCreate() {
        assertNotNull(GitHubClientStarter.create("test-token").repositories());
    }

    @Test
    void testCreateWithAllOptions() {
        GITHUB.stubFor(get("/users/test-user").willReturn(okJson("{\"login\":\"test-user\"}")));
        GitHubClient client = GitHubClientStarter.create(
                "test-token", GITHUB.baseUrl(), Duration.ofSeconds(60), true, Duration.ofMinutes(10));

        client.users().get("test-user").block();
        client.users().get("test-user").block();

        GITHUB.verify(1, getRequestedFor(urlEqualTo("/users/test-user"))
                .withHeader("Authorization", equalTo("Bearer test-token")));
    }

    @Test
    void testCreateWithCache() {
        assertNotNull(GitHubClientStarter.createWithCache("test-token", Duration.ofMinutes(15)).users());
    }

    @Test
    void testCreatePublic() {
        assertNotNull(GitHubClientStarter.createPublic().users());
    }

    @Test
    void testFromEnvironment() {
        assertNotNull(GitHubClientStarter.fromEnvironment().users());
    }

    @Test
    void testFromEnvironmentWithTokenOverride() {
        assertNotNull(GitHubClientStarter.fromEnvironment("override-token").users());
        assertNotNull(GitHubClientStarter.fromEnvironment("").users());
        assertNotNull(GitHubClientStarter.fromEnvironment(null).users());
    }

    @Test
    void testBuilder() {
        assertNotNull(GitHubClientStarter.builder().build().users());
    }
}
