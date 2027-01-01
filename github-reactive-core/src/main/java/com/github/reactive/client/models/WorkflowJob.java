package com.github.reactive.client.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

/** A job of a workflow run. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class WorkflowJob {
    private Long id;
    @JsonProperty("run_id")
    private Long runId;
    private String name;
    private String status;
    private String conclusion;
    private List<Step> steps;
    private List<String> labels;
    @JsonProperty("runner_name")
    private String runnerName;
    @JsonProperty("html_url")
    private String htmlUrl;
    @JsonProperty("started_at")
    private Instant startedAt;
    @JsonProperty("completed_at")
    private Instant completedAt;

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
     * Returns the id of the run.
     *
     * @return the id of the run
     */
    public Long getRunId() {
        return runId;
    }

    /**
     * Sets the id of the run.
     *
     * @param runId the id of the run
     */
    public void setRunId(Long runId) {
        this.runId = runId;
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
     * Returns the steps.
     *
     * @return the steps
     */
    public List<Step> getSteps() {
        return steps;
    }

    /**
     * Sets the steps.
     *
     * @param steps the steps
     */
    public void setSteps(List<Step> steps) {
        this.steps = steps;
    }

    /**
     * Returns the runner labels.
     *
     * @return the runner labels
     */
    public List<String> getLabels() {
        return labels;
    }

    /**
     * Sets the runner labels.
     *
     * @param labels the runner labels
     */
    public void setLabels(List<String> labels) {
        this.labels = labels;
    }

    /**
     * Returns the runner name.
     *
     * @return the runner name
     */
    public String getRunnerName() {
        return runnerName;
    }

    /**
     * Sets the runner name.
     *
     * @param runnerName the runner name
     */
    public void setRunnerName(String runnerName) {
        this.runnerName = runnerName;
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
     * Returns the start time.
     *
     * @return the start time
     */
    public Instant getStartedAt() {
        return startedAt;
    }

    /**
     * Sets the start time.
     *
     * @param startedAt the start time
     */
    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    /**
     * Returns the completion time.
     *
     * @return the completion time
     */
    public Instant getCompletedAt() {
        return completedAt;
    }

    /**
     * Sets the completion time.
     *
     * @param completedAt the completion time
     */
    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
    }

    /** A step of a job. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Step {
        private String name;
        private Integer number;
        private String status;
        private String conclusion;
        @JsonProperty("started_at")
        private Instant startedAt;
        @JsonProperty("completed_at")
        private Instant completedAt;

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
         * Returns the position within the job.
         *
         * @return the position within the job
         */
        public Integer getNumber() {
            return number;
        }

        /**
         * Sets the position within the job.
         *
         * @param number the position within the job
         */
        public void setNumber(Integer number) {
            this.number = number;
        }

        /**
         * Returns the status.
         *
         * @return the status
         */
        public String getStatus() {
            return status;
        }

        /**
         * Sets the status.
         *
         * @param status the status
         */
        public void setStatus(String status) {
            this.status = status;
        }

        /**
         * Returns the conclusion, or null while running.
         *
         * @return the conclusion, or null while running
         */
        public String getConclusion() {
            return conclusion;
        }

        /**
         * Sets the conclusion, or null while running.
         *
         * @param conclusion the conclusion, or null while running
         */
        public void setConclusion(String conclusion) {
            this.conclusion = conclusion;
        }

        /**
         * Returns the start time.
         *
         * @return the start time
         */
        public Instant getStartedAt() {
            return startedAt;
        }

        /**
         * Sets the start time.
         *
         * @param startedAt the start time
         */
        public void setStartedAt(Instant startedAt) {
            this.startedAt = startedAt;
        }

        /**
         * Returns the completion time.
         *
         * @return the completion time
         */
        public Instant getCompletedAt() {
            return completedAt;
        }

        /**
         * Sets the completion time.
         *
         * @param completedAt the completion time
         */
        public void setCompletedAt(Instant completedAt) {
            this.completedAt = completedAt;
        }
    }
}
