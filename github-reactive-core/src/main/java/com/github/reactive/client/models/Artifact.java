package com.github.reactive.client.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

/** A file uploaded by a workflow run. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Artifact {
    private Long id;
    private String name;
    @JsonProperty("size_in_bytes")
    private Long sizeInBytes;
    private Boolean expired;
    @JsonProperty("archive_download_url")
    private String archiveDownloadUrl;
    @JsonProperty("created_at")
    private Instant createdAt;
    @JsonProperty("expires_at")
    private Instant expiresAt;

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
     * Returns the size in bytes.
     *
     * @return the size in bytes
     */
    public Long getSizeInBytes() {
        return sizeInBytes;
    }

    /**
     * Sets the size in bytes.
     *
     * @param sizeInBytes the size in bytes
     */
    public void setSizeInBytes(Long sizeInBytes) {
        this.sizeInBytes = sizeInBytes;
    }

    /**
     * Returns whether the artifact has expired.
     *
     * @return whether the artifact has expired
     */
    public Boolean getExpired() {
        return expired;
    }

    /**
     * Sets whether the artifact has expired.
     *
     * @param expired whether the artifact has expired
     */
    public void setExpired(Boolean expired) {
        this.expired = expired;
    }

    /**
     * Returns the API URL of the zip archive.
     *
     * @return the API URL of the zip archive
     */
    public String getArchiveDownloadUrl() {
        return archiveDownloadUrl;
    }

    /**
     * Sets the API URL of the zip archive.
     *
     * @param archiveDownloadUrl the API URL of the zip archive
     */
    public void setArchiveDownloadUrl(String archiveDownloadUrl) {
        this.archiveDownloadUrl = archiveDownloadUrl;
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
     * Returns the expiration time.
     *
     * @return the expiration time
     */
    public Instant getExpiresAt() {
        return expiresAt;
    }

    /**
     * Sets the expiration time.
     *
     * @param expiresAt the expiration time
     */
    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }
}
