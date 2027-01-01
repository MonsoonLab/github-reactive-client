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

class UserApiTest extends ApiTestBase {

    @Test
    void gets() {
        var result = call(client.users().get("u"), "GET /users/u",
                "{\"login\":\"u\"}");
        assertEquals("u", result.getLogin());
    }

    @Test
    void getsAuthenticated() {
        var result = call(client.users().getAuthenticated(), "GET /user",
                "{\"login\":\"u\"}");
        assertEquals("u", result.getLogin());
    }

    @Test
    void updates() {
        var result = send(client.users().update(Map.of("bio", "b")),
                "PATCH /user", "{\"bio\":\"b\"}",
                "{\"login\":\"u\"}");
        assertEquals("u", result.getLogin());
    }

    @Test
    void listsFollowers() {
        var result = list(client.users().listFollowers("u"), "/users/u/followers",
                "[{\"login\":\"u\"}]");
        assertEquals("u", result.get(0).getLogin());
    }

    @Test
    void listsFollowing() {
        var result = list(client.users().listFollowing("u"), "/users/u/following",
                "[{\"login\":\"u\"}]");
        assertEquals("u", result.get(0).getLogin());
    }

    @Test
    void tellsWhetherFollowing() {
        stub("GET /users/u/following/v", aResponse().withStatus(204));
        assertTrue(client.users().checkFollowing("u", "v").block());
        stub("GET /users/u/following/v", json(404, "{}"));
        assertFalse(client.users().checkFollowing("u", "v").block());
        stub("GET /users/u/following/v", json(401, "{}"));
        assertThrows(UnauthorizedException.class, client.users().checkFollowing("u", "v")::block);
    }

    @Test
    void follows() {
        run(client.users().follow("u"), "PUT /user/following/u");
    }

    @Test
    void unfollows() {
        run(client.users().unfollow("u"), "DELETE /user/following/u");
    }

    @Test
    void listsAll() {
        var result = list(client.users().listAll(null), "/users",
                "[{\"login\":\"u\"}]");
        assertEquals("u", result.get(0).getLogin());
    }
}
