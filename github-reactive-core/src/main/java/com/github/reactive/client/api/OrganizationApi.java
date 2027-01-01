package com.github.reactive.client.api;

import com.github.reactive.client.cache.CacheManager;
import com.github.reactive.client.http.ApiPath;
import com.github.reactive.client.http.ReactiveHttpClient;
import com.github.reactive.client.models.User;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * Organizations and their members.
 */
public class OrganizationApi extends ApiSupport {

    OrganizationApi(ReactiveHttpClient http, CacheManager cache) {
        super(http, cache);
    }

    /**
     * Gets an organization.
     *
     * @param org login name of the organization
     * @return the organization
     */
    public Mono<User> get(String org) {
        return cached(ApiPath.of("orgs", org), User.class);
    }

    /**
     * Changes the profile and settings of an organization.
     *
     * @param org login name of the organization
     * @param updates fields to change, as named in the GitHub REST API
     * @return the updated organization
     */
    public Mono<User> update(String org, Map<String, Object> updates) {
        String path = ApiPath.of("orgs", org).toString();
        return write(http.patch(path, updates, User.class), path);
    }

    /**
     * Lists the members. Private members are only included if the current user is a member too.
     *
     * @param org login name of the organization
     * @return the members
     */
    public Flux<User> listMembers(String org) {
        return list(ApiPath.of("orgs", org, "members"), User.class);
    }

    /**
     * Tells whether a user is a member, as far as the current user can see.
     *
     * @param org login name of the organization
     * @param username login name of the user
     * @return true or false
     */
    public Mono<Boolean> checkMembership(String org, String username) {
        return http.exists(ApiPath.of("orgs", org, "members", username).toString());
    }

    /**
     * Lists the organizations of the current user.
     *
     * @return the organizations
     */
    public Flux<User> listForAuthenticatedUser() {
        return list(ApiPath.of("user", "orgs"), User.class);
    }

    /**
     * Lists the public organizations of a user.
     *
     * @param username login name of the user
     * @return the organizations
     */
    public Flux<User> listForUser(String username) {
        return list(ApiPath.of("users", username, "orgs"), User.class);
    }
}
