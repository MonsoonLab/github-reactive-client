package com.github.reactive.client.http;

import com.fasterxml.jackson.core.type.TypeReference;
import com.github.reactive.client.http.ReactiveHttpClient.ConflictException;
import com.github.reactive.client.http.ReactiveHttpClient.ForbiddenException;
import com.github.reactive.client.http.ReactiveHttpClient.HttpException;
import com.github.reactive.client.http.ReactiveHttpClient.NotFoundException;
import com.github.reactive.client.http.ReactiveHttpClient.RateLimitException;
import com.github.reactive.client.http.ReactiveHttpClient.ResponseParseException;
import com.github.reactive.client.http.ReactiveHttpClient.UnauthorizedException;
import com.github.reactive.client.http.ReactiveHttpClient.ValidationException;
import com.github.reactive.client.models.User;
import com.github.reactive.client.testing.ApiTestBase;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;
import com.github.tomakehurst.wiremock.http.Fault;
import com.github.tomakehurst.wiremock.stubbing.Scenario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ConnectException;
import java.net.ServerSocket;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.absent;
import static com.github.tomakehurst.wiremock.client.WireMock.any;
import static com.github.tomakehurst.wiremock.client.WireMock.anyUrl;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.ok;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReactiveHttpClientTest extends ApiTestBase {
    private static final String USER =
            "{\"login\":\"test-user\",\"created_at\":\"2011-01-25T18:44:36Z\",\"new_field\":1}";

    private ReactiveHttpClient http;

    @BeforeEach
    void setUp() {
        http = client.http();
    }

    // Requests

    @Test
    void sendsGitHubHeadersAndParsesDates() {
        stub("GET /user", json(200, USER));

        User user = newClient().userAgent("my-app").apiVersion("2026-03-10").build()
                .http().get("/user", User.class).block();

        assertEquals("test-user", user.getLogin());
        assertEquals(Instant.parse("2011-01-25T18:44:36Z"), user.getCreatedAt());
        GITHUB.verify(getRequestedFor(urlEqualTo("/user"))
                .withHeader("Authorization", equalTo("Bearer test-token"))
                .withHeader("Accept", equalTo("application/vnd.github+json"))
                .withHeader("User-Agent", equalTo("my-app"))
                .withHeader("X-GitHub-Api-Version", equalTo("2026-03-10")));
    }

    @Test
    void sendsNoAuthorizationWithoutToken() {
        stub("GET /user", json(200, USER));

        newClient().token(null).build().http().get("/user", User.class).block();

        GITHUB.verify(getRequestedFor(anyUrl()).withHeader("Authorization", absent()));
    }

    @Test
    void sendsNothingUntilSubscribedAndAgainForEachSubscription() {
        stub("DELETE /x", aResponse().withStatus(204));
        Mono<Void> delete = http.delete("/x");
        verifyRequests(0, "DELETE /x");

        delete.block();
        delete.block();

        verifyRequests(2, "DELETE /x");
    }

    @Test
    void parsesGenericTypes() {
        stub("GET /x", json(200, "{\"Java\":1}"));
        assertEquals(Map.of("Java", 1L), http.get("/x", new TypeReference<Map<String, Long>>() {
        }).block());
    }

    @Test
    void completesEmptyWhenThereIsNoBody() {
        stub("GET /x", aResponse().withStatus(204));
        StepVerifier.create(http.get("/x", User.class)).verifyComplete();
    }

    @Test
    void reportsUnexpectedResponses() {
        stub("GET /x", json(200, "[1]"));
        ResponseParseException error =
                assertThrows(ResponseParseException.class, () -> http.get("/x", User.class).block());
        assertTrue(error.getMessage().contains("/x"), error.getMessage());
    }

    @Test
    void rejectsBodiesThatAreNotJson() {
        Map<String, Object> body = Map.of("self", new Object());
        assertThrows(IllegalArgumentException.class, () -> http.post("/x", body, Void.class).block());
    }

    // Pagination

    private static ResponseDefinitionBuilder page(String body, String link) {
        return json(200, body).withHeader("Link", link);
    }

    private void stubThreePages() {
        String base = GITHUB.baseUrl() + "/users?page=";
        stub("GET /users?per_page=100", page("[{\"id\":1},{\"id\":2}]",
                "<" + base + "2>; rel=\"next\", <" + base + "3>; rel=\"last\""));
        stub("GET /users?page=2", page("[{\"id\":3}]", "<" + base + "1>; rel=\"prev\", <" + base + "3>; rel=\"next\""));
        stub("GET /users?page=3", page("[{\"id\":4}]", "<" + base + "1>; rel=\"first\""));
    }

    @Test
    void followsAllPages() {
        stubThreePages();
        List<Long> ids = http.getAll("/users", User.class).map(User::getId).collectList().block();
        assertEquals(List.of(1L, 2L, 3L, 4L), ids);
    }

    @Test
    void stopsPagingWhenEnoughItemsAreTaken() {
        stubThreePages();
        List<Long> ids = http.getAll("/users", User.class).map(User::getId).take(2).collectList().block();
        assertEquals(List.of(1L, 2L), ids);
        verifyRequests(0, "GET /users?page=2");
    }

    @Test
    void canBeSubscribedToAgain() {
        stubThreePages();
        var users = http.getAll("/users", User.class);
        assertEquals(4, users.count().block());
        assertEquals(4, users.count().block());
    }

    @Test
    void keepsExplicitPageSizeAndUsesConfiguredOne() {
        stub("GET /x?per_page=5", json(200, "[]"));
        stub("GET /x?a=b&per_page=7", json(200, "[]"));
        assertEquals(0, http.getAll("/x?per_page=5", User.class).count().block());
        assertEquals(0, newClient().pageSize(7).build().http().getAll("/x?a=b", User.class).count().block());
    }

    @Test
    void unwrapsListsInObjects() {
        stub("GET /x?per_page=100", json(200, "{\"total_count\":1,\"items\":[{\"id\":1}]}"));
        assertEquals(1, http.getAll("/x", "items", User.class).count().block());
    }

    @Test
    void treatsEmptyListResponseAsNoItems() {
        stub("GET /x?per_page=100", aResponse().withStatus(204));
        assertEquals(0, http.getAll("/x", User.class).count().block());
    }

    @Test
    void reportsListResponsesThatAreNotLists() {
        stub("GET /x?per_page=100", json(200, "{}"));
        assertThrows(ResponseParseException.class, () -> http.getAll("/x", User.class).blockLast());
    }

    // Errors

    @ParameterizedTest
    @CsvSource({"401,UnauthorizedException", "403,ForbiddenException", "404,NotFoundException",
        "409,ConflictException", "422,ValidationException", "418,HttpException"})
    void mapsStatusCodesToExceptions(int status, String type) {
        stub("GET /x", json(status, "{\"message\":\"Nope\",\"documentation_url\":\"https://docs\"}"));

        HttpException error = assertThrows(HttpException.class, () -> http.get("/x", User.class).block());

        assertEquals(type, error.getClass().getSimpleName());
        assertEquals(status, error.getStatusCode());
        assertEquals("Nope", error.getGitHubMessage());
        assertEquals("https://docs", error.getDocumentationUrl());
        assertEquals("GET " + GITHUB.baseUrl() + "/x failed with status " + status + ": Nope", error.getMessage());
        verifyRequests(1, "GET /x");
    }

    @Test
    void listsValidationErrors() {
        stub("POST /x", json(422, "{\"message\":\"Validation Failed\",\"errors\":[\"plain\",{\"message\":\"text\"},"
                + "{\"resource\":\"Issue\",\"field\":\"title\",\"code\":\"missing_field\"}]}"));

        ValidationException error =
                assertThrows(ValidationException.class, () -> http.post("/x", Map.of(), Void.class).block());

        assertEquals(List.of("plain", "text", "Issue title missing_field"), error.getErrors());
        assertTrue(error.getMessage().endsWith("[plain, text, Issue title missing_field]"));
    }

    @Test
    void handlesErrorBodiesThatAreNotJson() {
        stub("GET /x", aResponse().withStatus(404).withBody("<html>"));
        NotFoundException error = assertThrows(NotFoundException.class, () -> http.get("/x", User.class).block());
        assertEquals("", error.getGitHubMessage());
        assertNull(error.getDocumentationUrl());
        assertTrue(error.getErrors().isEmpty());
    }

    @Test
    void offersExceptionConstructorsForTests() {
        assertEquals(0, new HttpException("m").getStatusCode());
        assertEquals(401, new UnauthorizedException("m").getStatusCode());
        assertEquals(403, new ForbiddenException("m").getStatusCode());
        assertEquals(404, new NotFoundException("m").getStatusCode());
        assertEquals("m", new NotFoundException("m").getGitHubMessage());
    }

    @Test
    void exceptionsSurviveSerialization() throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        new ObjectOutputStream(bytes).writeObject(new NotFoundException("m"));
        Object copy = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray())).readObject();
        assertEquals(404, ((HttpException) copy).getStatusCode());
        assertEquals(List.of(), ((HttpException) copy).getErrors());
    }

    // Retries

    private static void stubFailuresThenSuccess(String request, ResponseDefinitionBuilder failure) {
        GITHUB.stubFor(on(request).inScenario("retry").whenScenarioStateIs(Scenario.STARTED)
                .willReturn(failure).willSetStateTo("second"));
        GITHUB.stubFor(on(request).inScenario("retry").whenScenarioStateIs("second")
                .willReturn(failure).willSetStateTo("third"));
        GITHUB.stubFor(on(request).inScenario("retry").whenScenarioStateIs("third").willReturn(json(200, USER)));
    }

    @Test
    void sendsTheRequestAgainAfterServerErrors() {
        stubFailuresThenSuccess("GET /user", json(502, ""));
        assertEquals("test-user", http.get("/user", User.class).block().getLogin());
        verifyRequests(3, "GET /user");
    }

    @Test
    void sendsTheRequestAgainAfterBrokenConnections() {
        stubFailuresThenSuccess("GET /user", aResponse().withFault(Fault.RANDOM_DATA_THEN_CLOSE));
        assertEquals("test-user", http.get("/user", User.class).block().getLogin());
    }

    @Test
    void failsWithTheOriginalErrorWhenRetriesAreUsedUp() {
        stub("GET /x", json(500, "{}"));
        HttpException error = assertThrows(HttpException.class, () -> http.get("/x", User.class).block());
        assertEquals(500, error.getStatusCode());
        verifyRequests(4, "GET /x");
    }

    @Test
    void neverRepeatsPostAfterServerErrors() {
        stub("POST /x", json(502, "{}"));
        assertThrows(HttpException.class, () -> http.post("/x", Map.of(), Void.class).block());
        verifyRequests(1, "POST /x");
    }

    @Test
    void retriesPostWhenTheServerCannotBeReached() throws IOException {
        int freePort;
        try (ServerSocket socket = new ServerSocket(0)) {
            freePort = socket.getLocalPort();
        }
        ReactiveHttpClient offline = newClient().baseUrl("http://localhost:" + freePort).maxRetries(2).build().http();
        Throwable error = assertThrows(Exception.class, () -> offline.post("/x", Map.of(), Void.class).block());
        assertInstanceOf(ConnectException.class, error.getCause());
    }

    @Test
    void repeatsPostOnlyIfItWasNeverSent() {
        assertTrue(ReactiveHttpClient.isRetryable("POST", new HttpConnectTimeoutException("")));
        assertFalse(ReactiveHttpClient.isRetryable("POST", new HttpTimeoutException("")));
        assertTrue(ReactiveHttpClient.isRetryable("GET", new HttpTimeoutException("")));
    }

    @Test
    void doesNotRetryProgrammingErrors() {
        assertThrows(IllegalArgumentException.class, () -> http.get("/a b", User.class).block());
    }

    // Rate limits

    @Test
    void waitsForRateLimitAndRepeatsEvenPost() {
        stubFailuresThenSuccess("POST /x", json(429, "{}").withHeader("Retry-After", "0"));
        assertEquals("test-user", http.post("/x", Map.of(), User.class).block().getLogin());
        verifyRequests(3, "POST /x");
    }

    @Test
    void continuesAtOnceWhenTheLimitHasAlreadyReset() {
        stubFailuresThenSuccess("GET /x", json(403, "{}")
                .withHeader("X-RateLimit-Remaining", "0").withHeader("X-RateLimit-Reset", "1000"));
        assertEquals("test-user", http.get("/x", User.class).block().getLogin());
    }

    @Test
    void failsAtOnceWhenTheRateLimitWaitIsTooLong() {
        long reset = Instant.now().plusSeconds(1800).getEpochSecond();
        stub("GET /x", json(403, "{\"message\":\"API rate limit exceeded\"}")
                .withHeader("X-RateLimit-Remaining", "0").withHeader("X-RateLimit-Reset", "" + reset));

        RateLimitException error = assertThrows(RateLimitException.class, () -> http.get("/x", User.class).block());

        assertTrue(error.getRetryAfter().compareTo(Duration.ofSeconds(1700)) > 0);
        assertTrue(error.getRetryAfter().compareTo(Duration.ofSeconds(1802)) < 0);
        verifyRequests(1, "GET /x");
    }

    @Test
    void recognizesSecondaryRateLimits() {
        ReactiveHttpClient impatient = newClient().maxRateLimitWait(Duration.ZERO).build().http();
        stub("GET /message", json(403, "{\"message\":\"You have exceeded a secondary rate limit.\"}")
                .withHeader("X-RateLimit-Remaining", "4000").withHeader("X-RateLimit-Reset", "1000"));
        stub("GET /header", json(403, "{}").withHeader("Retry-After", "30"));
        stub("GET /date", json(429, "{}").withHeader("Retry-After", "Fri, 31 Dec 2100 23:59:59 GMT"));

        for (String path : List.of("/message", "/date")) {
            RateLimitException error =
                    assertThrows(RateLimitException.class, () -> impatient.get(path, User.class).block());
            assertEquals(Duration.ofMinutes(1), error.getRetryAfter());
        }
        RateLimitException error =
                assertThrows(RateLimitException.class, () -> impatient.get("/header", User.class).block());
        assertEquals(Duration.ofSeconds(30), error.getRetryAfter());
    }

    // Redirects

    @Test
    void followsRedirectsOfRenamedRepositories() {
        stub("GET /old", aResponse().withStatus(301).withHeader("Location", "/new"));
        stub("GET /new", json(200, USER));
        assertEquals("test-user", http.get("/old", User.class).block().getLogin());
    }

    @Test
    void repeatsChangesOnlyForRedirectsThatKeepTheMethod() {
        stub("PATCH /old", aResponse().withStatus(307).withHeader("Location", "/new"));
        stub("PATCH /new", json(200, USER));
        assertEquals("test-user", http.patch("/old", Map.of("a", 1), User.class).block().getLogin());

        stub("PATCH /found", aResponse().withStatus(302).withHeader("Location", "/new"));
        assertThrows(HttpException.class, () -> http.patch("/found", Map.of(), User.class).block());
    }

    @ParameterizedTest
    @ValueSource(strings = {"http://localhost:%d", "http://127.0.0.1:%d"})
    void neverSendsTheTokenToAnotherHost(String otherHost) {
        WireMockServer storage = new WireMockServer(wireMockConfig().dynamicPort());
        storage.start();
        try {
            String target = String.format(otherHost, storage.port()) + "/file?signature=1";
            storage.stubFor(any(anyUrl()).willReturn(ok("data")));
            stub("GET /download", aResponse().withStatus(302).withHeader("Location", target));
            stub("PUT /upload", aResponse().withStatus(307).withHeader("Location", target));

            assertArrayEquals("data".getBytes(), http.getBytes("/download").block());
            assertThrows(HttpException.class, () -> http.put("/upload", Map.of(), Void.class).block());

            storage.verify(1, getRequestedFor(anyUrl()).withHeader("Authorization", absent()));
            assertEquals(1, storage.getAllServeEvents().size());
        } finally {
            storage.stop();
        }
    }

    @Test
    void neverSendsTheTokenOverAnotherScheme() {
        stub("PUT /x", aResponse().withStatus(308).withHeader("Location", "https://localhost:" + GITHUB.getPort()));
        assertThrows(HttpException.class, () -> http.put("/x", Map.of(), Void.class).block());
    }

    @Test
    void givesUpOnRedirectLoops() {
        stub("GET /loop", aResponse().withStatus(302).withHeader("Location", "/loop"));
        assertThrows(HttpException.class, () -> http.get("/loop", User.class).block());
        verifyRequests(6, "GET /loop");
    }

    @Test
    void reportsConflicts() {
        stub("PUT /x", json(409, "{}"));
        assertThrows(ConflictException.class, () -> http.put("/x", Map.of(), Void.class).block());
    }
}
