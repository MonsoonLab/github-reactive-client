package com.github.reactive.client.api;

import com.github.reactive.client.cache.CacheManager;
import com.github.reactive.client.http.ApiPath;
import com.github.reactive.client.http.ReactiveHttpClient;
import com.github.reactive.client.models.User;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * Users and followers.
 */
public class UserApi extends ApiSupport {

    UserApi(ReactiveHttpClient http, CacheManager cache) {
        super(http, cache);
    }

    /**
     * Gets the public profile of a user.
     *
     * @param username login name of the user
     * @return the user
     */
    public Mono<User> get(String username) {
        return cached(ApiPath.of("users", username), User.class);
    }

    /**
     * Gets the user that the token belongs to.
     *
     * @return the current user
     */
    public Mono<User> getAuthenticated() {
        return cached(ApiPath.of("user"), User.class);
    }

    /**
     * Changes the profile of the current user.
     *
     * @param updates fields to change, as named in the GitHub REST API
     * @return the updated user
     */
    public Mono<User> update(Map<String, Object> updates) {
        return write(http.patch("/user", updates, User.class), "/user", "/users");
    }

    /**
     * Lists the followers of a user.
     *
     * @param username login name of the user
     * @return the followers
     */
    public Flux<User> listFollowers(String username) {
        return list(ApiPath.of("users", username, "followers"), User.class);
    }

    /**
     * Lists the users that a user follows.
     *
     * @param username login name of the user
     * @return the followed users
     */
    public Flux<User> listFollowing(String username) {
        return list(ApiPath.of("users", username, "following"), User.class);
    }

    /**
     * Tells whether a user follows another user.
     *
     * @param username login name of the user
     * @param targetUser login name of the possibly followed user
     * @return true or false
     */
    public Mono<Boolean> checkFollowing(String username, String targetUser) {
        return http.exists(ApiPath.of("users", username, "following", targetUser).toString());
    }

    /**
     * Follows a user.
     *
     * @param username login name of the user
     * @return completes when the user is followed
     */
    public Mono<Void> follow(String username) {
        String path = ApiPath.of("user", "following", username).toString();
        return write(http.put(path, null, Void.class), "/user", "/users");
    }

    /**
     * Stops following a user.
     *
     * @param username login name of the user
     * @return completes when the user is no longer followed
     */
    public Mono<Void> unfollow(String username) {
        return write(http.delete(ApiPath.of("user", "following", username).toString()), "/user", "/users");
    }

    /**
     * Lists all users on GitHub in the order they signed up.
     * There are millions of them, so always limit the result, for example with {@code take(100)}.
     *
     * @param since only list users with a higher id, or null to start at the beginning
     * @return the users
     */
    public Flux<User> listAll(Long since) {
        return list(ApiPath.of("users").query("since", since), User.class);
    }
}
