package com.github.reactive.client.examples;

import com.fasterxml.jackson.databind.JsonNode;
import com.github.reactive.client.api.GitHubClient;
import com.github.reactive.client.http.ApiPath;

/** Calls an endpoint that has no dedicated method. Paging, retries and errors work as usual. */
final class CustomEndpointExample {

    private CustomEndpointExample() {
    }

    static void run(GitHubClient client, String owner, String repo) {
        String path = ApiPath.of("repos", owner, repo, "deployments").query("environment", "production").toString();

        // Use your own class instead of JsonNode to get typed results.
        client.http().getAll(path, JsonNode.class)
                .take(5)
                .map(deployment -> deployment.path("ref").asText() + " at " + deployment.path("created_at").asText())
                .defaultIfEmpty("No deployments")
                .doOnNext(System.out::println)
                .blockLast();
    }
}
