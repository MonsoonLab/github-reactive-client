package com.github.reactive.client.api;

import com.github.reactive.client.cache.CacheManager;
import com.github.reactive.client.http.ApiPath;
import com.github.reactive.client.http.ReactiveHttpClient;
import com.github.reactive.client.models.Comment;
import com.github.reactive.client.models.Issue;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

/**
 * Issues with their comments, labels, assignees and milestones.
 *
 * <p>Comments, labels and assignees work for pull requests too, because GitHub treats every pull request as an issue.
 */
public class IssueApi extends ApiSupport {

    IssueApi(ReactiveHttpClient http, CacheManager cache) {
        super(http, cache);
    }

    /**
     * Gets an issue.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param number number within the repository
     * @return the issue
     */
    public Mono<Issue> get(String owner, String repo, Integer number) {
        return cached(repoPath(owner, repo, "issues", number), Issue.class);
    }

    /**
     * Lists the open issues and pull requests, newest first. Leave out pull requests with
     * {@code filter(issue -> !issue.isPullRequest())}.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @return the issues
     */
    public Flux<Issue> list(String owner, String repo) {
        return list(repoPath(owner, repo, "issues"), Issue.class);
    }

    /**
     * Lists the issues and pull requests that match filters.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param filters query parameters, such as {@code assignee}, {@code milestone} or {@code since}; may be null
     * @return the issues
     */
    public Flux<Issue> list(String owner, String repo, Map<String, String> filters) {
        ApiPath path = repoPath(owner, repo, "issues");
        if (filters != null) {
            filters.forEach(path::query);
        }
        return list(path, Issue.class);
    }

    /**
     * Lists the issues and pull requests that match filters.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param state {@code open}, {@code closed} or {@code all}, or null for the default (open)
     * @param labels comma-separated label names, or null
     * @param sort field to sort by, or null for the default
     * @param direction {@code asc} or {@code desc}, or null for the default
     * @return the issues
     */
    public Flux<Issue> listForRepository(String owner, String repo, String state, String labels, String sort,
                                         String direction) {
        return list(repoPath(owner, repo, "issues").query("state", state).query("labels", labels)
                .query("sort", sort).query("direction", direction), Issue.class);
    }

    /**
     * Lists issues across all repositories for the current user.
     *
     * @param filter {@code assigned}, {@code created}, {@code mentioned}, {@code subscribed}, {@code repos} or
     *               {@code all}, or null
     * @param state {@code open}, {@code closed} or {@code all}, or null for the default (open)
     * @param labels comma-separated label names, or null
     * @param sort field to sort by, or null for the default
     * @param direction {@code asc} or {@code desc}, or null for the default
     * @return the issues
     */
    public Flux<Issue> listForAuthenticatedUser(String filter, String state, String labels, String sort,
                                                String direction) {
        return list(ApiPath.of("issues").query("filter", filter).query("state", state).query("labels", labels)
                .query("sort", sort).query("direction", direction), Issue.class);
    }

    /**
     * Creates an issue.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param title title
     * @param body text in Markdown, or null
     * @return the new issue
     */
    public Mono<Issue> create(String owner, String repo, String title, String body) {
        return create(owner, repo, body("title", title, "body", body));
    }

    /**
     * Creates an issue with any of the fields GitHub supports.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param issueData fields such as {@code title}, {@code body}, {@code labels}, {@code assignees} or
     *                  {@code milestone}
     * @return the new issue
     */
    public Mono<Issue> create(String owner, String repo, Map<String, Object> issueData) {
        return repoWrite(owner, repo, http.post(repoPath(owner, repo, "issues").toString(), issueData, Issue.class));
    }

    /**
     * Changes an issue.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param number number within the repository
     * @param updates fields to change, as named in the GitHub REST API
     * @return the updated issue
     */
    public Mono<Issue> update(String owner, String repo, Integer number, Map<String, Object> updates) {
        String path = repoPath(owner, repo, "issues", number).toString();
        return repoWrite(owner, repo, http.patch(path, updates, Issue.class));
    }

    /**
     * Closes an issue as completed.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param number number within the repository
     * @return the closed issue
     */
    public Mono<Issue> close(String owner, String repo, Integer number) {
        return update(owner, repo, number, Map.of("state", "closed", "state_reason", "completed"));
    }

    /**
     * Reopens a closed issue.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param number number within the repository
     * @return the reopened issue
     */
    public Mono<Issue> reopen(String owner, String repo, Integer number) {
        return update(owner, repo, number, Map.of("state", "open"));
    }

    /**
     * Locks the conversation, so that only collaborators can comment.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param number number within the repository
     * @param lockReason {@code off-topic}, {@code too heated}, {@code resolved} or {@code spam}, or null
     * @return completes when the conversation is locked
     */
    public Mono<Void> lock(String owner, String repo, Integer number, String lockReason) {
        Map<String, String> body = lockReason == null ? null : Map.of("lock_reason", lockReason);
        return repoWrite(owner, repo,
                http.put(repoPath(owner, repo, "issues", number, "lock").toString(), body, Void.class));
    }

    /**
     * Unlocks the conversation.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param number number within the repository
     * @return completes when the conversation is unlocked
     */
    public Mono<Void> unlock(String owner, String repo, Integer number) {
        return repoWrite(owner, repo, http.delete(repoPath(owner, repo, "issues", number, "lock").toString()));
    }

    /**
     * Lists the comments of an issue, oldest first.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param number number within the repository
     * @return the comments
     */
    public Flux<Comment> listComments(String owner, String repo, Integer number) {
        return list(repoPath(owner, repo, "issues", number, "comments"), Comment.class);
    }

    /**
     * Adds a comment to an issue.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param number number within the repository
     * @param body text in Markdown
     * @return the new comment
     */
    public Mono<Comment> addComment(String owner, String repo, Integer number, String body) {
        String path = repoPath(owner, repo, "issues", number, "comments").toString();
        return repoWrite(owner, repo, http.post(path, Map.of("body", body), Comment.class));
    }

    /**
     * Replaces the text of a comment.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param commentId id of the comment
     * @param body text in Markdown
     * @return the updated comment
     */
    public Mono<Comment> updateComment(String owner, String repo, Long commentId, String body) {
        String path = repoPath(owner, repo, "issues", "comments", commentId).toString();
        return http.patch(path, Map.of("body", body), Comment.class);
    }

    /**
     * Deletes a comment.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param commentId id of the comment
     * @return completes when the comment is deleted
     */
    public Mono<Void> deleteComment(String owner, String repo, Long commentId) {
        return repoWrite(owner, repo, http.delete(repoPath(owner, repo, "issues", "comments", commentId).toString()));
    }

    /**
     * Adds labels to an issue and keeps the ones it has.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param number number within the repository
     * @param labels names of the labels
     * @return completes when the labels are saved
     */
    public Mono<Void> addLabels(String owner, String repo, Integer number, List<String> labels) {
        String path = repoPath(owner, repo, "issues", number, "labels").toString();
        return repoWrite(owner, repo, http.post(path, Map.of("labels", labels), Void.class));
    }

    /**
     * Removes a label from an issue.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param number number within the repository
     * @param label name of the label
     * @return completes when the label is removed
     */
    public Mono<Void> removeLabel(String owner, String repo, Integer number, String label) {
        return repoWrite(owner, repo, http.delete(repoPath(owner, repo, "issues", number, "labels", label).toString()));
    }

    /**
     * Assigns users to an issue and keeps the current assignees.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param number number within the repository
     * @param usernames login names of the users
     * @return the updated issue
     */
    public Mono<Issue> addAssignees(String owner, String repo, Integer number, List<String> usernames) {
        String path = repoPath(owner, repo, "issues", number, "assignees").toString();
        return repoWrite(owner, repo, http.post(path, Map.of("assignees", usernames), Issue.class));
    }

    /**
     * Removes assignees from an issue.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param number number within the repository
     * @param usernames login names of the users
     * @return the updated issue
     */
    public Mono<Issue> removeAssignees(String owner, String repo, Integer number, List<String> usernames) {
        String path = repoPath(owner, repo, "issues", number, "assignees").toString();
        return repoWrite(owner, repo, http.delete(path, Map.of("assignees", usernames), Issue.class));
    }

    /**
     * Lists the labels that a repository offers.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @return the labels
     */
    public Flux<Issue.Label> listLabels(String owner, String repo) {
        return list(repoPath(owner, repo, "labels"), Issue.Label.class);
    }

    /**
     * Creates a label in a repository.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param name name
     * @param color six hexadecimal digits without {@code #}, or null for a random color
     * @param description description, or null
     * @return the new label
     */
    public Mono<Issue.Label> createLabel(String owner, String repo, String name, String color, String description) {
        Map<String, Object> body = body("name", name, "color", color, "description", description);
        return http.post(repoPath(owner, repo, "labels").toString(), body, Issue.Label.class);
    }

    /**
     * Deletes a label from a repository and from all its issues.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param name name
     * @return completes when the label is deleted
     */
    public Mono<Void> deleteLabel(String owner, String repo, String name) {
        return repoWrite(owner, repo, http.delete(repoPath(owner, repo, "labels", name).toString()));
    }

    /**
     * Lists the milestones of a repository.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param state {@code open}, {@code closed} or {@code all}, or null for the default (open)
     * @return the milestones
     */
    public Flux<Issue.Milestone> listMilestones(String owner, String repo, String state) {
        return list(repoPath(owner, repo, "milestones").query("state", state), Issue.Milestone.class);
    }

    /**
     * Creates a milestone.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param title title
     * @param description description, or null
     * @return the new milestone
     */
    public Mono<Issue.Milestone> createMilestone(String owner, String repo, String title, String description) {
        Map<String, Object> body = body("title", title, "description", description);
        return http.post(repoPath(owner, repo, "milestones").toString(), body, Issue.Milestone.class);
    }
}
