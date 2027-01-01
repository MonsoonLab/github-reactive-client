package com.github.reactive.client.api;

import com.github.reactive.client.cache.CacheManager;
import com.github.reactive.client.http.ReactiveHttpClient;
import com.github.reactive.client.models.Release;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * Releases and their assets.
 */
public class ReleaseApi extends ApiSupport {

    ReleaseApi(ReactiveHttpClient http, CacheManager cache) {
        super(http, cache);
    }

    /**
     * Lists the releases, newest first.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @return the releases
     */
    public Flux<Release> list(String owner, String repo) {
        return list(repoPath(owner, repo, "releases"), Release.class);
    }

    /**
     * Gets a release.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param releaseId id of the release
     * @return the release
     */
    public Mono<Release> get(String owner, String repo, Long releaseId) {
        return cached(repoPath(owner, repo, "releases", releaseId), Release.class);
    }

    /**
     * Gets the latest release, ignoring drafts and prereleases.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @return the release
     */
    public Mono<Release> getLatest(String owner, String repo) {
        return cached(repoPath(owner, repo, "releases", "latest"), Release.class);
    }

    /**
     * Gets the release of a tag.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param tag tag name
     * @return the release
     */
    public Mono<Release> getByTag(String owner, String repo, String tag) {
        return cached(repoPath(owner, repo, "releases", "tags", tag), Release.class);
    }

    /**
     * Publishes a release. GitHub creates the tag from the default branch if it does not exist.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param tag tag name
     * @param name title, or null
     * @param body release notes in Markdown, or null
     * @return the new release
     */
    public Mono<Release> create(String owner, String repo, String tag, String name, String body) {
        return create(owner, repo, body("tag_name", tag, "name", name, "body", body));
    }

    /**
     * Creates a release with any of the fields GitHub supports.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param releaseData fields such as {@code tag_name}, {@code draft}, {@code prerelease} or
     *                    {@code generate_release_notes}
     * @return the new release
     */
    public Mono<Release> create(String owner, String repo, Map<String, Object> releaseData) {
        String path = repoPath(owner, repo, "releases").toString();
        return repoWrite(owner, repo, http.post(path, releaseData, Release.class));
    }

    /**
     * Changes a release.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param releaseId id of the release
     * @param updates fields to change, as named in the GitHub REST API
     * @return the updated release
     */
    public Mono<Release> update(String owner, String repo, Long releaseId, Map<String, Object> updates) {
        String path = repoPath(owner, repo, "releases", releaseId).toString();
        return repoWrite(owner, repo, http.patch(path, updates, Release.class));
    }

    /**
     * Deletes a release. Its tag is kept.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param releaseId id of the release
     * @return completes when the release is deleted
     */
    public Mono<Void> delete(String owner, String repo, Long releaseId) {
        return repoWrite(owner, repo, http.delete(repoPath(owner, repo, "releases", releaseId).toString()));
    }

    /**
     * Downloads an attached file into memory.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param assetId id of the asset
     * @return the bytes of the file
     */
    public Mono<byte[]> downloadAsset(String owner, String repo, Long assetId) {
        return http.getBytes(repoPath(owner, repo, "releases", "assets", assetId).toString());
    }
}
