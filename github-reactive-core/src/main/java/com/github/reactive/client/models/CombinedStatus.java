package com.github.reactive.client.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** The combined statuses of a commit. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CombinedStatus {
    private String state;
    private String sha;
    @JsonProperty("total_count")
    private Integer totalCount;
    private List<CommitStatus> statuses;

    /**
     * Returns the combined state: failure, pending or success.
     *
     * @return the combined state: failure, pending or success
     */
    public String getState() {
        return state;
    }

    /**
     * Sets the combined state: failure, pending or success.
     *
     * @param state the combined state: failure, pending or success
     */
    public void setState(String state) {
        this.state = state;
    }

    /**
     * Returns the commit SHA.
     *
     * @return the commit SHA
     */
    public String getSha() {
        return sha;
    }

    /**
     * Sets the commit SHA.
     *
     * @param sha the commit SHA
     */
    public void setSha(String sha) {
        this.sha = sha;
    }

    /**
     * Returns the number of statuses.
     *
     * @return the number of statuses
     */
    public Integer getTotalCount() {
        return totalCount;
    }

    /**
     * Sets the number of statuses.
     *
     * @param totalCount the number of statuses
     */
    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }

    /**
     * Returns the latest status of each service.
     *
     * @return the latest status of each service
     */
    public List<CommitStatus> getStatuses() {
        return statuses;
    }

    /**
     * Sets the latest status of each service.
     *
     * @param statuses the latest status of each service
     */
    public void setStatuses(List<CommitStatus> statuses) {
        this.statuses = statuses;
    }
}
