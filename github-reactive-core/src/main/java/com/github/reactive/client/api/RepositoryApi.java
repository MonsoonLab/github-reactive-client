package com.github.reactive.client.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.github.reactive.client.cache.CacheManager;
import com.github.reactive.client.http.ApiPath;
import com.github.reactive.client.http.ReactiveHttpClient;
import com.github.reactive.client.models.Branch;
import com.github.reactive.client.models.Repository;
import com.github.reactive.client.models.User;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

/**
 * Repositories, forks, topics and stars.
 */
public class RepositoryApi extends ApiSupport {

    RepositoryApi(ReactiveHttpClient http, CacheManager cache) {
        super(http, cache);
    }

    /**
     * Gets a repository.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @return the repository
     */
    public Mono<Repository> get(String owner, String repo) {
        return cached(repoPath(owner, repo), Repository.class);
    }

    /**
     * Gets a repository by its id, which stays the same when it is renamed.
     * GitHub supports this endpoint but does not document it.
     *
     * @param id id of the repository
     * @return the repository
     */
    public Mono<Repository> getById(Long id) {
        return cached(ApiPath.of("repositories", id), Repository.class);
    }

    /**
     * Lists the public repositories of a user.
     *
     * @param username login name of the user
     * @return the repositories
     */
    public Flux<Repository> listByUser(String username) {
        return list(ApiPath.of("users", username, "repos"), Repository.class);
    }

    /**
     * Lists the repositories of an organization.
     *
     * @param org login name of the organization
     * @return the repositories
     */
    public Flux<Repository> listByOrganization(String org) {
        return list(ApiPath.of("orgs", org, "repos"), Repository.class);
    }

    /**
     * Lists the repositories the current user can access, including private ones.
     *
     * @return the repositories
     */
    public Flux<Repository> listForAuthenticatedUser() {
        return listForAuthenticatedUser(null, null, null);
    }

    /**
     * Lists the repositories the current user can access, including private ones.
     *
     * @param type {@code all}, {@code owner}, {@code public}, {@code private} or {@code member}, or null
     * @param sort {@code created}, {@code updated}, {@code pushed} or {@code full_name}, or null
     * @param direction {@code asc} or {@code desc}, or null for the default
     * @return the repositories
     */
    public Flux<Repository> listForAuthenticatedUser(String type, String sort, String direction) {
        return list(ApiPath.of("user", "repos")
                .query("type", type).query("sort", sort).query("direction", direction), Repository.class);
    }

    /**
     * Lists all public repositories on GitHub in the order they were created.
     * There are millions of them, so always limit the result, for example with {@code take(100)}.
     *
     * @param since only list repositories with a higher id, or null to start at the beginning
     * @return the repositories
     */
    public Flux<Repository> listAll(Long since) {
        return list(ApiPath.of("repositories").query("since", since), Repository.class);
    }

    /**
     * Creates a public repository for the current user.
     *
     * @param name name
     * @return the new repository
     */
    public Mono<Repository> create(String name) {
        return create(name, Map.of());
    }

    /**
     * Creates a repository for the current user.
     *
     * @param name name
     * @param options further settings, such as {@code description}, {@code private} or {@code auto_init}
     * @return the new repository
     */
    public Mono<Repository> create(String name, Map<String, Object> options) {
        return http.post("/user/repos", with(options, "name", name), Repository.class);
    }

    /**
     * Creates a repository in an organization.
     *
     * @param org login name of the organization
     * @param name name
     * @param options further settings, such as {@code description}, {@code private} or {@code auto_init}
     * @return the new repository
     */
    public Mono<Repository> createForOrganization(String org, String name, Map<String, Object> options) {
        String path = ApiPath.of("orgs", org, "repos").toString();
        return http.post(path, with(options, "name", name), Repository.class);
    }

    /**
     * Changes the settings of a repository.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param updates fields to change, as named in the GitHub REST API
     * @return the updated repository
     */
    public Mono<Repository> update(String owner, String repo, Map<String, Object> updates) {
        return repoWrite(owner, repo, http.patch(repoPath(owner, repo).toString(), updates, Repository.class));
    }

    /**
     * Deletes a repository. This cannot be undone.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @return completes when the repository is deleted
     */
    public Mono<Void> delete(String owner, String repo) {
        return repoWrite(owner, repo, http.delete(repoPath(owner, repo).toString()));
    }

    /**
     * Lists the forks of a repository.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @return the forks
     */
    public Flux<Repository> listForks(String owner, String repo) {
        return list(repoPath(owner, repo, "forks"), Repository.class);
    }

    /**
     * Forks a repository to the account of the current user. GitHub copies the contents in the background.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @return the fork
     */
    public Mono<Repository> fork(String owner, String repo) {
        return http.post(repoPath(owner, repo, "forks").toString(), null, Repository.class);
    }

    /**
     * Lists the programming languages used in a repository, most used first.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @return the language names
     */
    public Flux<String> listLanguages(String owner, String repo) {
        return getLanguages(owner, repo).flatMapIterable(Map::keySet);
    }

    /**
     * Gets the programming languages used in a repository with their number of bytes.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @return the number of bytes by language
     */
    public Mono<Map<String, Long>> getLanguages(String owner, String repo) {
        return http.get(repoPath(owner, repo, "languages").toString(), new TypeReference<Map<String, Long>>() {
        });
    }

    /**
     * Lists the tags of a repository.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @return the tag names
     */
    public Flux<String> listTags(String owner, String repo) {
        return list(repoPath(owner, repo, "tags"), Map.class).map(tag -> (String) tag.get("name"));
    }

    /**
     * Lists the names of the branches. Use {@link BranchApi} for details and changes.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @return the branch names
     */
    public Flux<String> listBranches(String owner, String repo) {
        return list(repoPath(owner, repo, "branches"), Branch.class).map(Branch::getName);
    }

    /**
     * Lists the contributors of a repository, most active first.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @return the contributors
     */
    public Flux<User> listContributors(String owner, String repo) {
        return list(repoPath(owner, repo, "contributors"), User.class);
    }

    /**
     * Lists the topics of a repository.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @return the topics
     */
    public Flux<String> listTopics(String owner, String repo) {
        return get(owner, repo).mapNotNull(Repository::getTopics).flatMapIterable(topics -> topics);
    }

    /**
     * Replaces all topics of a repository.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @param topics the new topics; an empty list removes all
     * @return completes when the topics are saved
     */
    public Mono<Void> replaceTopics(String owner, String repo, List<String> topics) {
        String path = repoPath(owner, repo, "topics").toString();
        return repoWrite(owner, repo, http.put(path, Map.of("names", topics), Void.class));
    }

    /**
     * Stars a repository as the current user.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @return completes when the star is saved
     */
    public Mono<Void> star(String owner, String repo) {
        return http.put(ApiPath.of("user", "starred", owner, repo).toString(), null, Void.class);
    }

    /**
     * Removes the star of the current user.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @return completes when the star is removed
     */
    public Mono<Void> unstar(String owner, String repo) {
        return http.delete(ApiPath.of("user", "starred", owner, repo).toString());
    }

    /**
     * Tells whether the current user has starred a repository.
     *
     * @param owner owner of the repository
     * @param repo name of the repository
     * @return true or false
     */
    public Mono<Boolean> isStarred(String owner, String repo) {
        return http.exists(ApiPath.of("user", "starred", owner, repo).toString());
    }
}
