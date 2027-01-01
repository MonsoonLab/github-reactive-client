package com.github.reactive.client.api;

import com.github.reactive.client.http.ReactiveHttpClient.HttpException;
import com.github.reactive.client.testing.ApiTestBase;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Map;
import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GitHubClientTest extends ApiTestBase {
    private final GitHubClient cachingClient = newClient()
            .enableCache(true).cacheExpiration(Duration.ofMinutes(5)).cacheMaxSize(10).build();

    private void getRepositoryTwice(GitHubClient github) {
        stub("GET /repos/o/r", json(200, "{\"name\":\"r\"}"));
        github.repositories().get("o", "r").block();
        github.repositories().get("o", "r").block();
    }

    @Test
    void getsRateLimit() {
        var limit = call(client.rateLimit(), "GET /rate_limit",
                "{\"rate\":{\"remaining\":9},\"resources\":{\"search\":{\"remaining\":3}}}");
        assertEquals(9, limit.getRate().getRemaining());
        assertEquals(3, limit.getResources().get("search").getRemaining());
    }

    @Test
    void sendsEveryRequestWithoutCache() {
        getRepositoryTwice(client);
        client.clearCache().block();
        verifyRequests(2, "GET /repos/o/r");
    }

    @Test
    void answersRepeatedRequestsFromCache() {
        getRepositoryTwice(cachingClient);
        verifyRequests(1, "GET /repos/o/r");

        cachingClient.clearCache().block();
        getRepositoryTwice(cachingClient);
        verifyRequests(2, "GET /repos/o/r");
    }

    @Test
    void forgetsARepositoryWhenItIsChanged() {
        stub("PATCH /repos/o/r", json(200, "{}"));
        getRepositoryTwice(cachingClient);

        var update = cachingClient.repositories().update("o", "r", Map.of());
        cachingClient.repositories().get("o", "r").block();
        verifyRequests(1, "GET /repos/o/r");

        update.block();
        cachingClient.repositories().get("o", "r").block();
        verifyRequests(2, "GET /repos/o/r");
    }

    @Test
    void forgetsARepositoryWhenAChangeFails() {
        stub("PATCH /repos/o/r", json(422, "{}"));
        getRepositoryTwice(cachingClient);

        assertThrows(HttpException.class, () -> cachingClient.repositories().update("o", "r", Map.of()).block());
        cachingClient.repositories().get("o", "r").block();

        verifyRequests(2, "GET /repos/o/r");
    }

    @Test
    void seesTheNewStateAfterMerging() {
        stub("GET /repos/o/r/pulls/1", json(200, "{\"merged\":false}"));
        cachingClient.pullRequests().get("o", "r", 1).block();
        stub("GET /repos/o/r/pulls/1", json(200, "{\"merged\":true}"));
        stub("PUT /repos/o/r/pulls/1/merge", json(200, "{\"merged\":true}"));

        assertEquals(true, cachingClient.pullRequests().merge("o", "r", 1, null).block().getMerged());
    }

    @Test
    void doesNotCacheErrors() {
        stub("GET /repos/o/r", aResponse().withStatus(404));
        assertThrows(HttpException.class, () -> cachingClient.repositories().get("o", "r").block());
        getRepositoryTwice(cachingClient);
        verifyRequests(2, "GET /repos/o/r");
    }

    @Test
    void readsConfigurationFromEnvironment() {
        assertNotNull(GitHubClient.builder().baseUrl("https://test.github.com").fromEnvironment().build());
    }
}
