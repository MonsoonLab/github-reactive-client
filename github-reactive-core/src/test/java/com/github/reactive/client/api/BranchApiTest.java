package com.github.reactive.client.api;

import com.github.reactive.client.testing.ApiTestBase;
import org.junit.jupiter.api.Test;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class BranchApiTest extends ApiTestBase {

    @Test
    void lists() {
        var result = list(client.branches().list("o", "r"), "/repos/o/r/branches",
                "[{\"name\":\"main\",\"protected\":true}]");
        assertEquals(true, result.get(0).getIsProtected());
    }

    @Test
    void getsNameWithSlash() {
        var result = call(client.branches().get("o", "r", "feature/x"), "GET /repos/o/r/branches/feature%2Fx",
                "{\"name\":\"feature/x\",\"commit\":{\"sha\":\"abc\"}}");
        assertEquals("abc", result.getCommit().getSha());
    }

    @Test
    void creates() {
        var result = send(client.branches().create("o", "r", "feature/x", "abc"),
                "POST /repos/o/r/git/refs", "{\"ref\":\"refs/heads/feature/x\",\"sha\":\"abc\"}",
                "{\"ref\":\"refs/heads/feature/x\"}");
        assertEquals("refs/heads/feature/x", result.getRef());
    }

    @Test
    void createsFromBranch() {
        stub("GET /repos/o/r/branches/main", json(200, "{\"commit\":{\"sha\":\"abc\"}}"));
        var result = send(client.branches().createFrom("o", "r", "dev", "main"),
                "POST /repos/o/r/git/refs", "{\"ref\":\"refs/heads/dev\",\"sha\":\"abc\"}",
                "{\"object\":{\"sha\":\"abc\",\"type\":\"commit\"}}");
        assertEquals("abc", result.getObject().getSha());
    }

    @Test
    void deletes() {
        run(client.branches().delete("o", "r", "feature/x"), "DELETE /repos/o/r/git/refs/heads/feature/x");
    }

    @Test
    void renames() {
        var result = send(client.branches().rename("o", "r", "a", "b"),
                "POST /repos/o/r/branches/a/rename", "{\"new_name\":\"b\"}",
                "{\"name\":\"b\"}");
        assertEquals("b", result.getName());
    }

    @Test
    void merges() {
        var result = send(client.branches().merge("o", "r", "main", "dev", null),
                "POST /repos/o/r/merges", "{\"base\":\"main\",\"head\":\"dev\"}",
                "{\"sha\":\"abc\"}");
        assertEquals("abc", result.getSha());
    }

    @Test
    void mergesNothing() {
        stub("POST /repos/o/r/merges", aResponse().withStatus(204));
        assertNull(client.branches().merge("o", "r", "main", "dev", "m").block());
    }
}
