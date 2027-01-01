package com.github.reactive.client.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

/** A GitHub Actions workflow. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Workflow {
    private Long id;
    private String name;
    private String path;
    private String state;
    @JsonProperty("html_url")
    private String htmlUrl;
    @JsonProperty("badge_url")
    private String badgeUrl;
    @JsonProperty("created_at")
    private Instant createdAt;
    @JsonProperty("updated_at")
    private Instant updatedAt;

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
     * Returns the path of the workflow file.
     *
     * @return the path of the workflow file
     */
    public String getPath() {
        return path;
    }

    /**
     * Sets the path of the workflow file.
     *
     * @param path the path of the workflow file
     */
    public void setPath(String path) {
        this.path = path;
    }

    /**
     * Returns the state, such as active or disabled_manually.
     *
     * @return the state, such as active or disabled_manually
     */
    public String getState() {
        return state;
    }

    /**
     * Sets the state, such as active or disabled_manually.
     *
     * @param state the state, such as active or disabled_manually
     */
    public void setState(String state) {
        this.state = state;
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
     * Returns the status badge URL.
     *
     * @return the status badge URL
     */
    public String getBadgeUrl() {
        return badgeUrl;
    }

    /**
     * Sets the status badge URL.
     *
     * @param badgeUrl the status badge URL
     */
    public void setBadgeUrl(String badgeUrl) {
        this.badgeUrl = badgeUrl;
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
}
