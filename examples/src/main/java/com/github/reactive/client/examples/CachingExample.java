package com.github.reactive.client.examples;

import com.github.reactive.client.api.GitHubClient;

import java.util.concurrent.TimeUnit;

/** Measures the effect of the cache. Set GITHUB_CACHE_ENABLED=true, or call enableCache(true) on the builder. */
final class CachingExample {

    private CachingExample() {
    }

    static void run(GitHubClient client, String owner, String repo) {
        System.out.println("First request:  " + measure(client, owner, repo) + " ms");
        System.out.println("Second request: " + measure(client, owner, repo) + " ms");
        client.clearCache().block();
        System.out.println("After clearing: " + measure(client, owner, repo) + " ms");
    }

    private static long measure(GitHubClient client, String owner, String repo) {
        long start = System.nanoTime();
        client.repositories().get(owner, repo).block();
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
    }
}
