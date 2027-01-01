package com.github.reactive.client.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** The difference between two commits or branches. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Comparison {
    private String status;
    @JsonProperty("ahead_by")
    private Integer aheadBy;
    @JsonProperty("behind_by")
    private Integer behindBy;
    @JsonProperty("total_commits")
    private Integer totalCommits;
    private List<Commit> commits;
    private List<FileChange> files;
    @JsonProperty("html_url")
    private String htmlUrl;

    /**
     * Returns the relation: ahead, behind, diverged or identical.
     *
     * @return the relation: ahead, behind, diverged or identical
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the relation: ahead, behind, diverged or identical.
     *
     * @param status the relation: ahead, behind, diverged or identical
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Returns the number of commits only on the head side.
     *
     * @return the number of commits only on the head side
     */
    public Integer getAheadBy() {
        return aheadBy;
    }

    /**
     * Sets the number of commits only on the head side.
     *
     * @param aheadBy the number of commits only on the head side
     */
    public void setAheadBy(Integer aheadBy) {
        this.aheadBy = aheadBy;
    }

    /**
     * Returns the number of commits only on the base side.
     *
     * @return the number of commits only on the base side
     */
    public Integer getBehindBy() {
        return behindBy;
    }

    /**
     * Sets the number of commits only on the base side.
     *
     * @param behindBy the number of commits only on the base side
     */
    public void setBehindBy(Integer behindBy) {
        this.behindBy = behindBy;
    }

    /**
     * Returns the number of commits in the comparison.
     *
     * @return the number of commits in the comparison
     */
    public Integer getTotalCommits() {
        return totalCommits;
    }

    /**
     * Sets the number of commits in the comparison.
     *
     * @param totalCommits the number of commits in the comparison
     */
    public void setTotalCommits(Integer totalCommits) {
        this.totalCommits = totalCommits;
    }

    /**
     * Returns the commits.
     *
     * @return the commits
     */
    public List<Commit> getCommits() {
        return commits;
    }

    /**
     * Sets the commits.
     *
     * @param commits the commits
     */
    public void setCommits(List<Commit> commits) {
        this.commits = commits;
    }

    /**
     * Returns the changed files.
     *
     * @return the changed files
     */
    public List<FileChange> getFiles() {
        return files;
    }

    /**
     * Sets the changed files.
     *
     * @param files the changed files
     */
    public void setFiles(List<FileChange> files) {
        this.files = files;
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
