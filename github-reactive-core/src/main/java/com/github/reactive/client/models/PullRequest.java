package com.github.reactive.client.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

/** A GitHub pull request. Counters and merge details are only filled when it is fetched individually. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PullRequest {
    private Long id;
    private Integer number;
    private String title;
    private String body;
    private String state;
    private Boolean locked;
    private Boolean draft;
    private Boolean merged;
    private Boolean mergeable;
    @JsonProperty("mergeable_state")
    private String mergeableState;
    private Boolean rebaseable;
    private User user;
    private User assignee;
    private List<User> assignees;
    @JsonProperty("requested_reviewers")
    private List<User> requestedReviewers;
    private List<Issue.Label> labels;
    private Issue.Milestone milestone;
    @JsonProperty("merged_by")
    private User mergedBy;
    @JsonProperty("merge_commit_sha")
    private String mergeCommitSha;
    private Branch head;
    private Branch base;
    private Integer additions;
    private Integer deletions;
    @JsonProperty("changed_files")
    private Integer changedFiles;
    private Integer comments;
    @JsonProperty("review_comments")
    private Integer reviewComments;
    private Integer commits;
    @JsonProperty("created_at")
    private Instant createdAt;
    @JsonProperty("updated_at")
    private Instant updatedAt;
    @JsonProperty("closed_at")
    private Instant closedAt;
    @JsonProperty("merged_at")
    private Instant mergedAt;
    private String url;
    @JsonProperty("html_url")
    private String htmlUrl;

    /**
     * Returns the unique id.
     *
     * @return the unique id
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the unique id.
     *
     * @param id the unique id
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Returns the number within the repository.
     *
     * @return the number within the repository
     */
    public Integer getNumber() {
        return number;
    }

    /**
     * Sets the number within the repository.
     *
     * @param number the number within the repository
     */
    public void setNumber(Integer number) {
        this.number = number;
    }

    /**
     * Returns the title.
     *
     * @return the title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Sets the title.
     *
     * @param title the title
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Returns the description in Markdown.
     *
     * @return the description in Markdown
     */
    public String getBody() {
        return body;
    }

    /**
     * Sets the description in Markdown.
     *
     * @param body the description in Markdown
     */
    public void setBody(String body) {
        this.body = body;
    }

    /**
     * Returns the state: open or closed.
     *
     * @return the state: open or closed
     */
    public String getState() {
        return state;
    }

    /**
     * Sets the state: open or closed.
     *
     * @param state the state: open or closed
     */
    public void setState(String state) {
        this.state = state;
    }

    /**
     * Returns whether the conversation is locked.
     *
     * @return whether the conversation is locked
     */
    public Boolean getLocked() {
        return locked;
    }

    /**
     * Sets whether the conversation is locked.
     *
     * @param locked whether the conversation is locked
     */
    public void setLocked(Boolean locked) {
        this.locked = locked;
    }

    /**
     * Returns whether this is a draft.
     *
     * @return whether this is a draft
     */
    public Boolean getDraft() {
        return draft;
    }

    /**
     * Sets whether this is a draft.
     *
     * @param draft whether this is a draft
     */
    public void setDraft(Boolean draft) {
        this.draft = draft;
    }

    /**
     * Returns whether it is merged.
     *
     * @return whether it is merged
     */
    public Boolean getMerged() {
        return merged;
    }

    /**
     * Sets whether it is merged.
     *
     * @param merged whether it is merged
     */
    public void setMerged(Boolean merged) {
        this.merged = merged;
    }

    /**
     * Returns whether it can be merged, or null while GitHub is still checking.
     *
     * @return whether it can be merged, or null while GitHub is still checking
     */
    public Boolean getMergeable() {
        return mergeable;
    }

    /**
     * Sets whether it can be merged, or null while GitHub is still checking.
     *
     * @param mergeable whether it can be merged, or null while GitHub is still checking
     */
    public void setMergeable(Boolean mergeable) {
        this.mergeable = mergeable;
    }

    /**
     * Returns the detailed merge state, such as clean, dirty or blocked.
     *
     * @return the detailed merge state, such as clean, dirty or blocked
     */
    public String getMergeableState() {
        return mergeableState;
    }

    /**
     * Sets the detailed merge state, such as clean, dirty or blocked.
     *
     * @param mergeableState the detailed merge state, such as clean, dirty or blocked
     */
    public void setMergeableState(String mergeableState) {
        this.mergeableState = mergeableState;
    }

    /**
     * Returns whether it can be rebased.
     *
     * @return whether it can be rebased
     */
    public Boolean getRebaseable() {
        return rebaseable;
    }

    /**
     * Sets whether it can be rebased.
     *
     * @param rebaseable whether it can be rebased
     */
    public void setRebaseable(Boolean rebaseable) {
        this.rebaseable = rebaseable;
    }

    /**
     * Returns the author.
     *
     * @return the author
     */
    public User getUser() {
        return user;
    }

    /**
     * Sets the author.
     *
     * @param user the author
     */
    public void setUser(User user) {
        this.user = user;
    }

    /**
     * Returns the first assignee.
     *
     * @return the first assignee
     */
    public User getAssignee() {
        return assignee;
    }

    /**
     * Sets the first assignee.
     *
     * @param assignee the first assignee
     */
    public void setAssignee(User assignee) {
        this.assignee = assignee;
    }

    /**
     * Returns the assignees.
     *
     * @return the assignees
     */
    public List<User> getAssignees() {
        return assignees;
    }

    /**
     * Sets the assignees.
     *
     * @param assignees the assignees
     */
    public void setAssignees(List<User> assignees) {
        this.assignees = assignees;
    }

    /**
     * Returns the users asked for a review.
     *
     * @return the users asked for a review
     */
    public List<User> getRequestedReviewers() {
        return requestedReviewers;
    }

    /**
     * Sets the users asked for a review.
     *
     * @param requestedReviewers the users asked for a review
     */
    public void setRequestedReviewers(List<User> requestedReviewers) {
        this.requestedReviewers = requestedReviewers;
    }

    /**
     * Returns the labels.
     *
     * @return the labels
     */
    public List<Issue.Label> getLabels() {
        return labels;
    }

    /**
     * Sets the labels.
     *
     * @param labels the labels
     */
    public void setLabels(List<Issue.Label> labels) {
        this.labels = labels;
    }

    /**
     * Returns the milestone.
     *
     * @return the milestone
     */
    public Issue.Milestone getMilestone() {
        return milestone;
    }

    /**
     * Sets the milestone.
     *
     * @param milestone the milestone
     */
    public void setMilestone(Issue.Milestone milestone) {
        this.milestone = milestone;
    }

    /**
     * Returns the user who merged it.
     *
     * @return the user who merged it
     */
    public User getMergedBy() {
        return mergedBy;
    }

    /**
     * Sets the user who merged it.
     *
     * @param mergedBy the user who merged it
     */
    public void setMergedBy(User mergedBy) {
        this.mergedBy = mergedBy;
    }

    /**
     * Returns the SHA of the merge commit.
     *
     * @return the SHA of the merge commit
     */
    public String getMergeCommitSha() {
        return mergeCommitSha;
    }

    /**
     * Sets the SHA of the merge commit.
     *
     * @param mergeCommitSha the SHA of the merge commit
     */
    public void setMergeCommitSha(String mergeCommitSha) {
        this.mergeCommitSha = mergeCommitSha;
    }

    /**
     * Returns the branch with the changes.
     *
     * @return the branch with the changes
     */
    public Branch getHead() {
        return head;
    }

    /**
     * Sets the branch with the changes.
     *
     * @param head the branch with the changes
     */
    public void setHead(Branch head) {
        this.head = head;
    }

    /**
     * Returns the branch to merge into.
     *
     * @return the branch to merge into
     */
    public Branch getBase() {
        return base;
    }

    /**
     * Sets the branch to merge into.
     *
     * @param base the branch to merge into
     */
    public void setBase(Branch base) {
        this.base = base;
    }

    /**
     * Returns the number of added lines.
     *
     * @return the number of added lines
     */
    public Integer getAdditions() {
        return additions;
    }

    /**
     * Sets the number of added lines.
     *
     * @param additions the number of added lines
     */
    public void setAdditions(Integer additions) {
        this.additions = additions;
    }

    /**
     * Returns the number of deleted lines.
     *
     * @return the number of deleted lines
     */
    public Integer getDeletions() {
        return deletions;
    }

    /**
     * Sets the number of deleted lines.
     *
     * @param deletions the number of deleted lines
     */
    public void setDeletions(Integer deletions) {
        this.deletions = deletions;
    }

    /**
     * Returns the number of changed files.
     *
     * @return the number of changed files
     */
    public Integer getChangedFiles() {
        return changedFiles;
    }

    /**
     * Sets the number of changed files.
     *
     * @param changedFiles the number of changed files
     */
    public void setChangedFiles(Integer changedFiles) {
        this.changedFiles = changedFiles;
    }

    /**
     * Returns the number of comments.
     *
     * @return the number of comments
     */
    public Integer getComments() {
        return comments;
    }

    /**
     * Sets the number of comments.
     *
     * @param comments the number of comments
     */
    public void setComments(Integer comments) {
        this.comments = comments;
    }

    /**
     * Returns the number of review comments.
     *
     * @return the number of review comments
     */
    public Integer getReviewComments() {
        return reviewComments;
    }

    /**
     * Sets the number of review comments.
     *
     * @param reviewComments the number of review comments
     */
    public void setReviewComments(Integer reviewComments) {
        this.reviewComments = reviewComments;
    }

    /**
     * Returns the number of commits.
     *
     * @return the number of commits
     */
    public Integer getCommits() {
        return commits;
    }

    /**
     * Sets the number of commits.
     *
     * @param commits the number of commits
     */
    public void setCommits(Integer commits) {
        this.commits = commits;
    }

    /**
     * Returns the creation time.
     *
     * @return the creation time
     */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets the creation time.
     *
     * @param createdAt the creation time
     */
    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Returns the time of the last update.
     *
     * @return the time of the last update
     */
    public Instant getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Sets the time of the last update.
     *
     * @param updatedAt the time of the last update
     */
    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Returns the closing time.
     *
     * @return the closing time
     */
    public Instant getClosedAt() {
        return closedAt;
    }

    /**
     * Sets the closing time.
     *
     * @param closedAt the closing time
     */
    public void setClosedAt(Instant closedAt) {
        this.closedAt = closedAt;
    }

    /**
     * Returns the merge time.
     *
     * @return the merge time
     */
    public Instant getMergedAt() {
        return mergedAt;
    }

    /**
     * Sets the merge time.
     *
     * @param mergedAt the merge time
     */
    public void setMergedAt(Instant mergedAt) {
        this.mergedAt = mergedAt;
    }

    /**
     * Returns the API URL.
     *
     * @return the API URL
     */
    public String getUrl() {
        return url;
    }

    /**
     * Sets the API URL.
     *
     * @param url the API URL
     */
    public void setUrl(String url) {
        this.url = url;
    }

    /**
     * Returns the web page URL.
     *
     * @return the web page URL
     */
    public String getHtmlUrl() {
        return htmlUrl;
    }

    /**
     * Sets the web page URL.
     *
     * @param htmlUrl the web page URL
     */
    public void setHtmlUrl(String htmlUrl) {
        this.htmlUrl = htmlUrl;
    }

    /** One side of a pull request. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Branch {
        private String label;
        private String ref;
        private String sha;
        private User user;
        private Repository repo;

        /**
         * Returns the owner and branch, such as MonsoonLab:feature.
         *
         * @return the owner and branch, such as MonsoonLab:feature
         */
        public String getLabel() {
            return label;
        }

        /**
         * Sets the owner and branch, such as MonsoonLab:feature.
         *
         * @param label the owner and branch, such as MonsoonLab:feature
         */
        public void setLabel(String label) {
            this.label = label;
        }

        /**
         * Returns the branch name.
         *
         * @return the branch name
         */
        public String getRef() {
            return ref;
        }

        /**
         * Sets the branch name.
         *
         * @param ref the branch name
         */
        public void setRef(String ref) {
            this.ref = ref;
        }

        /**
         * Returns the SHA of the latest commit.
         *
         * @return the SHA of the latest commit
         */
        public String getSha() {
            return sha;
        }

        /**
         * Sets the SHA of the latest commit.
         *
         * @param sha the SHA of the latest commit
         */
        public void setSha(String sha) {
            this.sha = sha;
        }

        /**
         * Returns the owner of the repository.
         *
         * @return the owner of the repository
         */
        public User getUser() {
            return user;
        }

        /**
         * Sets the owner of the repository.
         *
         * @param user the owner of the repository
         */
        public void setUser(User user) {
            this.user = user;
        }

        /**
         * Returns the repository, or null if it was deleted.
         *
         * @return the repository, or null if it was deleted
         */
        public Repository getRepo() {
            return repo;
        }

        /**
         * Sets the repository, or null if it was deleted.
         *
         * @param repo the repository, or null if it was deleted
         */
        public void setRepo(Repository repo) {
            this.repo = repo;
        }
    }
}
