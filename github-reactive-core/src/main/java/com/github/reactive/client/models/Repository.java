package com.github.reactive.client.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

/** A GitHub repository. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Repository {
    private Long id;
    private String name;
    @JsonProperty("full_name")
    private String fullName;
    private String description;
    @JsonProperty("private")
    private Boolean isPrivate;
    @JsonProperty("fork")
    private Boolean isFork;
    private Boolean archived;
    private String visibility;
    private String url;
    @JsonProperty("html_url")
    private String htmlUrl;
    @JsonProperty("clone_url")
    private String cloneUrl;
    @JsonProperty("ssh_url")
    private String sshUrl;
    private String homepage;
    @JsonProperty("default_branch")
    private String defaultBranch;
    private String language;
    private List<String> topics;
    private License license;
    private Integer size;
    @JsonProperty("stargazers_count")
    private Integer stargazersCount;
    @JsonProperty("watchers_count")
    private Integer watchersCount;
    @JsonProperty("forks_count")
    private Integer forksCount;
    @JsonProperty("open_issues_count")
    private Integer openIssuesCount;
    private User owner;
    @JsonProperty("created_at")
    private Instant createdAt;
    @JsonProperty("updated_at")
    private Instant updatedAt;
    @JsonProperty("pushed_at")
    private Instant pushedAt;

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
     * Returns the name without the owner.
     *
     * @return the name without the owner
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name without the owner.
     *
     * @param name the name without the owner
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the name including the owner, such as MonsoonLab/github-reactive-client.
     *
     * @return the name including the owner, such as MonsoonLab/github-reactive-client
     */
    public String getFullName() {
        return fullName;
    }

    /**
     * Sets the name including the owner, such as MonsoonLab/github-reactive-client.
     *
     * @param fullName the name including the owner, such as MonsoonLab/github-reactive-client
     */
    public void setFullName(String fullName) {
        this.fullName = fullName;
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
     * Returns whether the repository is private.
     *
     * @return whether the repository is private
     */
    public Boolean getIsPrivate() {
        return isPrivate;
    }

    /**
     * Sets whether the repository is private.
     *
     * @param isPrivate whether the repository is private
     */
    public void setIsPrivate(Boolean isPrivate) {
        this.isPrivate = isPrivate;
    }

    /**
     * Returns whether the repository is a fork.
     *
     * @return whether the repository is a fork
     */
    public Boolean getIsFork() {
        return isFork;
    }

    /**
     * Sets whether the repository is a fork.
     *
     * @param isFork whether the repository is a fork
     */
    public void setIsFork(Boolean isFork) {
        this.isFork = isFork;
    }

    /**
     * Returns whether the repository is archived and read-only.
     *
     * @return whether the repository is archived and read-only
     */
    public Boolean getArchived() {
        return archived;
    }

    /**
     * Sets whether the repository is archived and read-only.
     *
     * @param archived whether the repository is archived and read-only
     */
    public void setArchived(Boolean archived) {
        this.archived = archived;
    }

    /**
     * Returns the visibility: public, private or internal.
     *
     * @return the visibility: public, private or internal
     */
    public String getVisibility() {
        return visibility;
    }

    /**
     * Sets the visibility: public, private or internal.
     *
     * @param visibility the visibility: public, private or internal
     */
    public void setVisibility(String visibility) {
        this.visibility = visibility;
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
     * Returns the HTTPS clone URL.
     *
     * @return the HTTPS clone URL
     */
    public String getCloneUrl() {
        return cloneUrl;
    }

    /**
     * Sets the HTTPS clone URL.
     *
     * @param cloneUrl the HTTPS clone URL
     */
    public void setCloneUrl(String cloneUrl) {
        this.cloneUrl = cloneUrl;
    }

    /**
     * Returns the SSH clone URL.
     *
     * @return the SSH clone URL
     */
    public String getSshUrl() {
        return sshUrl;
    }

    /**
     * Sets the SSH clone URL.
     *
     * @param sshUrl the SSH clone URL
     */
    public void setSshUrl(String sshUrl) {
        this.sshUrl = sshUrl;
    }

    /**
     * Returns the homepage URL.
     *
     * @return the homepage URL
     */
    public String getHomepage() {
        return homepage;
    }

    /**
     * Sets the homepage URL.
     *
     * @param homepage the homepage URL
     */
    public void setHomepage(String homepage) {
        this.homepage = homepage;
    }

    /**
     * Returns the default branch.
     *
     * @return the default branch
     */
    public String getDefaultBranch() {
        return defaultBranch;
    }

    /**
     * Sets the default branch.
     *
     * @param defaultBranch the default branch
     */
    public void setDefaultBranch(String defaultBranch) {
        this.defaultBranch = defaultBranch;
    }

    /**
     * Returns the main programming language.
     *
     * @return the main programming language
     */
    public String getLanguage() {
        return language;
    }

    /**
     * Sets the main programming language.
     *
     * @param language the main programming language
     */
    public void setLanguage(String language) {
        this.language = language;
    }

    /**
     * Returns the topics.
     *
     * @return the topics
     */
    public List<String> getTopics() {
        return topics;
    }

    /**
     * Sets the topics.
     *
     * @param topics the topics
     */
    public void setTopics(List<String> topics) {
        this.topics = topics;
    }

    /**
     * Returns the license.
     *
     * @return the license
     */
    public License getLicense() {
        return license;
    }

    /**
     * Sets the license.
     *
     * @param license the license
     */
    public void setLicense(License license) {
        this.license = license;
    }

    /**
     * Returns the size in kilobytes.
     *
     * @return the size in kilobytes
     */
    public Integer getSize() {
        return size;
    }

    /**
     * Sets the size in kilobytes.
     *
     * @param size the size in kilobytes
     */
    public void setSize(Integer size) {
        this.size = size;
    }

    /**
     * Returns the number of stars.
     *
     * @return the number of stars
     */
    public Integer getStargazersCount() {
        return stargazersCount;
    }

    /**
     * Sets the number of stars.
     *
     * @param stargazersCount the number of stars
     */
    public void setStargazersCount(Integer stargazersCount) {
        this.stargazersCount = stargazersCount;
    }

    /**
     * Returns the number of stars, under the name GitHub kept for compatibility.
     *
     * @return the number of stars, under the name GitHub kept for compatibility
     */
    public Integer getWatchersCount() {
        return watchersCount;
    }

    /**
     * Sets the number of stars, under the name GitHub kept for compatibility.
     *
     * @param watchersCount the number of stars, under the name GitHub kept for compatibility
     */
    public void setWatchersCount(Integer watchersCount) {
        this.watchersCount = watchersCount;
    }

    /**
     * Returns the number of forks.
     *
     * @return the number of forks
     */
    public Integer getForksCount() {
        return forksCount;
    }

    /**
     * Sets the number of forks.
     *
     * @param forksCount the number of forks
     */
    public void setForksCount(Integer forksCount) {
        this.forksCount = forksCount;
    }

    /**
     * Returns the number of open issues and pull requests.
     *
     * @return the number of open issues and pull requests
     */
    public Integer getOpenIssuesCount() {
        return openIssuesCount;
    }

    /**
     * Sets the number of open issues and pull requests.
     *
     * @param openIssuesCount the number of open issues and pull requests
     */
    public void setOpenIssuesCount(Integer openIssuesCount) {
        this.openIssuesCount = openIssuesCount;
    }

    /**
     * Returns the owner.
     *
     * @return the owner
     */
    public User getOwner() {
        return owner;
    }

    /**
     * Sets the owner.
     *
     * @param owner the owner
     */
    public void setOwner(User owner) {
        this.owner = owner;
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
     * Returns the time of the last push.
     *
     * @return the time of the last push
     */
    public Instant getPushedAt() {
        return pushedAt;
    }

    /**
     * Sets the time of the last push.
     *
     * @param pushedAt the time of the last push
     */
    public void setPushedAt(Instant pushedAt) {
        this.pushedAt = pushedAt;
    }

    /** The license of a repository. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class License {
        private String key;
        private String name;
        @JsonProperty("spdx_id")
        private String spdxId;

        /**
         * Returns the license key, such as mit.
         *
         * @return the license key, such as mit
         */
        public String getKey() {
            return key;
        }

        /**
         * Sets the license key, such as mit.
         *
         * @param key the license key, such as mit
         */
        public void setKey(String key) {
            this.key = key;
        }

        /**
         * Returns the license name.
         *
         * @return the license name
         */
        public String getName() {
            return name;
        }

        /**
         * Sets the license name.
         *
         * @param name the license name
         */
        public void setName(String name) {
            this.name = name;
        }

        /**
         * Returns the SPDX identifier.
         *
         * @return the SPDX identifier
         */
        public String getSpdxId() {
            return spdxId;
        }

        /**
         * Sets the SPDX identifier.
         *
         * @param spdxId the SPDX identifier
         */
        public void setSpdxId(String spdxId) {
            this.spdxId = spdxId;
        }
    }
}
