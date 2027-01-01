package com.github.reactive.client.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** A Git reference. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class GitRef {
    private String ref;
    private String url;
    private Target object;

    /**
     * Returns the full name, such as refs/heads/main.
     *
     * @return the full name, such as refs/heads/main
     */
    public String getRef() {
        return ref;
    }

    /**
     * Sets the full name, such as refs/heads/main.
     *
     * @param ref the full name, such as refs/heads/main
     */
    public void setRef(String ref) {
        this.ref = ref;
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
     * Returns the object the reference points to.
     *
     * @return the object the reference points to
     */
    public Target getObject() {
        return object;
    }

    /**
     * Sets the object the reference points to.
     *
     * @param object the object the reference points to
     */
    public void setObject(Target object) {
        this.object = object;
    }

    /** The object a reference points to. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Target {
        private String type;
        private String sha;
        private String url;

        /**
         * Returns the object type, such as commit or tag.
         *
         * @return the object type, such as commit or tag
         */
        public String getType() {
            return type;
        }

        /**
         * Sets the object type, such as commit or tag.
         *
         * @param type the object type, such as commit or tag
         */
        public void setType(String type) {
            this.type = type;
        }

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
    }
}
