package com.github.reactive.client.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** The result of creating, updating or deleting a file. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class FileCommit {
    private Content content;
    private CommitInfo commit;

    /**
     * Returns the new state of the file, or null after a deletion.
     *
     * @return the new state of the file, or null after a deletion
     */
    public Content getContent() {
        return content;
    }

    /**
     * Sets the new state of the file, or null after a deletion.
     *
     * @param content the new state of the file, or null after a deletion
     */
    public void setContent(Content content) {
        this.content = content;
    }

    /**
     * Returns the commit that was created.
     *
     * @return the commit that was created
     */
    public CommitInfo getCommit() {
        return commit;
    }

    /**
     * Sets the commit that was created.
     *
     * @param commit the commit that was created
     */
    public void setCommit(CommitInfo commit) {
        this.commit = commit;
    }

    /** The commit created for a file change. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CommitInfo {
        private String sha;
        private String message;
        @JsonProperty("html_url")
        private String htmlUrl;

        /**
         * Returns the SHA.
         *
         * @return the SHA
         */
        public String getSha() {
            return sha;
        }

        /**
         * Sets the SHA.
         *
         * @param sha the SHA
         */
        public void setSha(String sha) {
            this.sha = sha;
        }

        /**
         * Returns the commit message.
         *
         * @return the commit message
         */
        public String getMessage() {
            return message;
        }

        /**
         * Sets the commit message.
         *
         * @param message the commit message
         */
        public void setMessage(String message) {
            this.message = message;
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
}
