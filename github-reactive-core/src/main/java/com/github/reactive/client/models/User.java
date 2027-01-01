package com.github.reactive.client.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

/** A GitHub user, bot or organization. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class User {
    private Long id;
    private String login;
    private String name;
    private String email;
    private String bio;
    private String description;
    private String company;
    private String blog;
    private String location;
    @JsonProperty("avatar_url")
    private String avatarUrl;
    @JsonProperty("html_url")
    private String htmlUrl;
    private String type;
    @JsonProperty("site_admin")
    private Boolean siteAdmin;
    @JsonProperty("public_repos")
    private Integer publicRepos;
    @JsonProperty("public_gists")
    private Integer publicGists;
    private Integer followers;
    private Integer following;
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
     * Returns the login name.
     *
     * @return the login name
     */
    public String getLogin() {
        return login;
    }

    /**
     * Sets the login name.
     *
     * @param login the login name
     */
    public void setLogin(String login) {
        this.login = login;
    }

    /**
     * Returns the display name.
     *
     * @return the display name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the display name.
     *
     * @param name the display name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the public email address.
     *
     * @return the public email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the public email address.
     *
     * @param email the public email address
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Returns the biography of a user.
     *
     * @return the biography of a user
     */
    public String getBio() {
        return bio;
    }

    /**
     * Sets the biography of a user.
     *
     * @param bio the biography of a user
     */
    public void setBio(String bio) {
        this.bio = bio;
    }

    /**
     * Returns the description of an organization.
     *
     * @return the description of an organization
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description of an organization.
     *
     * @param description the description of an organization
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Returns the company.
     *
     * @return the company
     */
    public String getCompany() {
        return company;
    }

    /**
     * Sets the company.
     *
     * @param company the company
     */
    public void setCompany(String company) {
        this.company = company;
    }

    /**
     * Returns the website.
     *
     * @return the website
     */
    public String getBlog() {
        return blog;
    }

    /**
     * Sets the website.
     *
     * @param blog the website
     */
    public void setBlog(String blog) {
        this.blog = blog;
    }

    /**
     * Returns the location.
     *
     * @return the location
     */
    public String getLocation() {
        return location;
    }

    /**
     * Sets the location.
     *
     * @param location the location
     */
    public void setLocation(String location) {
        this.location = location;
    }

    /**
     * Returns the avatar image URL.
     *
     * @return the avatar image URL
     */
    public String getAvatarUrl() {
        return avatarUrl;
    }

    /**
     * Sets the avatar image URL.
     *
     * @param avatarUrl the avatar image URL
     */
    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    /**
     * Returns the profile page URL.
     *
     * @return the profile page URL
     */
    public String getHtmlUrl() {
        return htmlUrl;
    }

    /**
     * Sets the profile page URL.
     *
     * @param htmlUrl the profile page URL
     */
    public void setHtmlUrl(String htmlUrl) {
        this.htmlUrl = htmlUrl;
    }

    /**
     * Returns the account type, such as User, Bot or Organization.
     *
     * @return the account type, such as User, Bot or Organization
     */
    public String getType() {
        return type;
    }

    /**
     * Sets the account type, such as User, Bot or Organization.
     *
     * @param type the account type, such as User, Bot or Organization
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * Returns whether the user is a GitHub staff member.
     *
     * @return whether the user is a GitHub staff member
     */
    public Boolean getSiteAdmin() {
        return siteAdmin;
    }

    /**
     * Sets whether the user is a GitHub staff member.
     *
     * @param siteAdmin whether the user is a GitHub staff member
     */
    public void setSiteAdmin(Boolean siteAdmin) {
        this.siteAdmin = siteAdmin;
    }

    /**
     * Returns the number of public repositories.
     *
     * @return the number of public repositories
     */
    public Integer getPublicRepos() {
        return publicRepos;
    }

    /**
     * Sets the number of public repositories.
     *
     * @param publicRepos the number of public repositories
     */
    public void setPublicRepos(Integer publicRepos) {
        this.publicRepos = publicRepos;
    }

    /**
     * Returns the number of public gists.
     *
     * @return the number of public gists
     */
    public Integer getPublicGists() {
        return publicGists;
    }

    /**
     * Sets the number of public gists.
     *
     * @param publicGists the number of public gists
     */
    public void setPublicGists(Integer publicGists) {
        this.publicGists = publicGists;
    }

    /**
     * Returns the number of followers.
     *
     * @return the number of followers
     */
    public Integer getFollowers() {
        return followers;
    }

    /**
     * Sets the number of followers.
     *
     * @param followers the number of followers
     */
    public void setFollowers(Integer followers) {
        this.followers = followers;
    }

    /**
     * Returns the number of followed users.
     *
     * @return the number of followed users
     */
    public Integer getFollowing() {
        return following;
    }

    /**
     * Sets the number of followed users.
     *
     * @param following the number of followed users
     */
    public void setFollowing(Integer following) {
        this.following = following;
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
