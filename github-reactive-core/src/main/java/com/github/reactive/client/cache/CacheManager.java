package com.github.reactive.client.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory cache for GitHub API responses, limited by age and by number of entries.
 *
 * <p>Cached objects are shared between callers, so treat them as read-only.
 */
public class CacheManager {
    /** Number of entries kept when no limit is given. */
    public static final int DEFAULT_MAX_SIZE = 1000;

    private static final Logger logger = LoggerFactory.getLogger(CacheManager.class);

    private final Map<String, CacheEntry> cache = new ConcurrentHashMap<>();
    private final Duration defaultExpiration;
    private final int maxSize;

    /**
     * Creates a cache that holds up to {@link #DEFAULT_MAX_SIZE} entries.
     *
     * @param defaultExpiration how long entries stay valid
     */
    public CacheManager(Duration defaultExpiration) {
        this(defaultExpiration, DEFAULT_MAX_SIZE);
    }

    /**
     * Creates a cache.
     *
     * @param defaultExpiration how long entries stay valid
     * @param maxSize maximum number of entries; the entry closest to expiring is dropped to make room
     */
    public CacheManager(Duration defaultExpiration, int maxSize) {
        this.defaultExpiration = defaultExpiration;
        this.maxSize = maxSize;
    }

    /**
     * Looks up an entry.
     *
     * @param key cache key
     * @param type expected type of the value
     * @param <T> value type
     * @return the value, or empty if it is missing, expired or of another type
     */
    public <T> Mono<T> get(String key, Class<T> type) {
        return Mono.fromSupplier(() -> {
            CacheEntry entry = cache.get(key);
            if (entry == null) {
                logger.debug("Cache miss: {}", key);
                return null;
            }
            if (entry.isExpired()) {
                logger.debug("Cache entry expired: {}", key);
                cache.remove(key, entry);
                return null;
            }
            logger.debug("Cache hit: {}", key);
            return type.isInstance(entry.value) ? type.cast(entry.value) : null;
        });
    }

    /**
     * Stores a value with the default expiration.
     *
     * @param key cache key
     * @param value value to store
     * @param <T> value type
     * @return the stored value
     */
    public <T> Mono<T> put(String key, T value) {
        return put(key, value, defaultExpiration);
    }

    /**
     * Stores a value.
     *
     * @param key cache key
     * @param value value to store
     * @param expiration how long the entry stays valid
     * @param <T> value type
     * @return the stored value
     */
    public <T> Mono<T> put(String key, T value, Duration expiration) {
        return Mono.fromSupplier(() -> {
            if (cache.size() >= maxSize && !cache.containsKey(key)) {
                makeRoom();
            }
            cache.put(key, new CacheEntry(value, Instant.now().plus(expiration)));
            return value;
        });
    }

    /**
     * Removes one entry.
     *
     * @param key cache key
     * @return completes when the entry is gone
     */
    public Mono<Void> evict(String key) {
        return Mono.fromRunnable(() -> cache.remove(key));
    }

    /**
     * Removes the entry for an API path and everything below it, ignoring case as GitHub does for names.
     * For example, {@code /repos/MonsoonLab/app} also removes {@code /repos/MonsoonLab/app/issues/1},
     * but not {@code /repos/MonsoonLab/app-2}.
     *
     * @param path API path
     * @return completes when the entries are gone
     */
    public Mono<Void> evictPath(String path) {
        return Mono.fromRunnable(() -> cache.keySet().removeIf(key -> key.regionMatches(true, 0, path, 0, path.length())
                && (key.length() == path.length() || "/?".indexOf(key.charAt(path.length())) >= 0)));
    }

    /**
     * Removes all entries.
     *
     * @return completes when the cache is empty
     */
    public Mono<Void> clear() {
        return Mono.fromRunnable(cache::clear);
    }

    /**
     * Returns the number of entries, including expired ones that have not been removed yet.
     *
     * @return number of entries
     */
    public int size() {
        return cache.size();
    }

    private void makeRoom() {
        cache.values().removeIf(CacheEntry::isExpired);
        if (cache.size() >= maxSize) {
            cache.entrySet().stream()
                    .min(Comparator.comparing(entry -> entry.getValue().expirationTime))
                    .ifPresent(oldest -> cache.remove(oldest.getKey()));
        }
    }

    private static final class CacheEntry {
        private final Object value;
        private final Instant expirationTime;

        private CacheEntry(Object value, Instant expirationTime) {
            this.value = value;
            this.expirationTime = expirationTime;
        }

        private boolean isExpired() {
            return !Instant.now().isBefore(expirationTime);
        }
    }
}
