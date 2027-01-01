package com.github.reactive.client.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

/** A commit in a repository. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Commit {
    private String sha;
    private String url;
    @JsonProperty("html_url")
    private String htmlUrl;
    private User author;
    private User committer;
    private CommitDetails commit;
    private List<Commit> parents;
    private Stats stats;
    private List<FileChange> files;

    /**
     * Returns the SHA.
     *
     * @return the SHA
     */
    public String getSha() {
        return sha;
    }

    /**
     * Sets the SHA.
     *
     * @param sha the SHA
     */
    public void setSha(String sha) {
        this.sha = sha;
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

    /**
     * Returns the GitHub account of the author, or null if the email address is unknown to GitHub.
     *
     * @return the GitHub account of the author, or null if the email address is unknown to GitHub
     */
    public User getAuthor() {
        return author;
    }

    /**
     * Sets the GitHub account of the author, or null if the email address is unknown to GitHub.
     *
     * @param author the GitHub account of the author, or null if the email address is unknown to GitHub
     */
    public void setAuthor(User author) {
        this.author = author;
    }

    /**
     * Returns the GitHub account of the committer, or null if the email address is unknown to GitHub.
     *
     * @return the GitHub account of the committer, or null if the email address is unknown to GitHub
     */
    public User getCommitter() {
        return committer;
    }

    /**
     * Sets the GitHub account of the committer, or null if the email address is unknown to GitHub.
     *
     * @param committer the GitHub account of the committer, or null if the email address is unknown to GitHub
     */
    public void setCommitter(User committer) {
        this.committer = committer;
    }

    /**
     * Returns the message and the Git author data.
     *
     * @return the message and the Git author data
     */
    public CommitDetails getCommit() {
        return commit;
    }

    /**
     * Sets the message and the Git author data.
     *
     * @param commit the message and the Git author data
     */
    public void setCommit(CommitDetails commit) {
        this.commit = commit;
    }

    /**
     * Returns the parent commits.
     *
     * @return the parent commits
     */
    public List<Commit> getParents() {
        return parents;
    }

    /**
     * Sets the parent commits.
     *
     * @param parents the parent commits
     */
    public void setParents(List<Commit> parents) {
        this.parents = parents;
    }

    /**
     * Returns the line counts, filled when the commit is fetched individually.
     *
     * @return the line counts, filled when the commit is fetched individually
     */
    public Stats getStats() {
        return stats;
    }

    /**
     * Sets the line counts, filled when the commit is fetched individually.
     *
     * @param stats the line counts, filled when the commit is fetched individually
     */
    public void setStats(Stats stats) {
        this.stats = stats;
    }

    /**
     * Returns the changed files, filled when the commit is fetched individually.
     *
     * @return the changed files, filled when the commit is fetched individually
     */
    public List<FileChange> getFiles() {
        return files;
    }

    /**
     * Sets the changed files, filled when the commit is fetched individually.
     *
     * @param files the changed files, filled when the commit is fetched individually
     */
    public void setFiles(List<FileChange> files) {
        this.files = files;
    }

    /**
     * Returns the commit message, a shortcut for {@code getCommit().getMessage()}.
     *
     * @return the commit message, or null
     */
    @JsonIgnore
    public String getMessage() {
        return commit == null ? null : commit.getMessage();
    }

    /** The Git data of a commit. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CommitDetails {
        private String message;
        private GitActor author;
        private GitActor committer;
        @JsonProperty("comment_count")
        private Integer commentCount;

        /**
         * Returns the commit message.
         *
         * @return the commit message
         */
        public String getMessage() {
            return message;
        }

        /**
         * Sets the commit message.
         *
         * @param message the commit message
         */
        public void setMessage(String message) {
            this.message = message;
        }

        /**
         * Returns the Git author.
         *
         * @return the Git author
         */
        public GitActor getAuthor() {
            return author;
        }

        /**
         * Sets the Git author.
         *
         * @param author the Git author
         */
        public void setAuthor(GitActor author) {
            this.author = author;
        }

        /**
         * Returns the Git committer.
         *
         * @return the Git committer
         */
        public GitActor getCommitter() {
            return committer;
        }

        /**
         * Sets the Git committer.
         *
         * @param committer the Git committer
         */
        public void setCommitter(GitActor committer) {
            this.committer = committer;
        }

        /**
         * Returns the number of comments.
         *
         * @return the number of comments
         */
        public Integer getCommentCount() {
            return commentCount;
        }

        /**
         * Sets the number of comments.
         *
         * @param commentCount the number of comments
         */
        public void setCommentCount(Integer commentCount) {
            this.commentCount = commentCount;
        }
    }

    /** A person as recorded by Git. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GitActor {
        private String name;
        private String email;
        private Instant date;

        /**
         * Returns the name.
         *
         * @return the name
         */
        public String getName() {
            return name;
        }

        /**
         * Sets the name.
         *
         * @param name the name
         */
        public void setName(String name) {
            this.name = name;
        }

        /**
         * Returns the email address.
         *
         * @return the email address
         */
        public String getEmail() {
            return email;
        }

        /**
         * Sets the email address.
         *
         * @param email the email address
         */
        public void setEmail(String email) {
            this.email = email;
        }

        /**
         * Returns the time of the action.
         *
         * @return the time of the action
         */
        public Instant getDate() {
            return date;
        }

        /**
         * Sets the time of the action.
         *
         * @param date the time of the action
         */
        public void setDate(Instant date) {
            this.date = date;
        }
    }

    /** The line counts of a commit. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Stats {
        private Integer additions;
        private Integer deletions;
        private Integer total;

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
         * Returns the number of changed lines.
         *
         * @return the number of changed lines
         */
        public Integer getTotal() {
            return total;
        }

        /**
         * Sets the number of changed lines.
         *
         * @param total the number of changed lines
         */
        public void setTotal(Integer total) {
            this.total = total;
        }
    }
}
