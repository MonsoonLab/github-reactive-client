package com.github.reactive.client.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.Map;

/** A gist. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Gist {
    private String id;
    private String description;
    @JsonProperty("public")
    private Boolean isPublic;
    private Map<String, GistFile> files;
    private Integer comments;
    private User owner;
    private String url;
    @JsonProperty("html_url")
    private String htmlUrl;
    @JsonProperty("git_pull_url")
    private String gitPullUrl;
    @JsonProperty("created_at")
    private Instant createdAt;
    @JsonProperty("updated_at")
    private Instant updatedAt;

    /**
     * Returns the unique id.
     *
     * @return the unique id
     */
    public String getId() {
        return id;
    }

    /**
     * Sets the unique id.
     *
     * @param id the unique id
     */
    public void setId(String id) {
        this.id = id;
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
     * Returns whether the gist is public.
     *
     * @return whether the gist is public
     */
    public Boolean getIsPublic() {
        return isPublic;
    }

    /**
     * Sets whether the gist is public.
     *
     * @param isPublic whether the gist is public
     */
    public void setIsPublic(Boolean isPublic) {
        this.isPublic = isPublic;
    }

    /**
     * Returns the files by name.
     *
     * @return the files by name
     */
    public Map<String, GistFile> getFiles() {
        return files;
    }

    /**
     * Sets the files by name.
     *
     * @param files the files by name
     */
    public void setFiles(Map<String, GistFile> files) {
        this.files = files;
    }

    /**
     * Returns the number of comments.
     *
     * @return the number of comments
     */
    public Integer getComments() {
        return comments;
    }

    /**
     * Sets the number of comments.
     *
     * @param comments the number of comments
     */
    public void setComments(Integer comments) {
        this.comments = comments;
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
     * Returns the clone URL.
     *
     * @return the clone URL
     */
    public String getGitPullUrl() {
        return gitPullUrl;
    }

    /**
     * Sets the clone URL.
     *
     * @param gitPullUrl the clone URL
     */
    public void setGitPullUrl(String gitPullUrl) {
        this.gitPullUrl = gitPullUrl;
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

    /** A file of a gist. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class GistFile {
        private String filename;
        private String type;
        private String language;
        @JsonProperty("raw_url")
        private String rawUrl;
        private Integer size;
        private Boolean truncated;
        private String content;

        /**
         * Returns the name.
         *
         * @return the name
         */
        public String getFilename() {
            return filename;
        }

        /**
         * Sets the name.
         *
         * @param filename the name
         */
        public void setFilename(String filename) {
            this.filename = filename;
        }

        /**
         * Returns the media type.
         *
         * @return the media type
         */
        public String getType() {
            return type;
        }

        /**
         * Sets the media type.
         *
         * @param type the media type
         */
        public void setType(String type) {
            this.type = type;
        }

        /**
         * Returns the programming language.
         *
         * @return the programming language
         */
        public String getLanguage() {
            return language;
        }

        /**
         * Sets the programming language.
         *
         * @param language the programming language
         */
        public void setLanguage(String language) {
            this.language = language;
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

        /**
         * Returns the size in bytes.
         *
         * @return the size in bytes
         */
        public Integer getSize() {
            return size;
        }

        /**
         * Sets the size in bytes.
         *
         * @param size the size in bytes
         */
        public void setSize(Integer size) {
            this.size = size;
        }

        /**
         * Returns whether the content is cut off.
         *
         * @return whether the content is cut off
         */
        public Boolean getTruncated() {
            return truncated;
        }

        /**
         * Sets whether the content is cut off.
         *
         * @param truncated whether the content is cut off
         */
        public void setTruncated(Boolean truncated) {
            this.truncated = truncated;
        }

        /**
         * Returns the content, filled when the gist is fetched individually.
         *
         * @return the content, filled when the gist is fetched individually
         */
        public String getContent() {
            return content;
        }

        /**
         * Sets the content, filled when the gist is fetched individually.
         *
         * @param content the content, filled when the gist is fetched individually
         */
        public void setContent(String content) {
            this.content = content;
        }
    }
}
