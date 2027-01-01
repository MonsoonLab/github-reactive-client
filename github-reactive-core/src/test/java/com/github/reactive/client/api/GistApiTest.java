package com.github.reactive.client.api;

import com.github.reactive.client.http.ReactiveHttpClient.UnauthorizedException;
import com.github.reactive.client.testing.ApiTestBase;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GistApiTest extends ApiTestBase {

    @Test
    void gets() {
        var result = call(client.gists().get("a1"), "GET /gists/a1",
                "{\"id\":\"a1\",\"public\":true,\"files\":{\"a.txt\":{\"content\":\"x\"}}}");
        assertEquals("x", result.getFiles().get("a.txt").getContent());
    }

    @Test
    void listsPublic() {
        var result = list(client.gists().listPublic(), "/gists/public",
                "[{\"id\":\"a1\",\"public\":true,\"files\":{\"a.txt\":{\"content\":\"x\"}}}]");
        assertEquals("a1", result.get(0).getId());
    }

    @Test
    void listsForUser() {
        var result = list(client.gists().listForUser("u"), "/users/u/gists",
                "[{\"id\":\"a1\",\"public\":true,\"files\":{\"a.txt\":{\"content\":\"x\"}}}]");
        assertEquals("a1", result.get(0).getId());
    }

    @Test
    void listsForAuthenticatedUser() {
        var result = list(client.gists().listForAuthenticatedUser(), "/gists",
                "[{\"id\":\"a1\",\"public\":true,\"files\":{\"a.txt\":{\"content\":\"x\"}}}]");
        assertEquals("a1", result.get(0).getId());
    }

    @Test
    void listsStarred() {
        var result = list(client.gists().listStarred(), "/gists/starred",
                "[{\"id\":\"a1\",\"public\":true,\"files\":{\"a.txt\":{\"content\":\"x\"}}}]");
        assertEquals("a1", result.get(0).getId());
    }

    @Test
    void creates() {
        var result = send(client.gists().create("d", true, Map.of("a.txt", "x")),
                "POST /gists", "{\"description\":\"d\",\"public\":true,\"files\":{\"a.txt\":{\"content\":\"x\"}}}",
                "{\"id\":\"a1\",\"public\":true,\"files\":{\"a.txt\":{\"content\":\"x\"}}}");
        assertEquals(true, result.getIsPublic());
    }

    @Test
    void updates() {
        var result = send(client.gists().update("a1", Map.of("description", "d")),
                "PATCH /gists/a1", "{\"description\":\"d\"}",
                "{\"id\":\"a1\",\"public\":true,\"files\":{\"a.txt\":{\"content\":\"x\"}}}");
        assertEquals("a1", result.getId());
    }

    @Test
    void deletes() {
        run(client.gists().delete("a1"), "DELETE /gists/a1");
    }

    @Test
    void stars() {
        run(client.gists().star("a1"), "PUT /gists/a1/star");
    }

    @Test
    void unstars() {
        run(client.gists().unstar("a1"), "DELETE /gists/a1/star");
    }

    @Test
    void tellsWhetherStarred() {
        stub("GET /gists/a1/star", aResponse().withStatus(204));
        assertTrue(client.gists().checkStarred("a1").block());
        stub("GET /gists/a1/star", json(404, "{}"));
        assertFalse(client.gists().checkStarred("a1").block());
        stub("GET /gists/a1/star", json(401, "{}"));
        assertThrows(UnauthorizedException.class, client.gists().checkStarred("a1")::block);
    }
}
