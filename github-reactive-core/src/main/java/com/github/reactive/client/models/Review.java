package com.github.reactive.client.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

/** A pull request review. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Review {
    private Long id;
    private User user;
    private String body;
    private String state;
    @JsonProperty("commit_id")
    private String commitId;
    @JsonProperty("submitted_at")
    private Instant submittedAt;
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
     * Returns the reviewer.
     *
     * @return the reviewer
     */
    public User getUser() {
        return user;
    }

    /**
     * Sets the reviewer.
     *
     * @param user the reviewer
     */
    public void setUser(User user) {
        this.user = user;
    }

    /**
     * Returns the text in Markdown.
     *
     * @return the text in Markdown
     */
    public String getBody() {
        return body;
    }

    /**
     * Sets the text in Markdown.
     *
     * @param body the text in Markdown
     */
    public void setBody(String body) {
        this.body = body;
    }

    /**
     * Returns the state, such as APPROVED, CHANGES_REQUESTED or COMMENTED.
     *
     * @return the state, such as APPROVED, CHANGES_REQUESTED or COMMENTED
     */
    public String getState() {
        return state;
    }

    /**
     * Sets the state, such as APPROVED, CHANGES_REQUESTED or COMMENTED.
     *
     * @param state the state, such as APPROVED, CHANGES_REQUESTED or COMMENTED
     */
    public void setState(String state) {
        this.state = state;
    }

    /**
     * Returns the reviewed commit SHA.
     *
     * @return the reviewed commit SHA
     */
    public String getCommitId() {
        return commitId;
    }

    /**
     * Sets the reviewed commit SHA.
     *
     * @param commitId the reviewed commit SHA
     */
    public void setCommitId(String commitId) {
        this.commitId = commitId;
    }

    /**
     * Returns the submission time.
     *
     * @return the submission time
     */
    public Instant getSubmittedAt() {
        return submittedAt;
    }

    /**
     * Sets the submission time.
     *
     * @param submittedAt the submission time
     */
    public void setSubmittedAt(Instant submittedAt) {
        this.submittedAt = submittedAt;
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
