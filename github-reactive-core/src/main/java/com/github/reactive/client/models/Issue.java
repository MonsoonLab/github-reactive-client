package com.github.reactive.client.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

/** A GitHub issue. GitHub also lists pull requests as issues; see {@link #isPullRequest()}. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Issue {
    private Long id;
    private Integer number;
    private String title;
    private String body;
    private String state;
    @JsonProperty("state_reason")
    private String stateReason;
    private Boolean locked;
    private User user;
    private User assignee;
    private List<User> assignees;
    private List<Label> labels;
    private Milestone milestone;
    private Integer comments;
    @JsonProperty("pull_request")
    private PullRequest pullRequest;
    @JsonProperty("created_at")
    private Instant createdAt;
    @JsonProperty("updated_at")
    private Instant updatedAt;
    @JsonProperty("closed_at")
    private Instant closedAt;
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
     * Returns the reason for the state, such as completed or not_planned.
     *
     * @return the reason for the state, such as completed or not_planned
     */
    public String getStateReason() {
        return stateReason;
    }

    /**
     * Sets the reason for the state, such as completed or not_planned.
     *
     * @param stateReason the reason for the state, such as completed or not_planned
     */
    public void setStateReason(String stateReason) {
        this.stateReason = stateReason;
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
     * Returns the labels.
     *
     * @return the labels
     */
    public List<Label> getLabels() {
        return labels;
    }

    /**
     * Sets the labels.
     *
     * @param labels the labels
     */
    public void setLabels(List<Label> labels) {
        this.labels = labels;
    }

    /**
     * Returns the milestone.
     *
     * @return the milestone
     */
    public Milestone getMilestone() {
        return milestone;
    }

    /**
     * Sets the milestone.
     *
     * @param milestone the milestone
     */
    public void setMilestone(Milestone milestone) {
        this.milestone = milestone;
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
     * Returns the pull request links, or null for a plain issue.
     *
     * @return the pull request links, or null for a plain issue
     */
    public PullRequest getPullRequest() {
        return pullRequest;
    }

    /**
     * Sets the pull request links, or null for a plain issue.
     *
     * @param pullRequest the pull request links, or null for a plain issue
     */
    public void setPullRequest(PullRequest pullRequest) {
        this.pullRequest = pullRequest;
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
     * Tells whether this entry is a pull request.
     *
     * @return true for a pull request, false for a plain issue
     */
    @JsonIgnore
    public boolean isPullRequest() {
        return pullRequest != null;
    }

    /** A label. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Label {
        private Long id;
        private String name;
        private String color;
        private String description;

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
         * Returns the color as six hexadecimal digits.
         *
         * @return the color as six hexadecimal digits
         */
        public String getColor() {
            return color;
        }

        /**
         * Sets the color as six hexadecimal digits.
         *
         * @param color the color as six hexadecimal digits
         */
        public void setColor(String color) {
            this.color = color;
        }

        /**
         * Returns the description.
         *
         * @return the description
         */
        public String getDescription() {
            return description;
        }

        /**
         * Sets the description.
         *
         * @param description the description
         */
        public void setDescription(String description) {
            this.description = description;
        }
    }

    /** A milestone. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Milestone {
        private Long id;
        private Integer number;
        private String title;
        private String description;
        private String state;
        @JsonProperty("open_issues")
        private Integer openIssues;
        @JsonProperty("closed_issues")
        private Integer closedIssues;
        @JsonProperty("due_on")
        private Instant dueOn;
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
         * Returns the description.
         *
         * @return the description
         */
        public String getDescription() {
            return description;
        }

        /**
         * Sets the description.
         *
         * @param description the description
         */
        public void setDescription(String description) {
            this.description = description;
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
         * Returns the number of open issues.
         *
         * @return the number of open issues
         */
        public Integer getOpenIssues() {
            return openIssues;
        }

        /**
         * Sets the number of open issues.
         *
         * @param openIssues the number of open issues
         */
        public void setOpenIssues(Integer openIssues) {
            this.openIssues = openIssues;
        }

        /**
         * Returns the number of closed issues.
         *
         * @return the number of closed issues
         */
        public Integer getClosedIssues() {
            return closedIssues;
        }

        /**
         * Sets the number of closed issues.
         *
         * @param closedIssues the number of closed issues
         */
        public void setClosedIssues(Integer closedIssues) {
            this.closedIssues = closedIssues;
        }

        /**
         * Returns the due date.
         *
         * @return the due date
         */
        public Instant getDueOn() {
            return dueOn;
        }

        /**
         * Sets the due date.
         *
         * @param dueOn the due date
         */
        public void setDueOn(Instant dueOn) {
            this.dueOn = dueOn;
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
    }

    /** The links from an issue to its pull request. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PullRequest {
        private String url;
        @JsonProperty("html_url")
        private String htmlUrl;
        @JsonProperty("merged_at")
        private Instant mergedAt;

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
         * Returns the merge time, or null if not merged.
         *
         * @return the merge time, or null if not merged
         */
        public Instant getMergedAt() {
            return mergedAt;
        }

        /**
         * Sets the merge time, or null if not merged.
         *
         * @param mergedAt the merge time, or null if not merged
         */
        public void setMergedAt(Instant mergedAt) {
            this.mergedAt = mergedAt;
        }
    }
}
