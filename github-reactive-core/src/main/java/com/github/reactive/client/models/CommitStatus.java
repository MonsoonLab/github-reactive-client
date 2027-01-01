package com.github.reactive.client.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

/** A status that an external service reported for a commit. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CommitStatus {
    private Long id;
    private String state;
    private String context;
    private String description;
    @JsonProperty("target_url")
    private String targetUrl;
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
     * Returns the state: error, failure, pending or success.
     *
     * @return the state: error, failure, pending or success
     */
    public String getState() {
        return state;
    }

    /**
     * Sets the state: error, failure, pending or success.
     *
     * @param state the state: error, failure, pending or success
     */
    public void setState(String state) {
        this.state = state;
    }

    /**
     * Returns the name of the reporting service.
     *
     * @return the name of the reporting service
     */
    public String getContext() {
        return context;
    }

    /**
     * Sets the name of the reporting service.
     *
     * @param context the name of the reporting service
     */
    public void setContext(String context) {
        this.context = context;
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
     * Returns the details URL.
     *
     * @return the details URL
     */
    public String getTargetUrl() {
        return targetUrl;
    }

    /**
     * Sets the details URL.
     *
     * @param targetUrl the details URL
     */
    public void setTargetUrl(String targetUrl) {
        this.targetUrl = targetUrl;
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
