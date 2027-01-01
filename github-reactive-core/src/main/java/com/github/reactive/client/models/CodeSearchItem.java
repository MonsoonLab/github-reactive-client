package com.github.reactive.client.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** A file found by a code search. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CodeSearchItem {
    private String name;
    private String path;
    private String sha;
    private String url;
    @JsonProperty("html_url")
    private String htmlUrl;
    private Repository repository;
    private Double score;

    /**
     * Returns the file name.
     *
     * @return the file name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the file name.
     *
     * @param name the file name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the path within the repository.
     *
     * @return the path within the repository
     */
    public String getPath() {
        return path;
    }

    /**
     * Sets the path within the repository.
     *
     * @param path the path within the repository
     */
    public void setPath(String path) {
        this.path = path;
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
     * Returns the API URL.
     *
     * @return the API URL
     */
    public String getUrl() {
        return url;
    }

    /**
     * Sets the API URL.
     *
     * @param url the API URL
     */
    public void setUrl(String url) {
        this.url = url;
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
     * Returns the repository.
     *
     * @return the repository
     */
    public Repository getRepository() {
        return repository;
    }

    /**
     * Sets the repository.
     *
     * @param repository the repository
     */
    public void setRepository(Repository repository) {
        this.repository = repository;
    }

    /**
     * Returns the relevance.
     *
     * @return the relevance
     */
    public Double getScore() {
        return score;
    }

    /**
     * Sets the relevance.
     *
     * @param score the relevance
     */
    public void setScore(Double score) {
        this.score = score;
    }
}
