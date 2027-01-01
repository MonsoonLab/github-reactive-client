package com.github.reactive.client.config;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;

import static org.junit.jupiter.api.Assertions.*;

class GitHubClientConfigTest {

    @Test
    void testDefaultBuilder() {
        GitHubClientConfig config = GitHubClientConfig.builder().build();

        assertEquals("https://api.github.com", config.getBaseUrl());
        assertFalse(config.getToken().isPresent());
        assertEquals(Duration.ofSeconds(30), config.getTimeout());
        assertEquals(3, config.getMaxRetries());
        assertFalse(config.isCacheEnabled());
        assertEquals(Duration.ofMinutes(5), config.getCacheExpiration());
    }

    @Test
    void testBuilderWithAllOptions() {
        GitHubClientConfig config = GitHubClientConfig.builder()
                .baseUrl("https://custom.github.com")
                .token("test-token")
                .timeout(Duration.ofSeconds(60))
                .maxRetries(5)
                .enableCache(true)
                .cacheExpiration(Duration.ofMinutes(10))
                .build();

        assertEquals("https://custom.github.com", config.getBaseUrl());
        assertEquals("test-token", config.getToken().orElse(null));
        assertEquals(Duration.ofSeconds(60), config.getTimeout());
        assertEquals(5, config.getMaxRetries());
        assertTrue(config.isCacheEnabled());
        assertEquals(Duration.ofMinutes(10), config.getCacheExpiration());
    }

    @Test
    void testFromEnvironmentWithAllVariables() {
        GitHubClientConfig config = GitHubClientConfig.builder().fromEnvironment(Map.of(
                "GITHUB_TOKEN", "env-token",
                "GITHUB_BASE_URL", "https://env.github.com/api/v3/",
                "GITHUB_CACHE_ENABLED", "true",
                "GITHUB_CACHE_EXPIRATION_MINUTES", "15",
                "GITHUB_TIMEOUT_SECONDS", "45",
                "GITHUB_MAX_RETRIES", " 7 ")::get).build();

        assertEquals("env-token", config.getToken().orElse(null));
        assertEquals("https://env.github.com/api/v3", config.getBaseUrl());
        assertTrue(config.isCacheEnabled());
        assertEquals(Duration.ofMinutes(15), config.getCacheExpiration());
        assertEquals(Duration.ofSeconds(45), config.getTimeout());
        assertEquals(7, config.getMaxRetries());
    }

    @Test
    void testFromEnvironmentIgnoresBlankAndInvalidValues() {
        GitHubClientConfig config = GitHubClientConfig.builder().fromEnvironment(Map.of(
                "GITHUB_TOKEN", " ",
                "GITHUB_CACHE_EXPIRATION_MINUTES", "soon",
                "GITHUB_TIMEOUT_SECONDS", "1.5",
                "GITHUB_MAX_RETRIES", "many")::get).build();

        assertFalse(config.getToken().isPresent());
        assertEquals(Duration.ofMinutes(5), config.getCacheExpiration());
        assertEquals(Duration.ofSeconds(30), config.getTimeout());
        assertEquals(3, config.getMaxRetries());
    }

    @Test
    void testExplicitValuesWinOverEnvironmentInAnyOrder() {
        UnaryOperator<String> environment = Map.of("GITHUB_TOKEN", "env")::get;
        assertEquals("explicit", GitHubClientConfig.builder()
                .token("explicit").fromEnvironment(environment).build().getToken().orElse(null));
        assertEquals("explicit", GitHubClientConfig.builder()
                .fromEnvironment(environment).token("explicit").build().getToken().orElse(null));
    }

    @Test
    void testFromRealEnvironment() {
        assertNotNull(GitHubClientConfig.fromEnvironment().baseUrl("https://test.github.com").build());
    }

    @Test
    void testAdvancedOptions() {
        GitHubClientConfig defaults = GitHubClientConfig.builder().build();
        assertEquals(Duration.ofSeconds(1), defaults.getRetryBackoff());
        assertEquals(Duration.ofMinutes(1), defaults.getMaxRateLimitWait());
        assertEquals(100, defaults.getPageSize());
        assertEquals(1000, defaults.getCacheMaxSize());
        assertEquals("2022-11-28", defaults.getApiVersion());
        assertEquals("github-reactive-client", defaults.getUserAgent());
    }

    @Test
    void testRejectsInvalidValues() {
        List<UnaryOperator<GitHubClientConfig.Builder>> invalid = List.of(
                b -> b.baseUrl("api.github.com"),
                b -> b.baseUrl("ftp://api.github.com"),
                b -> b.baseUrl("https:///path"),
                b -> b.timeout(Duration.ZERO),
                b -> b.cacheExpiration(Duration.ofMinutes(-1)),
                b -> b.maxRetries(-1),
                b -> b.pageSize(101),
                b -> b.cacheMaxSize(0));
        for (UnaryOperator<GitHubClientConfig.Builder> change : invalid) {
            GitHubClientConfig.Builder builder = change.apply(GitHubClientConfig.builder());
            assertThrows(IllegalArgumentException.class, builder::build);
        }
    }

    @Test
    void testTokenOptional() {
        GitHubClientConfig configWithoutToken = GitHubClientConfig.builder().build();
        assertFalse(configWithoutToken.getToken().isPresent());
        assertFalse(GitHubClientConfig.builder().token(" ").build().getToken().isPresent());

        GitHubClientConfig configWithToken = GitHubClientConfig.builder()
                .token("token")
                .build();
        assertTrue(configWithToken.getToken().isPresent());
        assertEquals("token", configWithToken.getToken().get());
    }

    @Test
    void testCacheConfiguration() {
        GitHubClientConfig disabledCache = GitHubClientConfig.builder()
                .enableCache(false)
                .build();
        assertFalse(disabledCache.isCacheEnabled());

        GitHubClientConfig enabledCache = GitHubClientConfig.builder()
                .enableCache(true)
                .cacheExpiration(Duration.ofMinutes(30))
                .build();
        assertTrue(enabledCache.isCacheEnabled());
        assertEquals(Duration.ofMinutes(30), enabledCache.getCacheExpiration());
    }
}

