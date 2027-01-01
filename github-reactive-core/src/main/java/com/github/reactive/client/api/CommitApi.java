package com.github.reactive.client.api;

import com.github.reactive.client.cache.CacheManager;
import com.github.reactive.client.http.ReactiveHttpClient;
import com.github.reactive.client.models.CombinedStatus;
import com.github.reactive.client.models.Commit;
import com.github.reactive.client.models.CommitStatus;
import com.github.reactive.client.models.Comparison;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * Commits, comparisons and commit statuses.
 */
public class CommitApi extends ApiSupport {

    CommitApi(ReactiveHttpClient http, CacheManager cache) {
        super(http, cache);
    }

    /**
     * Gets a commit with its changed files.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param sha commit SHA, branch or tag
     * @return the commit
     */
    public Mono<Commit> get(String owner, String repo, String sha) {
        return cached(repoPath(owner, repo, "commits", sha), Commit.class);
    }

    /**
     * Lists the commits of the default branch, newest first.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @return the commits
     */
    public Flux<Commit> list(String owner, String repo) {
        return list(owner, repo, null, null, null, null, null);
    }

    /**
     * Lists the commits that match filters, newest first.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param sha branch or commit to start from, or null for the default branch
     * @param path only commits that change this file or directory, or null
     * @param author login name or email address of the author, or null
     * @param since earliest time in ISO 8601 format, such as {@code 2024-01-31T00:00:00Z}, or null
     * @param until latest time in ISO 8601 format, or null
     * @return the commits
     */
    public Flux<Commit> list(String owner, String repo, String sha, String path, String author, String since,
                             String until) {
        return list(repoPath(owner, repo, "commits").query("sha", sha).query("path", path).query("author", author)
                .query("since", since).query("until", until), Commit.class);
    }

    /**
     * Compares two branches, tags or commits.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param base older side
     * @param head newer side
     * @return the difference
     */
    public Mono<Comparison> compare(String owner, String repo, String base, String head) {
        return http.get(repoPath(owner, repo, "compare", base + "..." + head).toString(), Comparison.class);
    }

    /**
     * Gets the combined status of a commit. GitHub Actions reports check runs, which are not included.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param ref branch, tag or commit SHA
     * @return the combined status
     */
    public Mono<CombinedStatus> getCombinedStatus(String owner, String repo, String ref) {
        return http.get(repoPath(owner, repo, "commits", ref, "status").toString(), CombinedStatus.class);
    }

    /**
     * Reports a status for a commit, for example from a build server.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param sha commit SHA
     * @param state {@code error}, {@code failure}, {@code pending} or {@code success}
     * @param context name that identifies the service, or null for {@code default}
     * @param description description, or null
     * @param targetUrl details URL, or null
     * @return the new status
     */
    public Mono<CommitStatus> createStatus(String owner, String repo, String sha, String state, String context,
                                           String description, String targetUrl) {
        Map<String, Object> body = body("state", state, "context", context, "description", description,
                "target_url", targetUrl);
        return http.post(repoPath(owner, repo, "statuses", sha).toString(), body, CommitStatus.class);
    }
}
