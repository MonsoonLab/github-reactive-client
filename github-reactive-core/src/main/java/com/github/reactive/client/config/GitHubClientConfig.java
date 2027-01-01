package com.github.reactive.client.config;

import com.github.reactive.client.cache.CacheManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.time.Duration;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.UnaryOperator;

/**
 * Immutable configuration of a GitHub client. Create it with {@link #builder()} or {@link #fromEnvironment()}.
 */
public class GitHubClientConfig {
    private static final Logger logger = LoggerFactory.getLogger(GitHubClientConfig.class);

    private final String baseUrl;
    private final String token;
    private final Duration timeout;
    private final int maxRetries;
    private final Duration retryBackoff;
    private final Duration maxRateLimitWait;
    private final int pageSize;
    private final boolean enableCache;
    private final Duration cacheExpiration;
    private final int cacheMaxSize;
    private final String apiVersion;
    private final String userAgent;

    private GitHubClientConfig(Builder builder) {
        this.baseUrl = checkBaseUrl(orDefault(builder.baseUrl, "https://api.github.com"));
        this.token = builder.token == null || builder.token.isBlank() ? null : builder.token.trim();
        this.timeout = checkPositive("timeout", orDefault(builder.timeout, Duration.ofSeconds(30)));
        this.maxRetries = checkRange("maxRetries", orDefault(builder.maxRetries, 3), 0, Integer.MAX_VALUE);
        this.retryBackoff = checkPositive("retryBackoff", orDefault(builder.retryBackoff, Duration.ofSeconds(1)));
        this.maxRateLimitWait = orDefault(builder.maxRateLimitWait, Duration.ofMinutes(1));
        this.pageSize = checkRange("pageSize", orDefault(builder.pageSize, 100), 1, 100);
        this.enableCache = orDefault(builder.enableCache, false);
        this.cacheExpiration = checkPositive("cacheExpiration",
                orDefault(builder.cacheExpiration, Duration.ofMinutes(5)));
        this.cacheMaxSize = checkRange("cacheMaxSize",
                orDefault(builder.cacheMaxSize, CacheManager.DEFAULT_MAX_SIZE), 1, Integer.MAX_VALUE);
        this.apiVersion = orDefault(builder.apiVersion, "2022-11-28");
        this.userAgent = orDefault(builder.userAgent, "github-reactive-client");
    }

    private static <T> T orDefault(T value, T defaultValue) {
        return value == null ? defaultValue : value;
    }

    private static String checkBaseUrl(String baseUrl) {
        String trimmed = baseUrl.trim().replaceAll("/+$", "");
        URI uri = URI.create(trimmed);
        if (uri.getHost() == null || !String.valueOf(uri.getScheme()).matches("(?i)https?")) {
            throw new IllegalArgumentException("baseUrl must be an http or https URL: " + baseUrl);
        }
        return trimmed;
    }

    private static Duration checkPositive(String name, Duration value) {
        if (value.isNegative() || value.isZero()) {
            throw new IllegalArgumentException(name + " must be positive: " + value);
        }
        return value;
    }

    private static int checkRange(String name, int value, int min, int max) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(name + " must be between " + min + " and " + max + ": " + value);
        }
        return value;
    }

    /**
     * Returns the API base URL, without a trailing slash.
     *
     * @return the base URL
     */
    public String getBaseUrl() {
        return baseUrl;
    }

    /**
     * Returns the access token.
     *
     * @return the token, or empty for anonymous access
     */
    public Optional<String> getToken() {
        return Optional.ofNullable(token);
    }

    /**
     * Returns the time allowed for connecting and for waiting for a response.
     *
     * @return the timeout
     */
    public Duration getTimeout() {
        return timeout;
    }

    /**
     * Returns how often a failed request is repeated.
     *
     * @return the number of retries
     */
    public int getMaxRetries() {
        return maxRetries;
    }

    /**
     * Returns the delay before the first retry. It doubles with each further retry, up to 30 seconds.
     *
     * @return the initial delay
     */
    public Duration getRetryBackoff() {
        return retryBackoff;
    }

    /**
     * Returns the longest rate limit wait that is retried. Longer waits fail at once.
     *
     * @return the longest wait
     */
    public Duration getMaxRateLimitWait() {
        return maxRateLimitWait;
    }

    /**
     * Returns the number of items requested per page.
     *
     * @return the page size
     */
    public int getPageSize() {
        return pageSize;
    }

    /**
     * Tells whether responses are cached.
     *
     * @return true if caching is on
     */
    public boolean isCacheEnabled() {
        return enableCache;
    }

    /**
     * Returns how long cached responses stay valid.
     *
     * @return the expiration time
     */
    public Duration getCacheExpiration() {
        return cacheExpiration;
    }

    /**
     * Returns the maximum number of cached responses.
     *
     * @return the maximum size
     */
    public int getCacheMaxSize() {
        return cacheMaxSize;
    }

    /**
     * Returns the value of the {@code X-GitHub-Api-Version} header.
     *
     * @return the API version
     */
    public String getApiVersion() {
        return apiVersion;
    }

    /**
     * Returns the value of the {@code User-Agent} header.
     *
     * @return the user agent
     */
    public String getUserAgent() {
        return userAgent;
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
     * Creates a builder that reads its values from environment variables.
     *
     * @return a new builder
     * @see Builder#fromEnvironment()
     */
    public static Builder fromEnvironment() {
        return new Builder().fromEnvironment();
    }

    /**
     * Builds a {@link GitHubClientConfig}. Anything that is not set keeps its default.
     */
    public static class Builder {
        private String baseUrl;
        private String token;
        private Duration timeout;
        private Integer maxRetries;
        private Duration retryBackoff;
        private Duration maxRateLimitWait;
        private Integer pageSize;
        private Boolean enableCache;
        private Duration cacheExpiration;
        private Integer cacheMaxSize;
        private String apiVersion;
        private String userAgent;

        /**
         * Sets the API base URL. Default: {@code https://api.github.com}. For GitHub Enterprise Server use
         * {@code https://HOSTNAME/api/v3}.
         *
         * @param baseUrl the base URL
         * @return this builder
         */
        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        /**
         * Sets the access token. Default: none, which limits the client to public data.
         *
         * @param token the token; null or blank means none
         * @return this builder
         */
        public Builder token(String token) {
            this.token = token;
            return this;
        }

        /**
         * Sets the time allowed for connecting and for waiting for a response. Default: 30 seconds.
         *
         * @param timeout the timeout
         * @return this builder
         */
        public Builder timeout(Duration timeout) {
            this.timeout = timeout;
            return this;
        }

        /**
         * Sets how often a failed request is repeated. Default: 3. Use 0 to turn retries off.
         *
         * @param maxRetries the number of retries
         * @return this builder
         */
        public Builder maxRetries(int maxRetries) {
            this.maxRetries = maxRetries;
            return this;
        }

        /**
         * Sets the delay before the first retry. Default: 1 second. It doubles with each further retry.
         *
         * @param retryBackoff the initial delay
         * @return this builder
         */
        public Builder retryBackoff(Duration retryBackoff) {
            this.retryBackoff = retryBackoff;
            return this;
        }

        /**
         * Sets the longest rate limit wait that is retried. Default: 1 minute. Longer waits fail at once.
         *
         * @param maxRateLimitWait the longest wait; zero only retries limits that are already over
         * @return this builder
         */
        public Builder maxRateLimitWait(Duration maxRateLimitWait) {
            this.maxRateLimitWait = maxRateLimitWait;
            return this;
        }

        /**
         * Sets the number of items requested per page, from 1 to 100. Default: 100.
         *
         * @param pageSize the page size
         * @return this builder
         */
        public Builder pageSize(int pageSize) {
            this.pageSize = pageSize;
            return this;
        }

        /**
         * Turns caching of single resources on or off. Default: off.
         *
         * @param enableCache true to cache responses
         * @return this builder
         */
        public Builder enableCache(boolean enableCache) {
            this.enableCache = enableCache;
            return this;
        }

        /**
         * Sets how long cached responses stay valid. Default: 5 minutes.
         *
         * @param cacheExpiration the expiration time
         * @return this builder
         */
        public Builder cacheExpiration(Duration cacheExpiration) {
            this.cacheExpiration = cacheExpiration;
            return this;
        }

        /**
         * Sets the maximum number of cached responses. Default: 1000.
         *
         * @param cacheMaxSize the maximum size
         * @return this builder
         */
        public Builder cacheMaxSize(int cacheMaxSize) {
            this.cacheMaxSize = cacheMaxSize;
            return this;
        }

        /**
         * Sets the GitHub REST API version to request. Default: {@code 2022-11-28}.
         *
         * @param apiVersion the API version
         * @return this builder
         */
        public Builder apiVersion(String apiVersion) {
            this.apiVersion = apiVersion;
            return this;
        }

        /**
         * Sets the {@code User-Agent} header. GitHub recommends naming your application here.
         *
         * @param userAgent the user agent
         * @return this builder
         */
        public Builder userAgent(String userAgent) {
            this.userAgent = userAgent;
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
            return fromEnvironment(System::getenv);
        }

        Builder fromEnvironment(UnaryOperator<String> environment) {
            read(environment, "GITHUB_TOKEN", token, text -> text, this::token);
            read(environment, "GITHUB_BASE_URL", baseUrl, text -> text, this::baseUrl);
            read(environment, "GITHUB_CACHE_ENABLED", enableCache, Boolean::valueOf, this::enableCache);
            read(environment, "GITHUB_CACHE_EXPIRATION_MINUTES", cacheExpiration,
                    text -> Duration.ofMinutes(Long.parseLong(text)), this::cacheExpiration);
            read(environment, "GITHUB_TIMEOUT_SECONDS", timeout,
                    text -> Duration.ofSeconds(Long.parseLong(text)), this::timeout);
            read(environment, "GITHUB_MAX_RETRIES", maxRetries, Integer::valueOf, this::maxRetries);
            return this;
        }

        private static <T> void read(UnaryOperator<String> environment, String name, T current,
                                     Function<String, T> parser, Consumer<T> setter) {
            String text = environment.apply(name);
            if (current != null || text == null || text.isBlank()) {
                return;
            }
            try {
                setter.accept(parser.apply(text.trim()));
            } catch (NumberFormatException e) {
                logger.warn("Ignoring {}: '{}' is not a whole number", name, text);
            }
        }

        /**
         * Builds the configuration.
         *
         * @return the configuration
         * @throws IllegalArgumentException if a value is out of range
         */
        public GitHubClientConfig build() {
            return new GitHubClientConfig(this);
        }
    }
}
