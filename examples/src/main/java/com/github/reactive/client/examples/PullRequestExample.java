package com.github.reactive.client.examples;

import com.github.reactive.client.api.GitHubClient;

/** Creates a branch, a file and a pull request. Then closes the pull request and deletes the branch. */
final class PullRequestExample {
    private static final String BRANCH = "github-reactive-client-example";

    private PullRequestExample() {
    }

    static void run(GitHubClient client, String owner, String repo) {
        var repository = client.repositories().get(owner, repo).block();
        String base = repository.getDefaultBranch();

        client.branches().createFrom(owner, repo, BRANCH, base)
                .then(client.contents().saveFile(owner, repo, "example.txt", "Add an example", "Hello\n", BRANCH))
                .then(client.pullRequests().create(owner, repo, "Example", BRANCH, base, "You can ignore this."))
                .doOnNext(pull -> System.out.println("Created " + pull.getHtmlUrl()))
                .flatMap(pull -> client.pullRequests().listFiles(owner, repo, pull.getNumber())
                        .doOnNext(file -> System.out.println(file.getStatus() + " " + file.getFilename()))
                        .then(client.pullRequests().close(owner, repo, pull.getNumber())))
                .then(client.branches().delete(owner, repo, BRANCH))
                .block();
        System.out.println("Cleaned up");
    }
}
