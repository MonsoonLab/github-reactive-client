package com.github.reactive.client.api;

import com.github.reactive.client.cache.CacheManager;
import com.github.reactive.client.http.ReactiveHttpClient;
import com.github.reactive.client.models.Comment;
import com.github.reactive.client.models.Commit;
import com.github.reactive.client.models.FileChange;
import com.github.reactive.client.models.MergeResult;
import com.github.reactive.client.models.PullRequest;
import com.github.reactive.client.models.Review;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

/**
 * Pull requests with their files, commits and reviews.
 *
 * <p>Use {@link IssueApi} for general comments, labels and assignees, with the number of the pull request.
 */
public class PullRequestApi extends ApiSupport {

    PullRequestApi(ReactiveHttpClient http, CacheManager cache) {
        super(http, cache);
    }

    /**
     * Gets a pull request.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param number number within the repository
     * @return the pull request
     */
    public Mono<PullRequest> get(String owner, String repo, Integer number) {
        return cached(repoPath(owner, repo, "pulls", number), PullRequest.class);
    }

    /**
     * Lists the open pull requests, newest first.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @return the pull requests
     */
    public Flux<PullRequest> list(String owner, String repo) {
        return list(owner, repo, null, null, null, null, null);
    }

    /**
     * Lists the pull requests that match filters.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param state {@code open}, {@code closed} or {@code all}, or null for the default (open)
     * @param head source branch as {@code owner:branch}, or null
     * @param base target branch, or null
     * @param sort field to sort by, or null for the default
     * @param direction {@code asc} or {@code desc}, or null for the default
     * @return the pull requests
     */
    public Flux<PullRequest> list(String owner, String repo, String state, String head, String base, String sort,
                                  String direction) {
        return list(repoPath(owner, repo, "pulls").query("state", state).query("head", head).query("base", base)
                .query("sort", sort).query("direction", direction), PullRequest.class);
    }

    /**
     * Opens a pull request.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param title title
     * @param head branch with the changes, as {@code owner:branch} if it is in a fork
     * @param base branch to merge into
     * @param body text in Markdown, or null
     * @return the new pull request
     */
    public Mono<PullRequest> create(String owner, String repo, String title, String head, String base, String body) {
        return create(owner, repo, body("title", title, "head", head, "base", base, "body", body));
    }

    /**
     * Opens a pull request with any of the fields GitHub supports.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param prData fields such as {@code title}, {@code head}, {@code base}, {@code body} or {@code draft}
     * @return the new pull request
     */
    public Mono<PullRequest> create(String owner, String repo, Map<String, Object> prData) {
        return repoWrite(owner, repo, http.post(repoPath(owner, repo, "pulls").toString(), prData, PullRequest.class));
    }

    /**
     * Changes a pull request.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param number number within the repository
     * @param updates fields to change, as named in the GitHub REST API
     * @return the updated pull request
     */
    public Mono<PullRequest> update(String owner, String repo, Integer number, Map<String, Object> updates) {
        String path = repoPath(owner, repo, "pulls", number).toString();
        return repoWrite(owner, repo, http.patch(path, updates, PullRequest.class));
    }

    /**
     * Merges a pull request with a merge commit and fetches its new state.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param number number within the repository
     * @param commitMessage text below the title of the merge commit, or null
     * @return the merged pull request
     */
    public Mono<PullRequest> merge(String owner, String repo, Integer number, String commitMessage) {
        return merge(owner, repo, number, commitMessage, "merge").then(Mono.defer(() -> get(owner, repo, number)));
    }

    /**
     * Merges a pull request with a given merge method.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param number number within the repository
     * @param commitMessage text below the title of the commit, or null
     * @param method {@code merge}, {@code squash} or {@code rebase}
     * @return the result of the merge
     */
    public Mono<MergeResult> merge(String owner, String repo, Integer number, String commitMessage, String method) {
        String path = repoPath(owner, repo, "pulls", number, "merge").toString();
        Map<String, Object> body = body("commit_message", commitMessage, "merge_method", method);
        return repoWrite(owner, repo, http.put(path, body, MergeResult.class));
    }

    /**
     * Tells whether a pull request is merged.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param number number within the repository
     * @return true or false
     */
    public Mono<Boolean> isMerged(String owner, String repo, Integer number) {
        return http.exists(repoPath(owner, repo, "pulls", number, "merge").toString());
    }

    /**
     * Closes a pull request without merging it.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param number number within the repository
     * @return completes when the pull request is closed
     */
    public Mono<Void> close(String owner, String repo, Integer number) {
        return update(owner, repo, number, Map.of("state", "closed")).then();
    }

    /**
     * Lists the files changed by a pull request.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param number number within the repository
     * @return the changed files
     */
    public Flux<FileChange> listFiles(String owner, String repo, Integer number) {
        return list(repoPath(owner, repo, "pulls", number, "files"), FileChange.class);
    }

    /**
     * Lists the commits of a pull request. GitHub returns at most 250.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param number number within the repository
     * @return the commits
     */
    public Flux<Commit> listCommits(String owner, String repo, Integer number) {
        return list(repoPath(owner, repo, "pulls", number, "commits"), Commit.class);
    }

    /**
     * Lists the reviews of a pull request, oldest first.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param number number within the repository
     * @return the reviews
     */
    public Flux<Review> listReviews(String owner, String repo, Integer number) {
        return list(repoPath(owner, repo, "pulls", number, "reviews"), Review.class);
    }

    /**
     * Submits a review.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param number number within the repository
     * @param event {@code APPROVE}, {@code REQUEST_CHANGES} or {@code COMMENT}
     * @param body text in Markdown; may only be null for an approval
     * @return the new review
     */
    public Mono<Review> createReview(String owner, String repo, Integer number, String event, String body) {
        String path = repoPath(owner, repo, "pulls", number, "reviews").toString();
        return repoWrite(owner, repo, http.post(path, body("event", event, "body", body), Review.class));
    }

    /**
     * Lists the comments on lines of the diff.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param number number within the repository
     * @return the comments
     */
    public Flux<Comment> listReviewComments(String owner, String repo, Integer number) {
        return list(repoPath(owner, repo, "pulls", number, "comments"), Comment.class);
    }

    /**
     * Asks users to review a pull request.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param number number within the repository
     * @param usernames login names of the users
     * @return the updated pull request
     */
    public Mono<PullRequest> requestReviewers(String owner, String repo, Integer number, List<String> usernames) {
        String path = repoPath(owner, repo, "pulls", number, "requested_reviewers").toString();
        return repoWrite(owner, repo, http.post(path, Map.of("reviewers", usernames), PullRequest.class));
    }
}
