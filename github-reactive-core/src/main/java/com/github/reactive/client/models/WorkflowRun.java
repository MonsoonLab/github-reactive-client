package com.github.reactive.client.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

/** A run of a GitHub Actions workflow. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class WorkflowRun {
    private Long id;
    private String name;
    @JsonProperty("display_title")
    private String displayTitle;
    @JsonProperty("workflow_id")
    private Long workflowId;
    @JsonProperty("run_number")
    private Integer runNumber;
    @JsonProperty("run_attempt")
    private Integer runAttempt;
    private String event;
    private String status;
    private String conclusion;
    @JsonProperty("head_branch")
    private String headBranch;
    @JsonProperty("head_sha")
    private String headSha;
    private User actor;
    @JsonProperty("html_url")
    private String htmlUrl;
    @JsonProperty("created_at")
    private Instant createdAt;
    @JsonProperty("updated_at")
    private Instant updatedAt;
    @JsonProperty("run_started_at")
    private Instant runStartedAt;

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
     * Returns the workflow name.
     *
     * @return the workflow name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the workflow name.
     *
     * @param name the workflow name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the title of the run.
     *
     * @return the title of the run
     */
    public String getDisplayTitle() {
        return displayTitle;
    }

    /**
     * Sets the title of the run.
     *
     * @param displayTitle the title of the run
     */
    public void setDisplayTitle(String displayTitle) {
        this.displayTitle = displayTitle;
    }

    /**
     * Returns the workflow id.
     *
     * @return the workflow id
     */
    public Long getWorkflowId() {
        return workflowId;
    }

    /**
     * Sets the workflow id.
     *
     * @param workflowId the workflow id
     */
    public void setWorkflowId(Long workflowId) {
        this.workflowId = workflowId;
    }

    /**
     * Returns the sequence number within the workflow.
     *
     * @return the sequence number within the workflow
     */
    public Integer getRunNumber() {
        return runNumber;
    }

    /**
     * Sets the sequence number within the workflow.
     *
     * @param runNumber the sequence number within the workflow
     */
    public void setRunNumber(Integer runNumber) {
        this.runNumber = runNumber;
    }

    /**
     * Returns the attempt number.
     *
     * @return the attempt number
     */
    public Integer getRunAttempt() {
        return runAttempt;
    }

    /**
     * Sets the attempt number.
     *
     * @param runAttempt the attempt number
     */
    public void setRunAttempt(Integer runAttempt) {
        this.runAttempt = runAttempt;
    }

    /**
     * Returns the event that started the run.
     *
     * @return the event that started the run
     */
    public String getEvent() {
        return event;
    }

    /**
     * Sets the event that started the run.
     *
     * @param event the event that started the run
     */
    public void setEvent(String event) {
        this.event = event;
    }

    /**
     * Returns the status, such as queued, in_progress or completed.
     *
     * @return the status, such as queued, in_progress or completed
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the status, such as queued, in_progress or completed.
     *
     * @param status the status, such as queued, in_progress or completed
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Returns the conclusion, such as success or failure, or null while running.
     *
     * @return the conclusion, such as success or failure, or null while running
     */
    public String getConclusion() {
        return conclusion;
    }

    /**
     * Sets the conclusion, such as success or failure, or null while running.
     *
     * @param conclusion the conclusion, such as success or failure, or null while running
     */
    public void setConclusion(String conclusion) {
        this.conclusion = conclusion;
    }

    /**
     * Returns the branch.
     *
     * @return the branch
     */
    public String getHeadBranch() {
        return headBranch;
    }

    /**
     * Sets the branch.
     *
     * @param headBranch the branch
     */
    public void setHeadBranch(String headBranch) {
        this.headBranch = headBranch;
    }

    /**
     * Returns the commit SHA.
     *
     * @return the commit SHA
     */
    public String getHeadSha() {
        return headSha;
    }

    /**
     * Sets the commit SHA.
     *
     * @param headSha the commit SHA
     */
    public void setHeadSha(String headSha) {
        this.headSha = headSha;
    }

    /**
     * Returns the user who started the run.
     *
     * @return the user who started the run
     */
    public User getActor() {
        return actor;
    }

    /**
     * Sets the user who started the run.
     *
     * @param actor the user who started the run
     */
    public void setActor(User actor) {
        this.actor = actor;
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
     * Returns the start time.
     *
     * @return the start time
     */
    public Instant getRunStartedAt() {
        return runStartedAt;
    }

    /**
     * Sets the start time.
     *
     * @param runStartedAt the start time
     */
    public void setRunStartedAt(Instant runStartedAt) {
        this.runStartedAt = runStartedAt;
    }
}
