package com.github.reactive.client.examples;

import com.github.reactive.client.api.GitHubClient;

import java.util.List;

/** Creates, labels, comments on and closes an issue. */
final class IssueExample {

    private IssueExample() {
    }

    static void run(GitHubClient client, String owner, String repo) {
        var issues = client.issues();
        issues.create(owner, repo, "Test of GitHub Reactive Client", "You can ignore this issue.")
                .doOnNext(issue -> System.out.println("Created " + issue.getHtmlUrl()))
                .flatMap(issue -> issues.addLabels(owner, repo, issue.getNumber(), List.of("question"))
                        .then(issues.addComment(owner, repo, issue.getNumber(), "All done."))
                        .then(issues.close(owner, repo, issue.getNumber())))
                .doOnNext(issue -> System.out.println("State: " + issue.getState()))
                .block();
    }
}
