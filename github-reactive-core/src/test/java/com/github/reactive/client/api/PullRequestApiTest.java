package com.github.reactive.client.api;

import com.github.reactive.client.http.ReactiveHttpClient.UnauthorizedException;
import com.github.reactive.client.testing.ApiTestBase;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PullRequestApiTest extends ApiTestBase {

    @Test
    void gets() {
        var result = call(client.pullRequests().get("o", "r", 7), "GET /repos/o/r/pulls/7",
                "{\"number\":7,\"head\":{\"ref\":\"dev\"},\"base\":{\"ref\":\"main\"}}");
        assertEquals("dev", result.getHead().getRef());
    }

    @Test
    void lists() {
        var result = list(client.pullRequests().list("o", "r"), "/repos/o/r/pulls",
                "[{\"number\":7,\"head\":{\"ref\":\"dev\"},\"base\":{\"ref\":\"main\"}}]");
        assertEquals("main", result.get(0).getBase().getRef());
    }

    @Test
    void listsWithFilters() {
        var result = list(client.pullRequests().list("o", "r", "all", "o:dev", "main", "created", "desc"),
                "/repos/o/r/pulls?state=all&head=o%3Adev&base=main&sort=created&direction=desc",
                "[{\"number\":7,\"head\":{\"ref\":\"dev\"},\"base\":{\"ref\":\"main\"}}]");
        assertEquals(7, result.get(0).getNumber());
    }

    @Test
    void creates() {
        var result = send(client.pullRequests().create("o", "r", "t", "dev", "main", "b"),
                "POST /repos/o/r/pulls", "{\"title\":\"t\",\"head\":\"dev\",\"base\":\"main\",\"body\":\"b\"}",
                "{\"number\":7,\"head\":{\"ref\":\"dev\"},\"base\":{\"ref\":\"main\"}}");
        assertEquals(7, result.getNumber());
    }

    @Test
    void createsFromMap() {
        var result = send(client.pullRequests().create("o", "r", Map.of("title", "t", "draft", true)),
                "POST /repos/o/r/pulls", "{\"title\":\"t\",\"draft\":true}",
                "{\"number\":7,\"head\":{\"ref\":\"dev\"},\"base\":{\"ref\":\"main\"}}");
        assertEquals(7, result.getNumber());
    }

    @Test
    void updates() {
        var result = send(client.pullRequests().update("o", "r", 7, Map.of("title", "t")),
                "PATCH /repos/o/r/pulls/7", "{\"title\":\"t\"}",
                "{\"number\":7,\"head\":{\"ref\":\"dev\"},\"base\":{\"ref\":\"main\"}}");
        assertEquals(7, result.getNumber());
    }

    @Test
    void mergesAndFetchesNewState() {
        stub("GET /repos/o/r/pulls/7", json(200, "{\"merged\":true}"));
        var result = send(client.pullRequests().merge("o", "r", 7, "m"),
                "PUT /repos/o/r/pulls/7/merge", "{\"commit_message\":\"m\",\"merge_method\":\"merge\"}",
                "{\"merged\":true}");
        assertEquals(true, result.getMerged());
    }

    @Test
    void mergesWithMethod() {
        var result = send(client.pullRequests().merge("o", "r", 7, null, "squash"),
                "PUT /repos/o/r/pulls/7/merge", "{\"merge_method\":\"squash\"}",
                "{\"merged\":true,\"sha\":\"abc\"}");
        assertEquals("abc", result.getSha());
    }

    @Test
    void tellsWhetherMerged() {
        stub("GET /repos/o/r/pulls/7/merge", aResponse().withStatus(204));
        assertTrue(client.pullRequests().isMerged("o", "r", 7).block());
        stub("GET /repos/o/r/pulls/7/merge", json(404, "{}"));
        assertFalse(client.pullRequests().isMerged("o", "r", 7).block());
        stub("GET /repos/o/r/pulls/7/merge", json(401, "{}"));
        assertThrows(UnauthorizedException.class, client.pullRequests().isMerged("o", "r", 7)::block);
    }

    @Test
    void closes() {
        stub("PATCH /repos/o/r/pulls/7", json(200, "{}"));
        run(client.pullRequests().close("o", "r", 7), "PATCH /repos/o/r/pulls/7",
                "{\"state\":\"closed\"}");
    }

    @Test
    void listsFiles() {
        var result = list(client.pullRequests().listFiles("o", "r", 7), "/repos/o/r/pulls/7/files",
                "[{\"filename\":\"a.txt\",\"status\":\"added\"}]");
        assertEquals("a.txt", result.get(0).getFilename());
    }

    @Test
    void listsCommits() {
        var result = list(client.pullRequests().listCommits("o", "r", 7), "/repos/o/r/pulls/7/commits",
                "[{\"sha\":\"abc\"}]");
        assertEquals("abc", result.get(0).getSha());
    }

    @Test
    void listsReviews() {
        var result = list(client.pullRequests().listReviews("o", "r", 7), "/repos/o/r/pulls/7/reviews",
                "[{\"state\":\"APPROVED\"}]");
        assertEquals("APPROVED", result.get(0).getState());
    }

    @Test
    void createsReview() {
        var result = send(client.pullRequests().createReview("o", "r", 7, "APPROVE", null),
                "POST /repos/o/r/pulls/7/reviews", "{\"event\":\"APPROVE\"}",
                "{\"id\":1}");
        assertEquals(1L, result.getId());
    }

    @Test
    void listsReviewComments() {
        var result = list(client.pullRequests().listReviewComments("o", "r", 7), "/repos/o/r/pulls/7/comments",
                "[{\"path\":\"a.txt\",\"line\":3}]");
        assertEquals(3, result.get(0).getLine());
    }

    @Test
    void requestsReviewers() {
        var result = send(client.pullRequests().requestReviewers("o", "r", 7, List.of("u")),
                "POST /repos/o/r/pulls/7/requested_reviewers", "{\"reviewers\":[\"u\"]}",
                "{\"number\":7,\"head\":{\"ref\":\"dev\"},\"base\":{\"ref\":\"main\"}}");
        assertEquals(7, result.getNumber());
    }
}
