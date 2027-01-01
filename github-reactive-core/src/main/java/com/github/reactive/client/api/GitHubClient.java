package com.github.reactive.client.api;

import com.github.reactive.client.cache.CacheManager;
import com.github.reactive.client.config.GitHubClientConfig;
import com.github.reactive.client.http.ReactiveHttpClient;
import com.github.reactive.client.models.RateLimit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;

import java.time.Duration;

/**
 * Entry point of the library. Create one client and share it: it is thread-safe and reuses connections.
 *
 * <pre>{@code
 * GitHubClient client = GitHubClient.builder().token(System.getenv("GITHUB_TOKEN")).build();
 * client.repositories().get("MonsoonLab", "github-reactive-client")
 *         .subscribe(repo -> System.out.println(repo.getStargazersCount()));
 * }</pre>
 */
public class GitHubClient {
    private static final Logger logger = LoggerFactory.getLogger(GitHubClient.class);

    private final ReactiveHttpClient httpClient;
    private final CacheManager cacheManager;
    private final RepositoryApi repositoryApi;
    private final BranchApi branchApi;
    private final IssueApi issueApi;
    private final PullRequestApi pullRequestApi;
    private final CommitApi commitApi;
    private final ContentApi contentApi;
    private final ReleaseApi releaseApi;
    private final ActionsApi actionsApi;
    private final UserApi userApi;
    private final OrganizationApi organizationApi;
    private final GistApi gistApi;
    private final SearchApi searchApi;

    /**
     * Creates a client.
     *
     * @param config client configuration
     */
    public GitHubClient(GitHubClientConfig config) {
        this.httpClient = new ReactiveHttpClient(config);
        this.cacheManager = config.isCacheEnabled()
                ? new CacheManager(config.getCacheExpiration(), config.getCacheMaxSize())
                : null;
        this.repositoryApi = new RepositoryApi(httpClient, cacheManager);
        this.branchApi = new BranchApi(httpClient, cacheManager);
        this.issueApi = new IssueApi(httpClient, cacheManager);
        this.pullRequestApi = new PullRequestApi(httpClient, cacheManager);
        this.commitApi = new CommitApi(httpClient, cacheManager);
        this.contentApi = new ContentApi(httpClient, cacheManager);
        this.releaseApi = new ReleaseApi(httpClient, cacheManager);
        this.actionsApi = new ActionsApi(httpClient, cacheManager);
        this.userApi = new UserApi(httpClient, cacheManager);
        this.organizationApi = new OrganizationApi(httpClient, cacheManager);
        this.gistApi = new GistApi(httpClient, cacheManager);
        this.searchApi = new SearchApi(httpClient, cacheManager);
        logger.debug("Created a GitHub client for {}, authenticated: {}, cache: {}",
                config.getBaseUrl(), config.getToken().isPresent(), config.isCacheEnabled());
    }

    /**
     * Gives access to repositories, forks, topics and stars.
     *
     * @return the API
     */
    public RepositoryApi repositories() {
        return repositoryApi;
    }

    /**
     * Gives access to branches.
     *
     * @return the API
     */
    public BranchApi branches() {
        return branchApi;
    }

    /**
     * Gives access to issues, comments, labels and milestones.
     *
     * @return the API
     */
    public IssueApi issues() {
        return issueApi;
    }

    /**
     * Gives access to pull requests and reviews.
     *
     * @return the API
     */
    public PullRequestApi pullRequests() {
        return pullRequestApi;
    }

    /**
     * Gives access to commits, comparisons and statuses.
     *
     * @return the API
     */
    public CommitApi commits() {
        return commitApi;
    }

    /**
     * Gives access to files and directories.
     *
     * @return the API
     */
    public ContentApi contents() {
        return contentApi;
    }

    /**
     * Gives access to releases and assets.
     *
     * @return the API
     */
    public ReleaseApi releases() {
        return releaseApi;
    }

    /**
     * Gives access to GitHub Actions.
     *
     * @return the API
     */
    public ActionsApi actions() {
        return actionsApi;
    }

    /**
     * Gives access to users and followers.
     *
     * @return the API
     */
    public UserApi users() {
        return userApi;
    }

    /**
     * Gives access to organizations.
     *
     * @return the API
     */
    public OrganizationApi organizations() {
        return organizationApi;
    }

    /**
     * Gives access to gists.
     *
     * @return the API
     */
    public GistApi gists() {
        return gistApi;
    }

    /**
     * Gives access to search.
     *
     * @return the API
     */
    public SearchApi search() {
        return searchApi;
    }

    /**
     * Gets the current rate limits. This call does not count against them.
     *
     * @return the rate limits
     */
    public Mono<RateLimit> rateLimit() {
        return httpClient.get("/rate_limit", RateLimit.class);
    }

    /**
     * Gives access to the HTTP client, to call endpoints that have no dedicated method. Authentication, paging,
     * retries and error handling work the same way.
     *
     * @return the HTTP client
     * @see com.github.reactive.client.http.ApiPath
     */
    public ReactiveHttpClient http() {
        return httpClient;
    }

    /**
     * Removes everything from the cache. Does nothing if caching is off.
     *
     * @return completes when the cache is empty
     */
    public Mono<Void> clearCache() {
        return cacheManager == null ? Mono.empty() : cacheManager.clear();
    }

    /**
     * Creates a builder with default values.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builds a {@link GitHubClient}. Anything that is not set keeps its default.
     */
    public static class Builder {
        private final GitHubClientConfig.Builder config = GitHubClientConfig.builder();

        /**
         * Sets the API base URL. Default: {@code https://api.github.com}. For GitHub Enterprise Server use
         * {@code https://HOSTNAME/api/v3}.
         *
         * @param baseUrl the base URL
         * @return this builder
         */
        public Builder baseUrl(String baseUrl) {
            config.baseUrl(baseUrl);
            return this;
        }

        /**
         * Sets the access token. Default: none, which limits the client to public data.
         *
         * @param token the token; null or blank means none
         * @return this builder
         */
        public Builder token(String token) {
            config.token(token);
            return this;
        }

        /**
         * Sets the time allowed for connecting and for waiting for a response. Default: 30 seconds.
         *
         * @param timeout the timeout
         * @return this builder
         */
        public Builder timeout(Duration timeout) {
            config.timeout(timeout);
            return this;
        }

        /**
         * Sets how often a failed request is repeated. Default: 3. Use 0 to turn retries off.
         *
         * @param maxRetries the number of retries
         * @return this builder
         */
        public Builder maxRetries(int maxRetries) {
            config.maxRetries(maxRetries);
            return this;
        }

        /**
         * Sets the delay before the first retry. Default: 1 second. It doubles with each further retry.
         *
         * @param retryBackoff the initial delay
         * @return this builder
         */
        public Builder retryBackoff(Duration retryBackoff) {
            config.retryBackoff(retryBackoff);
            return this;
        }

        /**
         * Sets the longest rate limit wait that is retried. Default: 1 minute. Longer waits fail at once.
         *
         * @param maxRateLimitWait the longest wait; zero only retries limits that are already over
         * @return this builder
         */
        public Builder maxRateLimitWait(Duration maxRateLimitWait) {
            config.maxRateLimitWait(maxRateLimitWait);
            return this;
        }

        /**
         * Sets the number of items requested per page, from 1 to 100. Default: 100.
         *
         * @param pageSize the page size
         * @return this builder
         */
        public Builder pageSize(int pageSize) {
            config.pageSize(pageSize);
            return this;
        }

        /**
         * Turns caching of single resources on or off. Default: off.
         *
         * @param enableCache true to cache responses
         * @return this builder
         */
        public Builder enableCache(boolean enableCache) {
            config.enableCache(enableCache);
            return this;
        }

        /**
         * Sets how long cached responses stay valid. Default: 5 minutes.
         *
         * @param cacheExpiration the expiration time
         * @return this builder
         */
        public Builder cacheExpiration(Duration cacheExpiration) {
            config.cacheExpiration(cacheExpiration);
            return this;
        }

        /**
         * Sets the maximum number of cached responses. Default: 1000.
         *
         * @param cacheMaxSize the maximum size
         * @return this builder
         */
        public Builder cacheMaxSize(int cacheMaxSize) {
            config.cacheMaxSize(cacheMaxSize);
            return this;
        }

        /**
         * Sets the GitHub REST API version to request. Default: {@code 2022-11-28}.
         *
         * @param apiVersion the API version
         * @return this builder
         */
        public Builder apiVersion(String apiVersion) {
            config.apiVersion(apiVersion);
            return this;
        }

        /**
         * Sets the {@code User-Agent} header. GitHub recommends naming your application here.
         *
         * @param userAgent the user agent
         * @return this builder
         */
        public Builder userAgent(String userAgent) {
            config.userAgent(userAgent);
            return this;
        }

        /**
         * Reads settings from environment variables. A value set on this builder always wins over its variable,
         * whether it is set before or after this call. Empty and malformed variables are ignored.
         *
         * <ul>
         *   <li>{@code GITHUB_TOKEN}: access token</li>
         *   <li>{@code GITHUB_BASE_URL}: API base URL</li>
         *   <li>{@code GITHUB_CACHE_ENABLED}: {@code true} or {@code false}</li>
         *   <li>{@code GITHUB_CACHE_EXPIRATION_MINUTES}: cache expiration in minutes</li>
         *   <li>{@code GITHUB_TIMEOUT_SECONDS}: timeout in seconds</li>
         *   <li>{@code GITHUB_MAX_RETRIES}: number of retries</li>
         * </ul>
         *
         * @return this builder
         */
        public Builder fromEnvironment() {
            config.fromEnvironment();
            return this;
        }

        /**
         * Builds the client.
         *
         * @return the client
         * @throws IllegalArgumentException if a value is out of range
         */
        public GitHubClient build() {
            return new GitHubClient(config.build());
        }
    }
}
