package com.github.reactive.client.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.github.reactive.client.cache.CacheManager;
import com.github.reactive.client.http.ApiPath;
import com.github.reactive.client.http.ReactiveHttpClient;
import com.github.reactive.client.models.CodeSearchItem;
import com.github.reactive.client.models.Commit;
import com.github.reactive.client.models.Issue;
import com.github.reactive.client.models.Repository;
import com.github.reactive.client.models.SearchResult;
import com.github.reactive.client.models.User;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Search across GitHub.
 *
 * <p>Search has its own, lower rate limit. See <a href="https://docs.github.com/en/search-github">the GitHub docs</a>
 * for the query syntax.
 */
public class SearchApi extends ApiSupport {

    SearchApi(ReactiveHttpClient http, CacheManager cache) {
        super(http, cache);
    }

    /**
     * Searches repositories and returns the first page with the total number of matches.
     *
     * @param query search terms and qualifiers, such as {@code language:java stars:>1000}; it is encoded for you
     * @param sort field to sort by, or null for the default
     * @param order {@code asc} or {@code desc}, or null for the default
     * @return the first page of results
     */
    public Mono<SearchResult<Repository>> repositories(String query, String sort, String order) {
        return http.get(search("repositories", query, sort, order).toString(),
                new TypeReference<SearchResult<Repository>>() {
                });
    }

    /**
     * Searches repositories and streams the matches of all pages. GitHub returns at most 1000.
     *
     * @param query search terms and qualifiers, such as {@code language:java stars:>1000}; it is encoded for you
     * @param sort field to sort by, or null for the default
     * @param order {@code asc} or {@code desc}, or null for the default
     * @return the matches
     */
    public Flux<Repository> allRepositories(String query, String sort, String order) {
        return http.getAll(search("repositories", query, sort, order).toString(), "items", Repository.class);
    }

    /**
     * Searches code, which requires a token, and returns the first page with the total number of matches.
     *
     * @param query search terms and qualifiers, such as {@code language:java stars:>1000}; it is encoded for you
     * @param sort field to sort by, or null for the default
     * @param order {@code asc} or {@code desc}, or null for the default
     * @return the first page of results
     */
    public Mono<SearchResult<CodeSearchItem>> code(String query, String sort, String order) {
        return http.get(search("code", query, sort, order).toString(),
                new TypeReference<SearchResult<CodeSearchItem>>() {
                });
    }

    /**
     * Searches code, which requires a token, and streams the matches of all pages. GitHub returns at most 1000.
     *
     * @param query search terms and qualifiers, such as {@code language:java stars:>1000}; it is encoded for you
     * @param sort field to sort by, or null for the default
     * @param order {@code asc} or {@code desc}, or null for the default
     * @return the matches
     */
    public Flux<CodeSearchItem> allCode(String query, String sort, String order) {
        return http.getAll(search("code", query, sort, order).toString(), "items", CodeSearchItem.class);
    }

    /**
     * Searches issues and pull requests and returns the first page with the total number of matches.
     *
     * @param query search terms and qualifiers, such as {@code language:java stars:>1000}; it is encoded for you
     * @param sort field to sort by, or null for the default
     * @param order {@code asc} or {@code desc}, or null for the default
     * @return the first page of results
     */
    public Mono<SearchResult<Issue>> issues(String query, String sort, String order) {
        return http.get(search("issues", query, sort, order).toString(),
                new TypeReference<SearchResult<Issue>>() {
                });
    }

    /**
     * Searches issues and pull requests and streams the matches of all pages. GitHub returns at most 1000.
     *
     * @param query search terms and qualifiers, such as {@code language:java stars:>1000}; it is encoded for you
     * @param sort field to sort by, or null for the default
     * @param order {@code asc} or {@code desc}, or null for the default
     * @return the matches
     */
    public Flux<Issue> allIssues(String query, String sort, String order) {
        return http.getAll(search("issues", query, sort, order).toString(), "items", Issue.class);
    }

    /**
     * Searches users and organizations and returns the first page with the total number of matches.
     *
     * @param query search terms and qualifiers, such as {@code language:java stars:>1000}; it is encoded for you
     * @param sort field to sort by, or null for the default
     * @param order {@code asc} or {@code desc}, or null for the default
     * @return the first page of results
     */
    public Mono<SearchResult<User>> users(String query, String sort, String order) {
        return http.get(search("users", query, sort, order).toString(),
                new TypeReference<SearchResult<User>>() {
                });
    }

    /**
     * Searches users and organizations and streams the matches of all pages. GitHub returns at most 1000.
     *
     * @param query search terms and qualifiers, such as {@code language:java stars:>1000}; it is encoded for you
     * @param sort field to sort by, or null for the default
     * @param order {@code asc} or {@code desc}, or null for the default
     * @return the matches
     */
    public Flux<User> allUsers(String query, String sort, String order) {
        return http.getAll(search("users", query, sort, order).toString(), "items", User.class);
    }

    /**
     * Searches commits on default branches and returns the first page with the total number of matches.
     *
     * @param query search terms and qualifiers, such as {@code language:java stars:>1000}; it is encoded for you
     * @param sort field to sort by, or null for the default
     * @param order {@code asc} or {@code desc}, or null for the default
     * @return the first page of results
     */
    public Mono<SearchResult<Commit>> commits(String query, String sort, String order) {
        return http.get(search("commits", query, sort, order).toString(),
                new TypeReference<SearchResult<Commit>>() {
                });
    }

    /**
     * Searches commits on default branches and streams the matches of all pages. GitHub returns at most 1000.
     *
     * @param query search terms and qualifiers, such as {@code language:java stars:>1000}; it is encoded for you
     * @param sort field to sort by, or null for the default
     * @param order {@code asc} or {@code desc}, or null for the default
     * @return the matches
     */
    public Flux<Commit> allCommits(String query, String sort, String order) {
        return http.getAll(search("commits", query, sort, order).toString(), "items", Commit.class);
    }

    private static ApiPath search(String kind, String query, String sort, String order) {
        return ApiPath.of("search", kind).query("q", query).query("sort", sort).query("order", order);
    }
}
