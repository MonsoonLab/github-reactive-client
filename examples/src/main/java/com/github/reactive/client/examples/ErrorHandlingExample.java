package com.github.reactive.client.examples;

import com.github.reactive.client.api.GitHubClient;
import com.github.reactive.client.http.ReactiveHttpClient.HttpException;
import com.github.reactive.client.http.ReactiveHttpClient.NotFoundException;
import com.github.reactive.client.http.ReactiveHttpClient.RateLimitException;
import com.github.reactive.client.models.Release;
import reactor.core.publisher.Mono;

/** Shows how to react to the errors GitHub reports. */
final class ErrorHandlingExample {

    private ErrorHandlingExample() {
    }

    static void run(GitHubClient client, String owner, String repo) {
        client.releases().getLatest(owner, repo)
                .map(Release::getTagName)
                // A missing release is normal for many repositories.
                .onErrorReturn(NotFoundException.class, "none")
                // Short waits are retried automatically. This one was longer than maxRateLimitWait.
                .onErrorResume(RateLimitException.class,
                        e -> Mono.just("unknown, try again in " + e.getRetryAfter().toMinutes() + " minutes"))
                .onErrorResume(HttpException.class,
                        e -> Mono.just("unknown, status " + e.getStatusCode() + ": " + e.getGitHubMessage()))
                .doOnNext(tag -> System.out.println("Latest release: " + tag))
                .block();
    }
}
