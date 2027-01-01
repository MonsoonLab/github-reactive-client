package com.github.reactive.client.http;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Builds correctly encoded request paths for the GitHub API.
 *
 * <p>Use it together with {@link ReactiveHttpClient} when calling an endpoint that has no dedicated method:
 * <pre>{@code
 * String path = ApiPath.of("repos", owner, repo, "deployments").query("environment", "prod").toString();
 * Flux<Map> deployments = client.http().getAll(path, Map.class);
 * }</pre>
 */
public final class ApiPath {
    private final StringBuilder value = new StringBuilder();
    private boolean hasQuery;

    private ApiPath() {
    }

    /**
     * Starts a path from individual segments. Each segment is encoded, including any {@code /} it contains.
     *
     * @param segments path segments, for example {@code "repos", "MonsoonLab", "github-reactive-client"}
     * @return a new path
     * @throws IllegalArgumentException if a segment is null, blank, {@code "."} or {@code ".."}
     */
    public static ApiPath of(Object... segments) {
        ApiPath path = new ApiPath();
        for (Object segment : segments) {
            path.append(segment);
        }
        return path;
    }

    /**
     * Appends a slash-separated path, such as a file path or a Git reference, keeping its slashes.
     *
     * @param relativePath the path to append; null, empty or {@code "/"} appends nothing
     * @return this path
     * @throws IllegalArgumentException if any part is blank, {@code "."} or {@code ".."}
     */
    public ApiPath subPath(String relativePath) {
        String trimmed = relativePath == null ? "" : relativePath.replaceAll("^/+|/+$", "");
        if (!trimmed.isEmpty()) {
            for (String part : trimmed.split("/")) {
                append(part);
            }
        }
        return this;
    }

    /**
     * Adds a query parameter. Parameters with a null value are left out.
     *
     * @param name parameter name
     * @param parameterValue parameter value, or null to skip it
     * @return this path
     */
    public ApiPath query(String name, Object parameterValue) {
        if (parameterValue != null) {
            value.append(hasQuery ? '&' : '?').append(encode(name)).append('=').append(encode(parameterValue));
            hasQuery = true;
        }
        return this;
    }

    private void append(Object segment) {
        String text = String.valueOf(segment);
        if (segment == null || text.isBlank() || text.equals(".") || text.equals("..")) {
            throw new IllegalArgumentException("Invalid path segment '" + segment + "' after '" + value + "/'");
        }
        value.append('/').append(encode(text));
    }

    private static String encode(Object raw) {
        return URLEncoder.encode(raw.toString(), StandardCharsets.UTF_8).replace("+", "%20");
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
