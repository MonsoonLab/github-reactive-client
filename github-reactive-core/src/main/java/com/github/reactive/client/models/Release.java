package com.github.reactive.client.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;

/** A release of a repository. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Release {
    private Long id;
    @JsonProperty("tag_name")
    private String tagName;
    @JsonProperty("target_commitish")
    private String targetCommitish;
    private String name;
    private String body;
    private Boolean draft;
    private Boolean prerelease;
    private User author;
    private List<Asset> assets;
    private String url;
    @JsonProperty("html_url")
    private String htmlUrl;
    @JsonProperty("tarball_url")
    private String tarballUrl;
    @JsonProperty("zipball_url")
    private String zipballUrl;
    @JsonProperty("created_at")
    private Instant createdAt;
    @JsonProperty("published_at")
    private Instant publishedAt;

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
     * Returns the tag.
     *
     * @return the tag
     */
    public String getTagName() {
        return tagName;
    }

    /**
     * Sets the tag.
     *
     * @param tagName the tag
     */
    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    /**
     * Returns the branch or commit the tag is created from.
     *
     * @return the branch or commit the tag is created from
     */
    public String getTargetCommitish() {
        return targetCommitish;
    }

    /**
     * Sets the branch or commit the tag is created from.
     *
     * @param targetCommitish the branch or commit the tag is created from
     */
    public void setTargetCommitish(String targetCommitish) {
        this.targetCommitish = targetCommitish;
    }

    /**
     * Returns the title.
     *
     * @return the title
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the title.
     *
     * @param name the title
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the release notes in Markdown.
     *
     * @return the release notes in Markdown
     */
    public String getBody() {
        return body;
    }

    /**
     * Sets the release notes in Markdown.
     *
     * @param body the release notes in Markdown
     */
    public void setBody(String body) {
        this.body = body;
    }

    /**
     * Returns whether this is an unpublished draft.
     *
     * @return whether this is an unpublished draft
     */
    public Boolean getDraft() {
        return draft;
    }

    /**
     * Sets whether this is an unpublished draft.
     *
     * @param draft whether this is an unpublished draft
     */
    public void setDraft(Boolean draft) {
        this.draft = draft;
    }

    /**
     * Returns whether this is a prerelease.
     *
     * @return whether this is a prerelease
     */
    public Boolean getPrerelease() {
        return prerelease;
    }

    /**
     * Sets whether this is a prerelease.
     *
     * @param prerelease whether this is a prerelease
     */
    public void setPrerelease(Boolean prerelease) {
        this.prerelease = prerelease;
    }

    /**
     * Returns the author.
     *
     * @return the author
     */
    public User getAuthor() {
        return author;
    }

    /**
     * Sets the author.
     *
     * @param author the author
     */
    public void setAuthor(User author) {
        this.author = author;
    }

    /**
     * Returns the attached files.
     *
     * @return the attached files
     */
    public List<Asset> getAssets() {
        return assets;
    }

    /**
     * Sets the attached files.
     *
     * @param assets the attached files
     */
    public void setAssets(List<Asset> assets) {
        this.assets = assets;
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
     * Returns the source archive URL in tar format.
     *
     * @return the source archive URL in tar format
     */
    public String getTarballUrl() {
        return tarballUrl;
    }

    /**
     * Sets the source archive URL in tar format.
     *
     * @param tarballUrl the source archive URL in tar format
     */
    public void setTarballUrl(String tarballUrl) {
        this.tarballUrl = tarballUrl;
    }

    /**
     * Returns the source archive URL in zip format.
     *
     * @return the source archive URL in zip format
     */
    public String getZipballUrl() {
        return zipballUrl;
    }

    /**
     * Sets the source archive URL in zip format.
     *
     * @param zipballUrl the source archive URL in zip format
     */
    public void setZipballUrl(String zipballUrl) {
        this.zipballUrl = zipballUrl;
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
     * Returns the publication time.
     *
     * @return the publication time
     */
    public Instant getPublishedAt() {
        return publishedAt;
    }

    /**
     * Sets the publication time.
     *
     * @param publishedAt the publication time
     */
    public void setPublishedAt(Instant publishedAt) {
        this.publishedAt = publishedAt;
    }

    /** A file attached to a release. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Asset {
        private Long id;
        private String name;
        private String label;
        private String state;
        @JsonProperty("content_type")
        private String contentType;
        private Long size;
        @JsonProperty("download_count")
        private Integer downloadCount;
        @JsonProperty("browser_download_url")
        private String browserDownloadUrl;
        @JsonProperty("created_at")
        private Instant createdAt;
        @JsonProperty("updated_at")
        private Instant updatedAt;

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
         * Returns the display label.
         *
         * @return the display label
         */
        public String getLabel() {
            return label;
        }

        /**
         * Sets the display label.
         *
         * @param label the display label
         */
        public void setLabel(String label) {
            this.label = label;
        }

        /**
         * Returns the upload state.
         *
         * @return the upload state
         */
        public String getState() {
            return state;
        }

        /**
         * Sets the upload state.
         *
         * @param state the upload state
         */
        public void setState(String state) {
            this.state = state;
        }

        /**
         * Returns the media type.
         *
         * @return the media type
         */
        public String getContentType() {
            return contentType;
        }

        /**
         * Sets the media type.
         *
         * @param contentType the media type
         */
        public void setContentType(String contentType) {
            this.contentType = contentType;
        }

        /**
         * Returns the size in bytes.
         *
         * @return the size in bytes
         */
        public Long getSize() {
            return size;
        }

        /**
         * Sets the size in bytes.
         *
         * @param size the size in bytes
         */
        public void setSize(Long size) {
            this.size = size;
        }

        /**
         * Returns the number of downloads.
         *
         * @return the number of downloads
         */
        public Integer getDownloadCount() {
            return downloadCount;
        }

        /**
         * Sets the number of downloads.
         *
         * @param downloadCount the number of downloads
         */
        public void setDownloadCount(Integer downloadCount) {
            this.downloadCount = downloadCount;
        }

        /**
         * Returns the public download URL.
         *
         * @return the public download URL
         */
        public String getBrowserDownloadUrl() {
            return browserDownloadUrl;
        }

        /**
         * Sets the public download URL.
         *
         * @param browserDownloadUrl the public download URL
         */
        public void setBrowserDownloadUrl(String browserDownloadUrl) {
            this.browserDownloadUrl = browserDownloadUrl;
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
    }
}
