package com.github.reactive.client.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

/** A comment on an issue, a pull request or a line of a diff. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Comment {
    private Long id;
    private String body;
    private User user;
    @JsonProperty("author_association")
    private String authorAssociation;
    private String path;
    private Integer line;
    @JsonProperty("commit_id")
    private String commitId;
    @JsonProperty("created_at")
    private Instant createdAt;
    @JsonProperty("updated_at")
    private Instant updatedAt;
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
     * Returns the relation of the author to the repository.
     *
     * @return the relation of the author to the repository
     */
    public String getAuthorAssociation() {
        return authorAssociation;
    }

    /**
     * Sets the relation of the author to the repository.
     *
     * @param authorAssociation the relation of the author to the repository
     */
    public void setAuthorAssociation(String authorAssociation) {
        this.authorAssociation = authorAssociation;
    }

    /**
     * Returns the file, for comments on a diff.
     *
     * @return the file, for comments on a diff
     */
    public String getPath() {
        return path;
    }

    /**
     * Sets the file, for comments on a diff.
     *
     * @param path the file, for comments on a diff
     */
    public void setPath(String path) {
        this.path = path;
    }

    /**
     * Returns the line, for comments on a diff.
     *
     * @return the line, for comments on a diff
     */
    public Integer getLine() {
        return line;
    }

    /**
     * Sets the line, for comments on a diff.
     *
     * @param line the line, for comments on a diff
     */
    public void setLine(Integer line) {
        this.line = line;
    }

    /**
     * Returns the commit SHA, for comments on a diff.
     *
     * @return the commit SHA, for comments on a diff
     */
    public String getCommitId() {
        return commitId;
    }

    /**
     * Sets the commit SHA, for comments on a diff.
     *
     * @param commitId the commit SHA, for comments on a diff
     */
    public void setCommitId(String commitId) {
        this.commitId = commitId;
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
}
