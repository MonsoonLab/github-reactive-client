package com.github.reactive.client.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** A file changed by a commit, a comparison or a pull request. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class FileChange {
    private String filename;
    @JsonProperty("previous_filename")
    private String previousFilename;
    private String status;
    private String sha;
    private Integer additions;
    private Integer deletions;
    private Integer changes;
    private String patch;
    @JsonProperty("blob_url")
    private String blobUrl;
    @JsonProperty("raw_url")
    private String rawUrl;

    /**
     * Returns the path of the file.
     *
     * @return the path of the file
     */
    public String getFilename() {
        return filename;
    }

    /**
     * Sets the path of the file.
     *
     * @param filename the path of the file
     */
    public void setFilename(String filename) {
        this.filename = filename;
    }

    /**
     * Returns the former path of a renamed file.
     *
     * @return the former path of a renamed file
     */
    public String getPreviousFilename() {
        return previousFilename;
    }

    /**
     * Sets the former path of a renamed file.
     *
     * @param previousFilename the former path of a renamed file
     */
    public void setPreviousFilename(String previousFilename) {
        this.previousFilename = previousFilename;
    }

    /**
     * Returns the kind of change, such as added, modified, removed or renamed.
     *
     * @return the kind of change, such as added, modified, removed or renamed
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the kind of change, such as added, modified, removed or renamed.
     *
     * @param status the kind of change, such as added, modified, removed or renamed
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Returns the blob SHA.
     *
     * @return the blob SHA
     */
    public String getSha() {
        return sha;
    }

    /**
     * Sets the blob SHA.
     *
     * @param sha the blob SHA
     */
    public void setSha(String sha) {
        this.sha = sha;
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
     * Returns the number of changed lines.
     *
     * @return the number of changed lines
     */
    public Integer getChanges() {
        return changes;
    }

    /**
     * Sets the number of changed lines.
     *
     * @param changes the number of changed lines
     */
    public void setChanges(Integer changes) {
        this.changes = changes;
    }

    /**
     * Returns the diff, or null for binary and very large files.
     *
     * @return the diff, or null for binary and very large files
     */
    public String getPatch() {
        return patch;
    }

    /**
     * Sets the diff, or null for binary and very large files.
     *
     * @param patch the diff, or null for binary and very large files
     */
    public void setPatch(String patch) {
        this.patch = patch;
    }

    /**
     * Returns the web page URL.
     *
     * @return the web page URL
     */
    public String getBlobUrl() {
        return blobUrl;
    }

    /**
     * Sets the web page URL.
     *
     * @param blobUrl the web page URL
     */
    public void setBlobUrl(String blobUrl) {
        this.blobUrl = blobUrl;
    }

    /**
     * Returns the download URL.
     *
     * @return the download URL
     */
    public String getRawUrl() {
        return rawUrl;
    }

    /**
     * Sets the download URL.
     *
     * @param rawUrl the download URL
     */
    public void setRawUrl(String rawUrl) {
        this.rawUrl = rawUrl;
    }
}
