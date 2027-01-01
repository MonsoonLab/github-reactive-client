package com.github.reactive.client.examples;

import com.github.reactive.client.api.GitHubClient;
import com.github.reactive.client.models.Repository;

/** Searches the repositories of a user or organization. */
final class SearchExample {

    private SearchExample() {
    }

    static void run(GitHubClient client, String owner) {
        String query = "user:" + owner + " fork:false";

        // The first page, with the total number of matches
        client.search().repositories(query, "stars", "desc")
                .doOnNext(result -> System.out.println(result.getTotalCount() + " repositories"))
                .block();

        // All pages as a stream
        client.search().allRepositories(query, "stars", "desc")
                .map(Repository::getFullName)
                .take(10)
                .doOnNext(System.out::println)
                .blockLast();
    }
}
