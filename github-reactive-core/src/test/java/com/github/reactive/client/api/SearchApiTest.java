package com.github.reactive.client.api;

import com.github.reactive.client.testing.ApiTestBase;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class SearchApiTest extends ApiTestBase {

    @Test
    void repositories() {
        var result = call(client.search().repositories("a b c++", "s", "desc"),
                "GET /search/repositories?q=a%20b%20c%2B%2B&sort=s&order=desc",
                "{\"total_count\":1,\"incomplete_results\":false,\"items\":[{\"name\":\"r\"}]}");
        assertEquals(1, result.getTotalCount());
        assertFalse(result.getIncompleteResults());
        assertEquals("r", result.getItems().get(0).getName());
    }

    @Test
    void streamsRepositories() {
        var result = list(client.search().allRepositories("q", null, null), "/search/repositories?q=q",
                "{\"total_count\":1,\"incomplete_results\":false,\"items\":[{\"name\":\"r\"}]}");
        assertEquals("r", result.get(0).getName());
    }

    @Test
    void code() {
        var result = call(client.search().code("a b c++", "s", "desc"),
                "GET /search/code?q=a%20b%20c%2B%2B&sort=s&order=desc",
                "{\"total_count\":1,\"incomplete_results\":false,\"items\":[{\"path\":\"a\"}]}");
        assertEquals(1, result.getTotalCount());
        assertFalse(result.getIncompleteResults());
        assertEquals("a", result.getItems().get(0).getPath());
    }

    @Test
    void streamsCode() {
        var result = list(client.search().allCode("q", null, null), "/search/code?q=q",
                "{\"total_count\":1,\"incomplete_results\":false,\"items\":[{\"path\":\"a\"}]}");
        assertEquals("a", result.get(0).getPath());
    }

    @Test
    void issues() {
        var result = call(client.search().issues("a b c++", "s", "desc"),
                "GET /search/issues?q=a%20b%20c%2B%2B&sort=s&order=desc",
                "{\"total_count\":1,\"incomplete_results\":false,\"items\":[{\"number\":7}]}");
        assertEquals(1, result.getTotalCount());
        assertFalse(result.getIncompleteResults());
        assertEquals(7, result.getItems().get(0).getNumber());
    }

    @Test
    void streamsIssues() {
        var result = list(client.search().allIssues("q", null, null), "/search/issues?q=q",
                "{\"total_count\":1,\"incomplete_results\":false,\"items\":[{\"number\":7}]}");
        assertEquals(7, result.get(0).getNumber());
    }

    @Test
    void users() {
        var result = call(client.search().users("a b c++", "s", "desc"),
                "GET /search/users?q=a%20b%20c%2B%2B&sort=s&order=desc",
                "{\"total_count\":1,\"incomplete_results\":false,\"items\":[{\"login\":\"u\"}]}");
        assertEquals(1, result.getTotalCount());
        assertFalse(result.getIncompleteResults());
        assertEquals("u", result.getItems().get(0).getLogin());
    }

    @Test
    void streamsUsers() {
        var result = list(client.search().allUsers("q", null, null), "/search/users?q=q",
                "{\"total_count\":1,\"incomplete_results\":false,\"items\":[{\"login\":\"u\"}]}");
        assertEquals("u", result.get(0).getLogin());
    }

    @Test
    void commits() {
        var result = call(client.search().commits("a b c++", "s", "desc"),
                "GET /search/commits?q=a%20b%20c%2B%2B&sort=s&order=desc",
                "{\"total_count\":1,\"incomplete_results\":false,\"items\":[{\"sha\":\"abc\"}]}");
        assertEquals(1, result.getTotalCount());
        assertFalse(result.getIncompleteResults());
        assertEquals("abc", result.getItems().get(0).getSha());
    }

    @Test
    void streamsCommits() {
        var result = list(client.search().allCommits("q", null, null), "/search/commits?q=q",
                "{\"total_count\":1,\"incomplete_results\":false,\"items\":[{\"sha\":\"abc\"}]}");
        assertEquals("abc", result.get(0).getSha());
    }
}
