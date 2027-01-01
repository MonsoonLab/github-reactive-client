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

class RepositoryApiTest extends ApiTestBase {

    @Test
    void gets() {
        var result = call(client.repositories().get("o", "r"), "GET /repos/o/r",
                "{\"id\":1,\"name\":\"r\",\"full_name\":\"o/r\"}");
        assertEquals("o/r", result.getFullName());
    }

    @Test
    void getsById() {
        var result = call(client.repositories().getById(1L), "GET /repositories/1",
                "{\"id\":1,\"name\":\"r\",\"full_name\":\"o/r\"}");
        assertEquals(1L, result.getId());
    }

    @Test
    void listsByUser() {
        var result = list(client.repositories().listByUser("u"), "/users/u/repos",
                "[{\"id\":1,\"name\":\"r\",\"full_name\":\"o/r\"}]");
        assertEquals("r", result.get(0).getName());
    }

    @Test
    void listsByOrganization() {
        var result = list(client.repositories().listByOrganization("g"), "/orgs/g/repos",
                "[{\"id\":1,\"name\":\"r\",\"full_name\":\"o/r\"}]");
        assertEquals("r", result.get(0).getName());
    }

    @Test
    void listsForAuthenticatedUser() {
        var result = list(client.repositories().listForAuthenticatedUser(), "/user/repos",
                "[{\"id\":1,\"name\":\"r\",\"full_name\":\"o/r\"}]");
        assertEquals("r", result.get(0).getName());
    }

    @Test
    void listsForAuthenticatedUserWithFilters() {
        var result = list(client.repositories().listForAuthenticatedUser("owner", "pushed", "desc"),
                "/user/repos?type=owner&sort=pushed&direction=desc",
                "[{\"id\":1,\"name\":\"r\",\"full_name\":\"o/r\"}]");
        assertEquals("r", result.get(0).getName());
    }

    @Test
    void listsAll() {
        var result = list(client.repositories().listAll(5L), "/repositories?since=5",
                "[{\"id\":1,\"name\":\"r\",\"full_name\":\"o/r\"}]");
        assertEquals("r", result.get(0).getName());
    }

    @Test
    void creates() {
        var result = send(client.repositories().create("r"),
                "POST /user/repos", "{\"name\":\"r\"}",
                "{\"id\":1,\"name\":\"r\",\"full_name\":\"o/r\"}");
        assertEquals("r", result.getName());
    }

    @Test
    void createsWithOptions() {
        var result = send(client.repositories().create("r", Map.of("private", true)),
                "POST /user/repos", "{\"name\":\"r\",\"private\":true}",
                "{\"id\":1,\"name\":\"r\",\"full_name\":\"o/r\"}");
        assertEquals("r", result.getName());
    }

    @Test
    void createsForOrganization() {
        var result = send(client.repositories().createForOrganization("g", "r", Map.of("private", true)),
                "POST /orgs/g/repos", "{\"name\":\"r\",\"private\":true}",
                "{\"id\":1,\"name\":\"r\",\"full_name\":\"o/r\"}");
        assertEquals("r", result.getName());
    }

    @Test
    void updates() {
        var result = send(client.repositories().update("o", "r", Map.of("description", "d")),
                "PATCH /repos/o/r", "{\"description\":\"d\"}",
                "{\"id\":1,\"name\":\"r\",\"full_name\":\"o/r\"}");
        assertEquals("r", result.getName());
    }

    @Test
    void deletes() {
        run(client.repositories().delete("o", "r"), "DELETE /repos/o/r");
    }

    @Test
    void listsForks() {
        var result = list(client.repositories().listForks("o", "r"), "/repos/o/r/forks",
                "[{\"id\":1,\"name\":\"r\",\"full_name\":\"o/r\"}]");
        assertEquals("r", result.get(0).getName());
    }

    @Test
    void forks() {
        var result = call(client.repositories().fork("o", "r"), "POST /repos/o/r/forks",
                "{\"id\":1,\"name\":\"r\",\"full_name\":\"o/r\"}");
        assertEquals("r", result.getName());
    }

    @Test
    void listsLanguages() {
        stub("GET /repos/o/r/languages", json(200, "{\"Java\":20,\"Shell\":3}"));
        assertEquals(List.of("Java", "Shell"), client.repositories().listLanguages("o", "r").collectList().block());
        assertEquals(Map.of("Java", 20L, "Shell", 3L), client.repositories().getLanguages("o", "r").block());
    }

    @Test
    void listsTags() {
        assertEquals(List.of("v1"), list(client.repositories().listTags("o", "r"), "/repos/o/r/tags",
                "[{\"name\":\"v1\"}]"));
    }

    @Test
    void listsBranches() {
        assertEquals(List.of("main"),
                list(client.repositories().listBranches("o", "r"), "/repos/o/r/branches", "[{\"name\":\"main\"}]"));
    }

    @Test
    void listsContributors() {
        var result = list(client.repositories().listContributors("o", "r"), "/repos/o/r/contributors",
                "[{\"login\":\"u\"}]");
        assertEquals("u", result.get(0).getLogin());
    }

    @Test
    void listsTopics() {
        stub("GET /repos/o/r", json(200, "{\"topics\":[\"java\",\"api\"]}"));
        assertEquals(List.of("java", "api"), client.repositories().listTopics("o", "r").collectList().block());
    }

    @Test
    void replacesTopics() {
        run(client.repositories().replaceTopics("o", "r", List.of("java")), "PUT /repos/o/r/topics",
                "{\"names\":[\"java\"]}");
    }

    @Test
    void stars() {
        run(client.repositories().star("o", "r"), "PUT /user/starred/o/r");
    }

    @Test
    void unstars() {
        run(client.repositories().unstar("o", "r"), "DELETE /user/starred/o/r");
    }

    @Test
    void tellsWhetherStarred() {
        stub("GET /user/starred/o/r", aResponse().withStatus(204));
        assertTrue(client.repositories().isStarred("o", "r").block());
        stub("GET /user/starred/o/r", json(404, "{}"));
        assertFalse(client.repositories().isStarred("o", "r").block());
        stub("GET /user/starred/o/r", json(401, "{}"));
        assertThrows(UnauthorizedException.class, client.repositories().isStarred("o", "r")::block);
    }
}
