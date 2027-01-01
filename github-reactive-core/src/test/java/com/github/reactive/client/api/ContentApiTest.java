package com.github.reactive.client.api;

import com.github.reactive.client.testing.ApiTestBase;
import org.junit.jupiter.api.Test;

import static com.github.tomakehurst.wiremock.client.WireMock.anyUrl;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ContentApiTest extends ApiTestBase {

    @Test
    void getsFile() {
        var result = call(client.contents().getContents("o", "r", "docs/a b.md", "main"),
                "GET /repos/o/r/contents/docs/a%20b.md?ref=main",
                "{\"sha\":\"old\",\"encoding\":\"base64\",\"content\":\"SGVs\\nbG8=\"}");
        assertEquals("Hello", result.decodeText());
    }

    @Test
    void getsText() {
        stub("GET /repos/o/r/contents/docs/a%20b.md", json(200, "Héllo"));
        assertEquals("Héllo", client.contents().getText("o", "r", "docs/a b.md", null).block());
        GITHUB.verify(getRequestedFor(
                anyUrl())
                .withHeader("Accept", containing("raw")));
    }

    @Test
    void downloads() {
        stub("GET /repos/o/r/contents/docs/a%20b.md?ref=main", json(200, "abc"));
        assertArrayEquals(new byte[] {97, 98, 99}, client.contents().download("o", "r", "docs/a b.md", "main").block());
    }

    @Test
    void listsRootDirectory() {
        var result = list(client.contents().getDirectoryContents("o", "r", "", null), "/repos/o/r/contents",
                "[{\"type\":\"dir\",\"name\":\"src\"}]");
        assertEquals("src", result.get(0).getName());
    }

    @Test
    void listsDirectory() {
        var result = list(client.contents().getDirectoryContents("o", "r", "/src/main/", "dev"),
                "/repos/o/r/contents/src/main?ref=dev",
                "[{\"type\":\"dir\",\"name\":\"java\"}]");
        assertEquals("java", result.get(0).getName());
    }

    @Test
    void getsReadme() {
        var result = call(client.contents().getReadme("o", "r", null), "GET /repos/o/r/readme",
                "{\"sha\":\"old\",\"encoding\":\"base64\",\"content\":\"SGVs\\nbG8=\"}");
        assertEquals("Hello", result.decodeText());
    }

    @Test
    void createsFile() {
        var result = send(client.contents().createFile("o", "r", "docs/a b.md", "m", "Hello", null),
                "PUT /repos/o/r/contents/docs/a%20b.md", "{\"message\":\"m\",\"content\":\"SGVsbG8=\"}",
                "{\"content\":{\"sha\":\"new\"},\"commit\":{\"sha\":\"abc\"}}");
        assertEquals("abc", result.getCommit().getSha());
    }

    @Test
    void updatesFile() {
        var result = send(client.contents().updateFile("o", "r", "docs/a b.md", "m", "Hello", "old", "dev"),
                "PUT /repos/o/r/contents/docs/a%20b.md",
                "{\"message\":\"m\",\"content\":\"SGVsbG8=\",\"sha\":\"old\",\"branch\":\"dev\"}",
                "{\"content\":{\"sha\":\"new\"},\"commit\":{\"sha\":\"abc\"}}");
        assertEquals("new", result.getContent().getSha());
    }

    @Test
    void savesNewFile() {
        stub("GET /repos/o/r/contents/docs/a%20b.md", json(404, "{}"));
        var result = send(client.contents().saveFile("o", "r", "docs/a b.md", "m", "Hello", null),
                "PUT /repos/o/r/contents/docs/a%20b.md", "{\"message\":\"m\",\"content\":\"SGVsbG8=\"}",
                "{\"content\":{\"sha\":\"new\"},\"commit\":{\"sha\":\"abc\"}}");
        assertEquals("abc", result.getCommit().getSha());
    }

    @Test
    void savesExistingFile() {
        stub("GET /repos/o/r/contents/docs/a%20b.md?ref=dev", json(200,
                "{\"sha\":\"old\",\"encoding\":\"base64\",\"content\":\"SGVs\\nbG8=\"}"));
        var result = send(client.contents().saveFile("o", "r", "docs/a b.md", "m", "Hello", "dev"),
                "PUT /repos/o/r/contents/docs/a%20b.md",
                "{\"message\":\"m\",\"content\":\"SGVsbG8=\",\"sha\":\"old\",\"branch\":\"dev\"}",
                "{\"content\":{\"sha\":\"new\"},\"commit\":{\"sha\":\"abc\"}}");
        assertEquals("abc", result.getCommit().getSha());
    }

    @Test
    void deletesFile() {
        var result = send(client.contents().deleteFile("o", "r", "docs/a b.md", "m", "old", null),
                "DELETE /repos/o/r/contents/docs/a%20b.md", "{\"message\":\"m\",\"sha\":\"old\"}",
                "{\"content\":null,\"commit\":{\"sha\":\"abc\"}}");
        assertEquals("abc", result.getCommit().getSha());
    }
}
