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

class OrganizationApiTest extends ApiTestBase {

    @Test
    void gets() {
        var result = call(client.organizations().get("g"), "GET /orgs/g",
                "{\"login\":\"g\",\"description\":\"d\"}");
        assertEquals("d", result.getDescription());
    }

    @Test
    void updates() {
        var result = send(client.organizations().update("g", Map.of("blog", "b")),
                "PATCH /orgs/g", "{\"blog\":\"b\"}",
                "{\"login\":\"g\"}");
        assertEquals("g", result.getLogin());
    }

    @Test
    void listsMembers() {
        var result = list(client.organizations().listMembers("g"), "/orgs/g/members",
                "[{\"login\":\"u\"}]");
        assertEquals("u", result.get(0).getLogin());
    }

    @Test
    void checksMembership() {
        stub("GET /orgs/g/members/u", aResponse().withStatus(204));
        assertTrue(client.organizations().checkMembership("g", "u").block());
        stub("GET /orgs/g/members/u", json(404, "{}"));
        assertFalse(client.organizations().checkMembership("g", "u").block());
        stub("GET /orgs/g/members/u", json(401, "{}"));
        assertThrows(UnauthorizedException.class, client.organizations().checkMembership("g", "u")::block);
    }

    @Test
    void listsForAuthenticatedUser() {
        var result = list(client.organizations().listForAuthenticatedUser(), "/user/orgs",
                "[{\"login\":\"u\"}]");
        assertEquals("u", result.get(0).getLogin());
    }

    @Test
    void listsForUser() {
        var result = list(client.organizations().listForUser("u"), "/users/u/orgs",
                "[{\"login\":\"u\"}]");
        assertEquals("u", result.get(0).getLogin());
    }
}
