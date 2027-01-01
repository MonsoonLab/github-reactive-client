package com.github.reactive.client.examples;

import com.github.reactive.client.api.GitHubClient;
import reactor.core.publisher.Mono;

/** Combines several requests without blocking in between. */
final class CompositionExample {

    private CompositionExample() {
    }

    static void run(GitHubClient client, String owner, String repo) {
        // Independent requests run in parallel.
        Mono.zip(
                        client.repositories().get(owner, repo),
                        client.repositories().listLanguages(owner, repo).collectList(),
                        client.issues().list(owner, repo).filter(issue -> !issue.isPullRequest()).count())
                .map(all -> all.getT1().getName() + " uses " + all.getT2() + " and has " + all.getT3() + " open issues")
                .doOnNext(System.out::println)
                .block();

        // One request for each item of a list, with at most three at a time. Results keep the order of the list.
        client.pullRequests().list(owner, repo)
                .take(10)
                .flatMapSequential(pull -> client.pullRequests().get(owner, repo, pull.getNumber()), 3)
                .map(pull -> "#" + pull.getNumber() + " +" + pull.getAdditions() + " -" + pull.getDeletions())
                .doOnNext(System.out::println)
                .blockLast();
    }
}
