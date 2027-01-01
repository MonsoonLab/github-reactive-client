package com.github.reactive.client.api;

import com.github.reactive.client.testing.ApiTestBase;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ReleaseApiTest extends ApiTestBase {

    @Test
    void lists() {
        var result = list(client.releases().list("o", "r"), "/repos/o/r/releases",
                "[{\"id\":5,\"tag_name\":\"v1\",\"assets\":[{\"id\":6,\"name\":\"a.zip\"}]}]");
        assertEquals("v1", result.get(0).getTagName());
    }

    @Test
    void gets() {
        var result = call(client.releases().get("o", "r", 5L), "GET /repos/o/r/releases/5",
                "{\"id\":5,\"tag_name\":\"v1\",\"assets\":[{\"id\":6,\"name\":\"a.zip\"}]}");
        assertEquals("a.zip", result.getAssets().get(0).getName());
    }

    @Test
    void getsLatest() {
        var result = call(client.releases().getLatest("o", "r"), "GET /repos/o/r/releases/latest",
                "{\"id\":5,\"tag_name\":\"v1\",\"assets\":[{\"id\":6,\"name\":\"a.zip\"}]}");
        assertEquals(5L, result.getId());
    }

    @Test
    void getsByTag() {
        var result = call(client.releases().getByTag("o", "r", "v1"), "GET /repos/o/r/releases/tags/v1",
                "{\"id\":5,\"tag_name\":\"v1\",\"assets\":[{\"id\":6,\"name\":\"a.zip\"}]}");
        assertEquals(5L, result.getId());
    }

    @Test
    void creates() {
        var result = send(client.releases().create("o", "r", "v1", "n", null),
                "POST /repos/o/r/releases", "{\"tag_name\":\"v1\",\"name\":\"n\"}",
                "{\"id\":5,\"tag_name\":\"v1\",\"assets\":[{\"id\":6,\"name\":\"a.zip\"}]}");
        assertEquals(5L, result.getId());
    }

    @Test
    void updates() {
        var result = send(client.releases().update("o", "r", 5L, Map.of("draft", false)),
                "PATCH /repos/o/r/releases/5", "{\"draft\":false}",
                "{\"id\":5,\"tag_name\":\"v1\",\"assets\":[{\"id\":6,\"name\":\"a.zip\"}]}");
        assertEquals(5L, result.getId());
    }

    @Test
    void deletes() {
        run(client.releases().delete("o", "r", 5L), "DELETE /repos/o/r/releases/5");
    }

    @Test
    void downloadsAsset() {
        stub("GET /repos/o/r/releases/assets/6", json(200, "abc"));
        assertArrayEquals(new byte[] {97, 98, 99}, client.releases().downloadAsset("o", "r", 6L).block());
    }
}
