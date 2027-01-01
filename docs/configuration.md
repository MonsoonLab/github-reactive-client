# Configuration

Set options on `GitHubClient.builder()`. Every option has a default.

| Builder method | Environment variable | Default | Meaning |
|---|---|---|---|
| `token` | `GITHUB_TOKEN` | none | Access token. Without one, only public data is available |
| `baseUrl` | `GITHUB_BASE_URL` | `https://api.github.com` | API address |
| `timeout` | `GITHUB_TIMEOUT_SECONDS` | 30 seconds | Time to connect, and to wait for a response to start |
| `maxRetries` | `GITHUB_MAX_RETRIES` | 3 | Number of repeated attempts. 0 turns retries off |
| `retryBackoff` | | 1 second | Delay before the first retry. It doubles each time, up to 30 seconds |
| `maxRateLimitWait` | | 1 minute | Longest rate limit wait that is retried |
| `pageSize` | | 100 | Items per page, from 1 to 100 |
| `enableCache` | `GITHUB_CACHE_ENABLED` | false | Keep responses in memory |
| `cacheExpiration` | `GITHUB_CACHE_EXPIRATION_MINUTES` | 5 minutes | How long cached responses are used |
| `cacheMaxSize` | | 1000 | Maximum number of cached responses |
| `apiVersion` | | `2022-11-28` | `X-GitHub-Api-Version` header |
| `userAgent` | | `github-reactive-client` | `User-Agent` header. GitHub recommends the name of your app |

`build()` throws an `IllegalArgumentException` if a value is out of range.

## Environment variables

```java
GitHubClient client = GitHubClient.builder()
        .fromEnvironment()
        .timeout(Duration.ofSeconds(10))
        .build();
```

A value that you set on the builder always wins over its variable, whether you set it before or after
`fromEnvironment()`. Empty variables are ignored. Variables that should be numbers but are not are ignored with a
warning in the log.

## GitHub Enterprise Server

```java
GitHubClient client = GitHubClient.builder()
        .baseUrl("https://github.example.com/api/v3")
        .token(System.getenv("GITHUB_TOKEN"))
        .build();
```

## Retries

| Problem | GET, PUT, PATCH, DELETE | POST |
|---|---|---|
| No connection could be made | retried | retried |
| Connection lost, or no response in time | retried | not retried |
| Status 500 and above | retried | not retried |
| Rate limit with a short wait | retried | retried |
| Any other status | not retried | not retried |

A POST usually creates something. If its response gets lost, GitHub may have created it already, so the client reports
the error instead of creating it twice.

When the retries are used up, you get the last error itself, not a wrapper.

## Rate limits

GitHub limits requests per hour, and search requests per minute. If a limit is reached, the client waits and tries
again, as long as the wait is not longer than `maxRateLimitWait`. Otherwise it fails at once with a
`RateLimitException`, whose `getRetryAfter()` says how long to wait.

Use `client.rateLimit()` to see what is left. That call is free.

## Lists

A `Flux` loads one page at a time, when the items of the page before have been used. Limit long lists with `take(n)`.
If you need fewer than 100 items, a smaller `pageSize` makes the response smaller.

`repositories().listAll(...)` and `users().listAll(...)` cover all of GitHub, so never collect them without a limit.

## Cache

With `enableCache(true)`, methods that get a single resource, such as `repositories().get(...)`, answer repeated calls
from memory. Lists, searches, rate limits and everything about GitHub Actions always ask GitHub.

- A change made through the same client removes the cached responses of that repository, gist, user or organization.
- Changes made elsewhere become visible when the entry expires, or after `client.clearCache()`.
- Cached objects are shared, so do not modify them.

## Redirects

The client follows redirects, for example for renamed repositories and for downloads. It sends the token only to the
host in `baseUrl`.

## Logging

The library logs through [SLF4J](https://www.slf4j.org) under `com.github.reactive.client`:

- `WARN`: retries and ignored environment variables
- `DEBUG`: every request with its status, and cache hits and misses

Tokens and request bodies are never logged. Failed calls are not logged, because you get them as exceptions. To see
log messages, add an SLF4J provider such as Logback, and in `logback.xml`:

```xml
<logger name="com.github.reactive.client" level="DEBUG"/>
```
