package com.github.reactive.client.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** A branch of a repository. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Branch {
    private String name;
    private Commit commit;
    @JsonProperty("protected")
    private Boolean isProtected;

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
     * Returns the latest commit.
     *
     * @return the latest commit
     */
    public Commit getCommit() {
        return commit;
    }

    /**
     * Sets the latest commit.
     *
     * @param commit the latest commit
     */
    public void setCommit(Commit commit) {
        this.commit = commit;
    }

    /**
     * Returns whether the branch is protected.
     *
     * @return whether the branch is protected
     */
    public Boolean getIsProtected() {
        return isProtected;
    }

    /**
     * Sets whether the branch is protected.
     *
     * @param isProtected whether the branch is protected
     */
    public void setIsProtected(Boolean isProtected) {
        this.isProtected = isProtected;
    }
}
