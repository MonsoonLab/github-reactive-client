package com.github.reactive.client.http;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ApiPathTest {

    @Test
    void encodesSegmentsAndQuery() {
        assertEquals("/repos/o/a%2Fb/1?q=c%2B%2B%20%26%20java&page=2",
                ApiPath.of("repos", "o", "a/b", 1)
                        .query("q", "c++ & java").query("x", null).query("page", 2).toString());
    }

    @Test
    void keepsSlashesInSubPath() {
        assertEquals("/contents/src/a%20b.txt", ApiPath.of("contents").subPath("/src/a b.txt/").toString());
        assertEquals("/contents", ApiPath.of("contents").subPath("").toString());
        assertEquals("/contents", ApiPath.of("contents").subPath(null).toString());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", ".", ".."})
    void rejectsSegmentsThatWouldReachAnotherEndpoint(String segment) {
        assertThrows(IllegalArgumentException.class, () -> ApiPath.of("repos", segment));
    }

    @Test
    void rejectsParentDirectoryInSubPath() {
        ApiPath path = ApiPath.of("contents");
        assertThrows(IllegalArgumentException.class, () -> path.subPath("docs/../../issues"));
    }
}
