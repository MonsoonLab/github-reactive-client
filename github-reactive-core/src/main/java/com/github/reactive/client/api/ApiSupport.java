package com.github.reactive.client.api;

import com.github.reactive.client.cache.CacheManager;
import com.github.reactive.client.http.ApiPath;
import com.github.reactive.client.http.ReactiveHttpClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/** What all API classes have in common: paths, request bodies and cache handling. */
abstract class ApiSupport {
    final ReactiveHttpClient http;
    private final CacheManager cache;

    ApiSupport(ReactiveHttpClient http, CacheManager cache) {
        this.http = http;
        this.cache = cache;
    }

    /** Builds {@code /repos/OWNER/REPO/...}. */
    static ApiPath repoPath(String owner, String repo, Object... segments) {
        Object[] all = new Object[segments.length + 3];
        all[0] = "repos";
        all[1] = owner;
        all[2] = repo;
        System.arraycopy(segments, 0, all, 3, segments.length);
        return ApiPath.of(all);
    }

    /** Builds a request body from alternating names and values, leaving out null values. */
    static Map<String, Object> body(Object... namesAndValues) {
        Map<String, Object> body = new LinkedHashMap<>();
        for (int i = 0; i < namesAndValues.length; i += 2) {
            if (namesAndValues[i + 1] != null) {
                body.put((String) namesAndValues[i], namesAndValues[i + 1]);
            }
        }
        return body;
    }

    /** Copies a request body and sets one more field. */
    static Map<String, Object> with(Map<String, Object> body, String name, Object value) {
        Map<String, Object> copy = new LinkedHashMap<>(body);
        copy.put(name, value);
        return copy;
    }

    <T> Flux<T> list(ApiPath path, Class<T> itemType) {
        return http.getAll(path.toString(), itemType);
    }

    /** Gets a single resource, from the cache if possible. */
    <T> Mono<T> cached(ApiPath path, Class<T> type) {
        String key = path.toString();
        Mono<T> request = http.get(key, type);
        if (cache == null) {
            return request;
        }
        return cache.get(key, type).switchIfEmpty(request.flatMap(value -> cache.put(key, value)));
    }

    /** Runs a change to a repository and drops everything cached for it. */
    <T> Mono<T> repoWrite(String owner, String repo, Mono<T> operation) {
        return write(operation, repoPath(owner, repo).toString(), "/repositories");
    }

    /** Runs a change and drops the cached resources under the given paths, even if the change fails midway. */
    <T> Mono<T> write(Mono<T> operation, String... changedPaths) {
        if (cache == null) {
            return operation;
        }
        Runnable evict = () -> Arrays.stream(changedPaths).forEach(path -> cache.evictPath(path).subscribe());
        return operation.doOnTerminate(evict).doOnCancel(evict);
    }
}
