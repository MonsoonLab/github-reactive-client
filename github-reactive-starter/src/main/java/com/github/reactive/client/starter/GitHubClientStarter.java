package com.github.reactive.client.starter;

import com.github.reactive.client.api.GitHubClient;

import java.time.Duration;

/**
 * Shortcuts for creating a {@link GitHubClient}. Use {@link #builder()} for anything they do not cover.
 */
public final class GitHubClientStarter {

    private GitHubClientStarter() {
    }

    /**
     * Create a GitHub client with default configuration
     *
     * @param token GitHub personal access token
     * @return configured GitHubClient instance
     */
    public static GitHubClient create(String token) {
        return GitHubClient.builder()
                .token(token)
                .build();
    }

    /**
     * Create a GitHub client with custom configuration
     *
     * @param token GitHub personal access token
     * @param baseUrl Base URL for GitHub API (default: https://api.github.com)
     * @param timeout Request timeout (default: 30 seconds)
     * @param enableCache Enable in-memory caching (default: false)
     * @param cacheExpiration Cache expiration duration (default: 5 minutes)
     * @return configured GitHubClient instance
     */
    public static GitHubClient create(String token, String baseUrl, Duration timeout, 
                                     boolean enableCache, Duration cacheExpiration) {
        return GitHubClient.builder()
                .token(token)
                .baseUrl(baseUrl)
                .timeout(timeout)
                .enableCache(enableCache)
                .cacheExpiration(cacheExpiration)
                .build();
    }

    /**
     * Create a GitHub client with caching enabled
     *
     * @param token GitHub personal access token
     * @param cacheExpiration Cache expiration duration
     * @return configured GitHubClient instance with caching enabled
     */
    public static GitHubClient createWithCache(String token, Duration cacheExpiration) {
        return GitHubClient.builder()
                .token(token)
                .enableCache(true)
                .cacheExpiration(cacheExpiration)
                .build();
    }

    /**
     * Create a GitHub client without authentication (for public API access)
     *
     * @return configured GitHubClient instance
     */
    public static GitHubClient createPublic() {
        return GitHubClient.builder()
                .build();
    }

    /**
     * Create a GitHub client from environment variables
     * Reads the variables listed at {@link GitHubClient.Builder#fromEnvironment()}.
     *
     * @return configured GitHubClient instance from environment variables
     */
    public static GitHubClient fromEnvironment() {
        return GitHubClient.builder()
                .fromEnvironment()
                .build();
    }

    /**
     * Create a GitHub client from environment variables with optional token override
     *
     * @param tokenOverride Optional token to override GITHUB_TOKEN env var (can be null)
     * @return configured GitHubClient instance
     */
    public static GitHubClient fromEnvironment(String tokenOverride) {
        GitHubClient.Builder builder = GitHubClient.builder()
                .fromEnvironment();

        if (tokenOverride != null && !tokenOverride.isEmpty()) {
            builder.token(tokenOverride);
        }

        return builder.build();
    }

    /**
     * Create a GitHub client builder for advanced configuration
     *
     * @return GitHubClient.Builder instance
     */
    public static GitHubClient.Builder builder() {
        return GitHubClient.builder();
    }
}

