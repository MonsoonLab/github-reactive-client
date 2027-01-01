package com.github.reactive.client.http;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.github.reactive.client.config.GitHubClientConfig;
import org.reactivestreams.Publisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Non-blocking HTTP client for the GitHub REST API, built on the JDK {@link HttpClient}.
 *
 * <p>It takes care of authentication, JSON conversion, pagination, retries, rate limits and error mapping.
 * Obtain it from {@code GitHubClient.http()} to call endpoints that have no dedicated method.
 *
 * <p>Nothing is sent until the returned {@link Mono} or {@link Flux} is subscribed to, and every subscription
 * sends the request again.
 */
public class ReactiveHttpClient {
    private static final Logger logger = LoggerFactory.getLogger(ReactiveHttpClient.class);

    private static final String JSON = "application/vnd.github+json";
    private static final String RAW = "application/vnd.github.raw+json";
    private static final String BINARY = "application/octet-stream";
    private static final Pattern NEXT_LINK = Pattern.compile("<([^>]+)>\\s*;[^,]*rel=\"next\"");
    private static final Set<Integer> GET_REDIRECTS = Set.of(301, 302, 303, 307, 308);
    private static final Set<Integer> METHOD_PRESERVING_REDIRECTS = Set.of(307, 308);
    private static final int MAX_REDIRECTS = 5;
    private static final Duration MAX_BACKOFF = Duration.ofSeconds(30);
    private static final Duration DEFAULT_RATE_LIMIT_WAIT = Duration.ofMinutes(1);

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final GitHubClientConfig config;
    private final URI baseUri;

    /**
     * Creates a client.
     *
     * @param config client configuration
     */
    public ReactiveHttpClient(GitHubClientConfig config) {
        this.config = config;
        this.baseUri = URI.create(config.getBaseUrl());
        this.objectMapper = JsonMapper.builder()
                .addModule(new JavaTimeModule())
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .build();
        // Redirects are followed by this class, so that the token is never sent to another host.
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(config.getTimeout())
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    /**
     * Sends a GET request.
     *
     * @param path path relative to the base URL, starting with {@code /} (see {@link ApiPath})
     * @param responseType type to convert the JSON response to
     * @param <T> response type
     * @return the response, or empty if the response has no body
     */
    public <T> Mono<T> get(String path, Class<T> responseType) {
        return request("GET", path, null, responseType);
    }

    /**
     * Sends a GET request whose response has a generic type.
     *
     * @param path path relative to the base URL
     * @param responseType type to convert the JSON response to
     * @param <T> response type
     * @return the response, or empty if the response has no body
     */
    public <T> Mono<T> get(String path, TypeReference<T> responseType) {
        JavaType type = objectMapper.constructType(responseType);
        return execute("GET", path, null, JSON).flatMap(response -> parse(response, type));
    }

    /**
     * Streams every item of a paginated endpoint that returns a JSON array.
     *
     * <p>Pages are requested one at a time and only as items are consumed, so {@code take(n)} stops the paging.
     *
     * @param path path relative to the base URL
     * @param itemType type of each item
     * @param <T> item type
     * @return all items from all pages
     */
    public <T> Flux<T> getAll(String path, Class<T> itemType) {
        return getAll(path, null, itemType);
    }

    /**
     * Streams every item of a paginated endpoint that wraps its array in an object, such as
     * {@code {"total_count": 1, "workflow_runs": [...]}}.
     *
     * @param path path relative to the base URL
     * @param itemsField name of the field holding the array, or null if the response is the array itself
     * @param itemType type of each item
     * @param <T> item type
     * @return all items from all pages
     */
    public <T> Flux<T> getAll(String path, String itemsField, Class<T> itemType) {
        String firstPage = path.matches(".*[?&]per_page=.*")
                ? path
                : path + (path.contains("?") ? "&" : "?") + "per_page=" + config.getPageSize();
        return Flux.defer(() -> {
            Iterator<Publisher<? extends T>> pages = new PageIterator<>(firstPage, itemsField, itemType);
            return Flux.concat(() -> pages);
        });
    }

    /**
     * Downloads a response without converting it, for example a file or an archive.
     *
     * @param path path relative to the base URL
     * @return the response body
     */
    public Mono<byte[]> getBytes(String path) {
        return execute("GET", path, null, BINARY).map(HttpResponse::body);
    }

    /**
     * Downloads the raw content of a repository file.
     *
     * @param path path of a contents endpoint
     * @return the file content
     */
    public Mono<byte[]> getRawContent(String path) {
        return execute("GET", path, null, RAW).map(HttpResponse::body);
    }

    /**
     * Calls an endpoint that answers "yes" with a success status and "no" with 404.
     *
     * @param path path relative to the base URL
     * @return true or false; any status other than success or 404 is an error
     */
    public Mono<Boolean> exists(String path) {
        return execute("GET", path, null, JSON)
                .map(response -> true)
                .onErrorReturn(NotFoundException.class, false);
    }

    /**
     * Sends a POST request.
     *
     * @param path path relative to the base URL
     * @param body object to send as JSON, or null for no body
     * @param responseType type to convert the JSON response to, or {@code Void.class} to ignore it
     * @param <T> response type
     * @return the response, or empty if there is none
     */
    public <T> Mono<T> post(String path, Object body, Class<T> responseType) {
        return request("POST", path, body, responseType);
    }

    /**
     * Sends a PUT request.
     *
     * @param path path relative to the base URL
     * @param body object to send as JSON, or null for no body
     * @param responseType type to convert the JSON response to, or {@code Void.class} to ignore it
     * @param <T> response type
     * @return the response, or empty if there is none
     */
    public <T> Mono<T> put(String path, Object body, Class<T> responseType) {
        return request("PUT", path, body, responseType);
    }

    /**
     * Sends a PATCH request.
     *
     * @param path path relative to the base URL
     * @param body object to send as JSON, or null for no body
     * @param responseType type to convert the JSON response to, or {@code Void.class} to ignore it
     * @param <T> response type
     * @return the response, or empty if there is none
     */
    public <T> Mono<T> patch(String path, Object body, Class<T> responseType) {
        return request("PATCH", path, body, responseType);
    }

    /**
     * Sends a DELETE request.
     *
     * @param path path relative to the base URL
     * @return completes when the resource is deleted
     */
    public Mono<Void> delete(String path) {
        return request("DELETE", path, null, Void.class);
    }

    /**
     * Sends a DELETE request with a body.
     *
     * @param path path relative to the base URL
     * @param body object to send as JSON, or null for no body
     * @param responseType type to convert the JSON response to, or {@code Void.class} to ignore it
     * @param <T> response type
     * @return the response, or empty if there is none
     */
    public <T> Mono<T> delete(String path, Object body, Class<T> responseType) {
        return request("DELETE", path, body, responseType);
    }

    private <T> Mono<T> request(String method, String path, Object body, Class<T> responseType) {
        JavaType type = objectMapper.constructType(responseType);
        return execute(method, path, body, JSON).flatMap(response -> parse(response, type));
    }

    private Mono<HttpResponse<byte[]>> execute(String method, String path, Object body, String accept) {
        return Mono.defer(() -> {
            URI uri = URI.create(path.startsWith("/") ? config.getBaseUrl() + path : path);
            byte[] json = body == null ? null : toJson(body);
            return send(method, uri, json, accept, 0);
        }).retryWhen(retryPolicy(method));
    }

    private Mono<HttpResponse<byte[]>> send(String method, URI uri, byte[] json, String accept, int redirects) {
        HttpRequest request = buildRequest(method, uri, json, accept);
        logger.debug("{} {}", method, uri);
        return Mono.fromFuture(() -> httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofByteArray()))
                .flatMap(response -> {
                    int status = response.statusCode();
                    logger.debug("{} {} -> {}", method, uri, status);
                    if (status < 300) {
                        return Mono.just(response);
                    }
                    URI target = response.headers().firstValue("Location").map(uri::resolve).orElse(null);
                    if (target != null && redirects < MAX_REDIRECTS && mayFollow(method, status, target)) {
                        return send(method, target, json, accept, redirects + 1);
                    }
                    return Mono.error(toException(method, response));
                });
    }

    private HttpRequest buildRequest(String method, URI uri, byte[] json, String accept) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(uri)
                .timeout(config.getTimeout())
                .header("Accept", accept)
                .header("User-Agent", config.getUserAgent());
        if (isApiHost(uri)) {
            builder.header("X-GitHub-Api-Version", config.getApiVersion());
            config.getToken().ifPresent(token -> builder.header("Authorization", "Bearer " + token));
        }
        if (json == null) {
            return builder.method(method, HttpRequest.BodyPublishers.noBody()).build();
        }
        return builder.header("Content-Type", "application/json")
                .method(method, HttpRequest.BodyPublishers.ofByteArray(json))
                .build();
    }

    private boolean mayFollow(String method, int status, URI target) {
        if (method.equals("GET")) {
            return GET_REDIRECTS.contains(status);
        }
        return METHOD_PRESERVING_REDIRECTS.contains(status) && isApiHost(target);
    }

    private boolean isApiHost(URI uri) {
        return baseUri.getScheme().equalsIgnoreCase(uri.getScheme())
                && baseUri.getHost().equalsIgnoreCase(uri.getHost())
                && baseUri.getPort() == uri.getPort();
    }

    private byte[] toJson(Object body) {
        try {
            return objectMapper.writeValueAsBytes(body);
        } catch (IOException e) {
            throw new IllegalArgumentException("Request body cannot be converted to JSON: " + e.getMessage(), e);
        }
    }

    private <T> Mono<T> parse(HttpResponse<byte[]> response, JavaType type) {
        if (type.hasRawClass(Void.class) || response.body().length == 0) {
            return Mono.empty();
        }
        return Mono.fromCallable(() -> {
            try {
                return objectMapper.readValue(response.body(), type);
            } catch (IOException e) {
                throw parseException(response, type, e);
            }
        });
    }

    private <T> List<T> parseItems(HttpResponse<byte[]> response, String itemsField, Class<T> itemType) {
        JavaType listType = objectMapper.getTypeFactory().constructCollectionType(List.class, itemType);
        if (response.body().length == 0) {
            return List.of();
        }
        try {
            JsonNode root = objectMapper.readTree(response.body());
            return objectMapper.readValue(
                    objectMapper.treeAsTokens(itemsField == null ? root : root.path(itemsField)), listType);
        } catch (IOException e) {
            throw parseException(response, listType, e);
        }
    }

    private static ResponseParseException parseException(HttpResponse<byte[]> response, JavaType type, IOException e) {
        return new ResponseParseException("Failed to parse the response of " + response.uri() + " as "
                + type.toCanonical() + ": " + e.getMessage(), e);
    }

    private Retry retryPolicy(String method) {
        return Retry.from(signals -> signals.concatMap(signal -> {
            Throwable failure = signal.failure();
            long attempt = signal.totalRetries();
            Optional<Duration> delay = attempt < config.getMaxRetries()
                    ? retryDelay(method, failure, attempt)
                    : Optional.empty();
            if (delay.isEmpty()) {
                return Mono.<Long>error(failure);
            }
            logger.warn("Retry {}/{} in {} ms after: {}", attempt + 1, config.getMaxRetries(),
                    delay.get().toMillis(), failure.toString());
            return Mono.delay(delay.get());
        }));
    }

    private Optional<Duration> retryDelay(String method, Throwable failure, long attempt) {
        if (failure instanceof RateLimitException) {
            return Optional.of(((RateLimitException) failure).getRetryAfter())
                    .filter(wait -> wait.compareTo(config.getMaxRateLimitWait()) <= 0);
        }
        return isRetryable(method, failure) ? Optional.of(backoff(attempt)) : Optional.empty();
    }

    static boolean isRetryable(String method, Throwable failure) {
        if (failure instanceof ConnectException || failure instanceof HttpConnectTimeoutException) {
            return true;
        }
        // GitHub may already have applied a POST that ended in one of the other errors, so repeating it is unsafe.
        return !method.equals("POST") && (failure instanceof IOException
                || failure instanceof HttpException && ((HttpException) failure).getStatusCode() >= 500);
    }

    private Duration backoff(long attempt) {
        long ceiling = Math.min(config.getRetryBackoff().toMillis() << Math.min(attempt, 10), MAX_BACKOFF.toMillis());
        return Duration.ofMillis(ceiling / 2 + ThreadLocalRandom.current().nextLong(ceiling / 2 + 1));
    }

    private HttpException toException(String method, HttpResponse<byte[]> response) {
        ErrorDetails details = new ErrorDetails(method, response, readErrorBody(response.body()));
        switch (details.statusCode) {
            case 401:
                return new UnauthorizedException(details);
            case 403:
                return isRateLimited(details, response)
                        ? new RateLimitException(details, rateLimitWait(response))
                        : new ForbiddenException(details);
            case 404:
                return new NotFoundException(details);
            case 409:
                return new ConflictException(details);
            case 422:
                return new ValidationException(details);
            case 429:
                return new RateLimitException(details, rateLimitWait(response));
            default:
                return new HttpException(details);
        }
    }

    private JsonNode readErrorBody(byte[] body) {
        try {
            return objectMapper.readTree(body);
        } catch (IOException e) {
            return objectMapper.createObjectNode();
        }
    }

    private static boolean isRateLimited(ErrorDetails details, HttpResponse<byte[]> response) {
        return response.headers().firstValue("Retry-After").isPresent()
                || response.headers().firstValue("X-RateLimit-Remaining").filter("0"::equals).isPresent()
                || details.githubMessage.toLowerCase().contains("rate limit");
    }

    private static Duration rateLimitWait(HttpResponse<byte[]> response) {
        Optional<Long> retryAfter = longHeader(response, "Retry-After");
        if (retryAfter.isPresent()) {
            return Duration.ofSeconds(retryAfter.get());
        }
        return longHeader(response, "X-RateLimit-Reset")
                .filter(reset -> response.headers().firstValue("X-RateLimit-Remaining").filter("0"::equals).isPresent())
                .map(reset -> Duration.between(Instant.now(), Instant.ofEpochSecond(reset).plusSeconds(1)))
                .map(wait -> wait.isNegative() ? Duration.ZERO : wait)
                .orElse(DEFAULT_RATE_LIMIT_WAIT);
    }

    private static Optional<Long> longHeader(HttpResponse<byte[]> response, String name) {
        return response.headers().firstValue(name).filter(text -> text.matches("\\d{1,15}")).map(Long::valueOf);
    }

    /** Supplies one publisher per page, following the "next" link of the page before it. */
    private final class PageIterator<T> implements Iterator<Publisher<? extends T>> {
        private final String itemsField;
        private final Class<T> itemType;
        private volatile String nextPage;

        private PageIterator(String firstPage, String itemsField, Class<T> itemType) {
            this.nextPage = firstPage;
            this.itemsField = itemsField;
            this.itemType = itemType;
        }

        @Override
        public boolean hasNext() {
            return nextPage != null;
        }

        @Override
        public Publisher<? extends T> next() {
            return execute("GET", nextPage, null, JSON).flatMapIterable(response -> {
                Matcher link = NEXT_LINK.matcher(String.join(",", response.headers().allValues("Link")));
                nextPage = link.find() ? link.group(1) : null;
                return parseItems(response, itemsField, itemType);
            });
        }
    }

    /** What is known about a failed request. */
    private static final class ErrorDetails {
        private final int statusCode;
        private final String summary;
        private final String githubMessage;
        private final String documentationUrl;
        private final List<String> errors = new ArrayList<>();

        private ErrorDetails(String method, HttpResponse<byte[]> response, JsonNode body) {
            this.statusCode = response.statusCode();
            this.githubMessage = body.path("message").asText("");
            this.documentationUrl = body.path("documentation_url").asText(null);
            for (JsonNode error : body.path("errors")) {
                errors.add(describe(error));
            }
            this.summary = method + " " + response.uri() + " failed with status " + statusCode
                    + (githubMessage.isEmpty() ? "" : ": " + githubMessage)
                    + (errors.isEmpty() ? "" : " " + errors);
        }

        private static String describe(JsonNode error) {
            if (error.isTextual()) {
                return error.asText();
            }
            if (error.hasNonNull("message")) {
                return error.get("message").asText();
            }
            return String.join(" ", error.path("resource").asText(""), error.path("field").asText(""),
                    error.path("code").asText("")).trim();
        }
    }

    /** A response with an error status. Subclasses cover the statuses that callers usually handle. */
    public static class HttpException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        private final int statusCode;
        private final String githubMessage;
        private final String documentationUrl;
        private final transient List<String> errors;

        /**
         * Creates an exception without a status code.
         *
         * @param message exception message
         */
        public HttpException(String message) {
            this(message, 0);
        }

        /**
         * Creates an exception.
         *
         * @param message exception message
         * @param statusCode HTTP status code
         */
        public HttpException(String message, int statusCode) {
            super(message);
            this.statusCode = statusCode;
            this.githubMessage = message;
            this.documentationUrl = null;
            this.errors = List.of();
        }

        private HttpException(ErrorDetails details) {
            super(details.summary);
            this.statusCode = details.statusCode;
            this.githubMessage = details.githubMessage;
            this.documentationUrl = details.documentationUrl;
            this.errors = Collections.unmodifiableList(details.errors);
        }

        /**
         * Returns the HTTP status code.
         *
         * @return the status code, or 0 if unknown
         */
        public int getStatusCode() {
            return statusCode;
        }

        /**
         * Returns the message GitHub sent, without the request details in {@link #getMessage()}.
         *
         * @return GitHub's message, or an empty string
         */
        public String getGitHubMessage() {
            return githubMessage;
        }

        /**
         * Returns the documentation page GitHub links to.
         *
         * @return the URL, or null
         */
        public String getDocumentationUrl() {
            return documentationUrl;
        }

        /**
         * Returns the individual problems GitHub reported, for example for each invalid field.
         *
         * @return the problems, possibly empty
         */
        public List<String> getErrors() {
            return errors == null ? List.of() : errors;
        }
    }

    /** Status 404: the resource does not exist, or the token is not allowed to see it. */
    public static class NotFoundException extends HttpException {
        private static final long serialVersionUID = 1L;

        /**
         * Creates an exception.
         *
         * @param message exception message
         */
        public NotFoundException(String message) {
            super(message, 404);
        }

        private NotFoundException(ErrorDetails details) {
            super(details);
        }
    }

    /** Status 401: the token is missing, invalid or expired. */
    public static class UnauthorizedException extends HttpException {
        private static final long serialVersionUID = 1L;

        /**
         * Creates an exception.
         *
         * @param message exception message
         */
        public UnauthorizedException(String message) {
            super(message, 401);
        }

        private UnauthorizedException(ErrorDetails details) {
            super(details);
        }
    }

    /** Status 403: the token lacks a permission. Rate limits raise {@link RateLimitException} instead. */
    public static class ForbiddenException extends HttpException {
        private static final long serialVersionUID = 1L;

        /**
         * Creates an exception.
         *
         * @param message exception message
         */
        public ForbiddenException(String message) {
            super(message, 403);
        }

        private ForbiddenException(ErrorDetails details) {
            super(details);
        }
    }

    /** Status 409: the request conflicts with the current state, for example an outdated file SHA. */
    public static class ConflictException extends HttpException {
        private static final long serialVersionUID = 1L;

        private ConflictException(ErrorDetails details) {
            super(details);
        }
    }

    /** Status 422: GitHub rejected the submitted data. See {@link #getErrors()}. */
    public static class ValidationException extends HttpException {
        private static final long serialVersionUID = 1L;

        private ValidationException(ErrorDetails details) {
            super(details);
        }
    }

    /** Status 403 or 429: a primary or secondary rate limit was exceeded. */
    public static class RateLimitException extends HttpException {
        private static final long serialVersionUID = 1L;

        private final Duration retryAfter;

        private RateLimitException(ErrorDetails details, Duration retryAfter) {
            super(details);
            this.retryAfter = retryAfter;
        }

        /**
         * Returns how long GitHub asks clients to wait before the next request.
         *
         * @return the wait time
         */
        public Duration getRetryAfter() {
            return retryAfter;
        }
    }

    /** The request succeeded, but its response does not have the expected shape. */
    public static class ResponseParseException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        private ResponseParseException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
