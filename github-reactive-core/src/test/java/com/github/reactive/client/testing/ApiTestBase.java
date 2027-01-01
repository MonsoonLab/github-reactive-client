package com.github.reactive.client.testing;

import com.github.reactive.client.api.GitHubClient;
import com.github.tomakehurst.wiremock.client.MappingBuilder;
import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import com.github.tomakehurst.wiremock.matching.RequestPatternBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.RegisterExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.request;
import static com.github.tomakehurst.wiremock.client.WireMock.requestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

/**
 * Runs a real HTTP server in place of GitHub, so that tests cover URLs, JSON and headers as they are sent.
 * Requests are written as {@code "METHOD /path"}.
 */
public abstract class ApiTestBase {

    @RegisterExtension
    protected static final WireMockExtension GITHUB = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    protected GitHubClient client;

    @BeforeEach
    void createClient() {
        client = newClient().build();
    }

    protected static GitHubClient.Builder newClient() {
        return GitHubClient.builder()
                .baseUrl(GITHUB.baseUrl())
                .token("test-token")
                .timeout(Duration.ofSeconds(10))
                .retryBackoff(Duration.ofMillis(2));
    }

    protected static void stub(String request, ResponseDefinitionBuilder response) {
        GITHUB.stubFor(on(request).willReturn(response));
    }

    protected static MappingBuilder on(String request) {
        String[] parts = request.split(" ");
        return request(parts[0], urlEqualTo(parts[1]));
    }

    protected static ResponseDefinitionBuilder json(int status, String body) {
        return aResponse().withStatus(status).withHeader("Content-Type", "application/json").withBody(body);
    }

    protected static void verifyRequests(int count, String request) {
        GITHUB.verify(count, pattern(request));
    }

    private static RequestPatternBuilder pattern(String request) {
        String[] parts = request.split(" ");
        return requestedFor(parts[0], urlEqualTo(parts[1]));
    }

    /** Expects exactly one request without a body, answers it with JSON and returns the parsed result. */
    protected static <T> T call(Mono<T> call, String request, String response) {
        stub(request, json(200, response));
        T result = call.block();
        verifyRequests(1, request);
        return result;
    }

    /** Expects exactly one request with the given JSON body, answers it with JSON and returns the parsed result. */
    protected static <T> T send(Mono<T> call, String request, String body, String response) {
        stub(request, json(200, response));
        T result = call.block();
        GITHUB.verify(1, pattern(request).withRequestBody(equalToJson(body)));
        return result;
    }

    /** Expects exactly one GET request for the first page of a list and returns the parsed items. */
    protected static <T> List<T> list(Flux<T> call, String path, String response) {
        String request = "GET " + path + (path.contains("?") ? "&" : "?") + "per_page=100";
        stub(request, json(200, response));
        List<T> result = call.collectList().block();
        verifyRequests(1, request);
        return result;
    }

    /** Expects exactly one request without a body and answers it with 204 No Content. */
    protected static void run(Mono<Void> call, String request) {
        stub(request, aResponse().withStatus(204));
        call.block();
        verifyRequests(1, request);
    }

    /** Expects exactly one request with the given JSON body and answers it with 204 No Content. */
    protected static void run(Mono<Void> call, String request, String body) {
        stub(request, aResponse().withStatus(204));
        call.block();
        GITHUB.verify(1, pattern(request).withRequestBody(equalToJson(body)));
    }
}
