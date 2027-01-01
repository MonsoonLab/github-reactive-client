package com.github.reactive.client.examples;

import com.github.reactive.client.api.GitHubClient;

/** Reads details, commits and the README of a repository. */
final class QuickStart {

    private QuickStart() {
    }

    static void run(GitHubClient client, String owner, String repo) {
        // block() waits for the result. That is fine in a command line program, but not inside reactive code.
        var repository = client.repositories().get(owner, repo).block();
        System.out.println(repository.getFullName() + " has " + repository.getStargazersCount() + " stars");

        // Lists load further pages on demand, and take(5) stops them.
        client.commits().list(owner, repo)
                .take(5)
                .doOnNext(commit -> System.out.println(commit.getSha() + " " + commit.getMessage()))
                .blockLast();

        client.contents().getReadme(owner, repo, null)
                .doOnNext(readme -> System.out.println(readme.getPath() + ": " + readme.decodeText().length()
                        + " characters"))
                .block();

        client.rateLimit()
                .doOnNext(limit -> System.out.println(limit.getRate().getRemaining() + " requests left"))
                .block();
    }
}
