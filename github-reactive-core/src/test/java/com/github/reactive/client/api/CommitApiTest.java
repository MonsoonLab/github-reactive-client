package com.github.reactive.client.api;

import com.github.reactive.client.testing.ApiTestBase;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CommitApiTest extends ApiTestBase {

    @Test
    void gets() {
        var result = call(client.commits().get("o", "r", "abc"), "GET /repos/o/r/commits/abc",
                "{\"sha\":\"abc\",\"commit\":{\"message\":\"m\",\"author\":{\"date\":\"2024-01-31T10:00:00Z\"}}}");
        assertEquals("m", result.getMessage());
    }

    @Test
    void lists() {
        var result = list(client.commits().list("o", "r"), "/repos/o/r/commits",
                "[{\"sha\":\"abc\",\"commit\":{\"message\":\"m\",\"author\":{\"date\":\"2024-01-31T10:00:00Z\"}}}]");
        assertEquals(Instant.parse("2024-01-31T10:00:00Z"), result.get(0).getCommit().getAuthor().getDate());
    }

    @Test
    void listsWithFilters() {
        var result = list(client.commits().list("o", "r", "main", "src/a", "u", "2024-01-01", "2024-02-01"),
                "/repos/o/r/commits?sha=main&path=src%2Fa&author=u&since=2024-01-01&until=2024-02-01",
                "[{\"sha\":\"abc\",\"commit\":{\"message\":\"m\",\"author\":{\"date\":\"2024-01-31T10:00:00Z\"}}}]");
        assertEquals("abc", result.get(0).getSha());
    }

    @Test
    void compares() {
        var result = call(client.commits().compare("o", "r", "main", "feature/x"),
                "GET /repos/o/r/compare/main...feature%2Fx",
                "{\"ahead_by\":2}");
        assertEquals(2, result.getAheadBy());
    }

    @Test
    void getsCombinedStatus() {
        var result = call(client.commits().getCombinedStatus("o", "r", "main"), "GET /repos/o/r/commits/main/status",
                "{\"state\":\"success\",\"statuses\":[{\"context\":\"ci\"}]}");
        assertEquals("ci", result.getStatuses().get(0).getContext());
    }

    @Test
    void createsStatus() {
        var result = send(client.commits().createStatus("o", "r", "abc", "success", "ci", null, "https://ci"),
                "POST /repos/o/r/statuses/abc",
                "{\"state\":\"success\",\"context\":\"ci\",\"target_url\":\"https://ci\"}",
                "{\"id\":1}");
        assertEquals(1L, result.getId());
    }
}
