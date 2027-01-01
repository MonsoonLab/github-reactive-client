package com.github.reactive.client.api;

import com.github.reactive.client.cache.CacheManager;
import com.github.reactive.client.http.ApiPath;
import com.github.reactive.client.http.ReactiveHttpClient;
import com.github.reactive.client.models.Gist;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gists.
 */
public class GistApi extends ApiSupport {

    GistApi(ReactiveHttpClient http, CacheManager cache) {
        super(http, cache);
    }

    /**
     * Gets a gist with the content of its files.
     *
     * @param gistId id of the gist
     * @return the gist
     */
    public Mono<Gist> get(String gistId) {
        return cached(ApiPath.of("gists", gistId), Gist.class);
    }

    /**
     * Lists the most recent public gists of all users. GitHub returns at most 3000.
     *
     * @return the gists
     */
    public Flux<Gist> listPublic() {
        return list(ApiPath.of("gists", "public"), Gist.class);
    }

    /**
     * Lists the public gists of a user.
     *
     * @param username login name of the user
     * @return the gists
     */
    public Flux<Gist> listForUser(String username) {
        return list(ApiPath.of("users", username, "gists"), Gist.class);
    }

    /**
     * Lists the gists of the current user.
     *
     * @return the gists
     */
    public Flux<Gist> listForAuthenticatedUser() {
        return list(ApiPath.of("gists"), Gist.class);
    }

    /**
     * Lists the gists that the current user has starred.
     *
     * @return the gists
     */
    public Flux<Gist> listStarred() {
        return list(ApiPath.of("gists", "starred"), Gist.class);
    }

    /**
     * Creates a gist.
     *
     * @param description description, or null
     * @param isPublic false to create a secret gist
     * @param files content of the files by name
     * @return the new gist
     */
    public Mono<Gist> create(String description, boolean isPublic, Map<String, String> files) {
        Map<String, Object> contents = new LinkedHashMap<>();
        files.forEach((name, content) -> contents.put(name, Map.of("content", content)));
        return create(body("description", description, "public", isPublic, "files", contents));
    }

    /**
     * Creates a gist from the fields of the GitHub REST API.
     *
     * @param gistData fields {@code description}, {@code public} and {@code files}
     * @return the new gist
     */
    public Mono<Gist> create(Map<String, Object> gistData) {
        return http.post("/gists", gistData, Gist.class);
    }

    /**
     * Changes a gist.
     *
     * @param gistId id of the gist
     * @param updates fields to change, as named in the GitHub REST API
     * @return the updated gist
     */
    public Mono<Gist> update(String gistId, Map<String, Object> updates) {
        String path = ApiPath.of("gists", gistId).toString();
        return write(http.patch(path, updates, Gist.class), path);
    }

    /**
     * Deletes a gist.
     *
     * @param gistId id of the gist
     * @return completes when the gist is deleted
     */
    public Mono<Void> delete(String gistId) {
        String path = ApiPath.of("gists", gistId).toString();
        return write(http.delete(path), path);
    }

    /**
     * Stars a gist.
     *
     * @param gistId id of the gist
     * @return completes when the star is saved
     */
    public Mono<Void> star(String gistId) {
        return http.put(ApiPath.of("gists", gistId, "star").toString(), null, Void.class);
    }

    /**
     * Removes the star from a gist.
     *
     * @param gistId id of the gist
     * @return completes when the star is removed
     */
    public Mono<Void> unstar(String gistId) {
        return http.delete(ApiPath.of("gists", gistId, "star").toString());
    }

    /**
     * Tells whether the current user has starred a gist.
     *
     * @param gistId id of the gist
     * @return true or false
     */
    public Mono<Boolean> checkStarred(String gistId) {
        return http.exists(ApiPath.of("gists", gistId, "star").toString());
    }
}
