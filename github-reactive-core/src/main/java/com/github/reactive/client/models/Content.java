package com.github.reactive.client.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** A file, directory, symbolic link or submodule in a repository. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Content {
    private String type;
    private String name;
    private String path;
    private String sha;
    private Long size;
    private String encoding;
    private String content;
    private String url;
    @JsonProperty("html_url")
    private String htmlUrl;
    @JsonProperty("download_url")
    private String downloadUrl;

    /**
     * Returns the type: file, dir, symlink or submodule.
     *
     * @return the type: file, dir, symlink or submodule
     */
    public String getType() {
        return type;
    }

    /**
     * Sets the type: file, dir, symlink or submodule.
     *
     * @param type the type: file, dir, symlink or submodule
     */
    public void setType(String type) {
        this.type = type;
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
     * Returns the blob SHA, needed to update or delete a file.
     *
     * @return the blob SHA, needed to update or delete a file
     */
    public String getSha() {
        return sha;
    }

    /**
     * Sets the blob SHA, needed to update or delete a file.
     *
     * @param sha the blob SHA, needed to update or delete a file
     */
    public void setSha(String sha) {
        this.sha = sha;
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
     * Returns the encoding of the content, usually base64, or none for files over 1 MB.
     *
     * @return the encoding of the content, usually base64, or none for files over 1 MB
     */
    public String getEncoding() {
        return encoding;
    }

    /**
     * Sets the encoding of the content, usually base64, or none for files over 1 MB.
     *
     * @param encoding the encoding of the content, usually base64, or none for files over 1 MB
     */
    public void setEncoding(String encoding) {
        this.encoding = encoding;
    }

    /**
     * Returns the encoded content, or null in directory listings.
     *
     * @return the encoded content, or null in directory listings
     */
    public String getContent() {
        return content;
    }

    /**
     * Sets the encoded content, or null in directory listings.
     *
     * @param content the encoded content, or null in directory listings
     */
    public void setContent(String content) {
        this.content = content;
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
     * Returns the raw download URL.
     *
     * @return the raw download URL
     */
    public String getDownloadUrl() {
        return downloadUrl;
    }

    /**
     * Sets the raw download URL.
     *
     * @param downloadUrl the raw download URL
     */
    public void setDownloadUrl(String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }

    /**
     * Decodes the content.
     *
     * @return the bytes of the file
     * @throws IllegalStateException if the response carried no content, as for directory listings and files over 1 MB
     */
    public byte[] decodeBytes() {
        if (content == null || !"base64".equals(encoding)) {
            throw new IllegalStateException("No content included for '" + path + "'; use ContentApi.download instead");
        }
        return Base64.getMimeDecoder().decode(content);
    }

    /**
     * Decodes the content as UTF-8 text.
     *
     * @return the text of the file
     * @throws IllegalStateException if the response carried no content, as for directory listings and files over 1 MB
     */
    public String decodeText() {
        return new String(decodeBytes(), StandardCharsets.UTF_8);
    }
}
