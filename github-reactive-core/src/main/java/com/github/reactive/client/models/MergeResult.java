package com.github.reactive.client.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** The result of merging a pull request. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class MergeResult {
    private Boolean merged;
    private String message;
    private String sha;

    /**
     * Returns whether the merge succeeded.
     *
     * @return whether the merge succeeded
     */
    public Boolean getMerged() {
        return merged;
    }

    /**
     * Sets whether the merge succeeded.
     *
     * @param merged whether the merge succeeded
     */
    public void setMerged(Boolean merged) {
        this.merged = merged;
    }

    /**
     * Returns the explanation.
     *
     * @return the explanation
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the explanation.
     *
     * @param message the explanation
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Returns the SHA of the merge commit.
     *
     * @return the SHA of the merge commit
     */
    public String getSha() {
        return sha;
    }

    /**
     * Sets the SHA of the merge commit.
     *
     * @param sha the SHA of the merge commit
     */
    public void setSha(String sha) {
        this.sha = sha;
    }
}
