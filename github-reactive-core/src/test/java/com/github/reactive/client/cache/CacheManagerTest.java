package com.github.reactive.client.cache;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CacheManagerTest {

    private CacheManager cacheManager;

    @BeforeEach
    void setUp() {
        cacheManager = new CacheManager(Duration.ofMinutes(5));
    }

    @Test
    void testPutAndGet() {
        String key = "test-key";
        String value = "test-value";

        StepVerifier.create(cacheManager.put(key, value))
                .expectNext(value)
                .verifyComplete();

        StepVerifier.create(cacheManager.get(key, String.class))
                .expectNext(value)
                .verifyComplete();
    }

    @Test
    void testGetNonExistent() {
        StepVerifier.create(cacheManager.get("non-existent", String.class))
                .verifyComplete();
    }

    @Test
    void testEvict() {
        String key = "test-key";
        String value = "test-value";

        cacheManager.put(key, value).block();
        
        StepVerifier.create(cacheManager.evict(key))
                .verifyComplete();

        StepVerifier.create(cacheManager.get(key, String.class))
                .verifyComplete();
    }

    @Test
    void testClear() {
        cacheManager.put("key1", "value1").block();
        cacheManager.put("key2", "value2").block();
        
        assertEquals(2, cacheManager.size());

        StepVerifier.create(cacheManager.clear())
                .verifyComplete();

        assertEquals(0, cacheManager.size());
    }

    @Test
    void testExpiration() throws InterruptedException {
        CacheManager shortLivedCache = new CacheManager(Duration.ofMillis(100));
        String key = "expiring-key";
        String value = "expiring-value";

        shortLivedCache.put(key, value).block();
        
        StepVerifier.create(shortLivedCache.get(key, String.class))
                .expectNext(value)
                .verifyComplete();

        Thread.sleep(150);

        StepVerifier.create(shortLivedCache.get(key, String.class))
                .verifyComplete();
    }

    @Test
    void testPutWithCustomExpiration() {
        String key = "custom-expiration";
        String value = "value";

        StepVerifier.create(cacheManager.put(key, value, Duration.ofMinutes(10)))
                .expectNext(value)
                .verifyComplete();

        StepVerifier.create(cacheManager.get(key, String.class))
                .expectNext(value)
                .verifyComplete();
    }

    @Test
    void testSize() {
        assertEquals(0, cacheManager.size());
        
        cacheManager.put("key1", "value1").block();
        assertEquals(1, cacheManager.size());
        
        cacheManager.put("key2", "value2").block();
        assertEquals(2, cacheManager.size());
        
        cacheManager.evict("key1").block();
        assertEquals(1, cacheManager.size());
    }

    @Test
    void testDifferentTypes() {
        cacheManager.put("string-key", "string-value").block();
        cacheManager.put("int-key", 42).block();
        cacheManager.put("object-key", new TestObject("test")).block();

        StepVerifier.create(cacheManager.get("string-key", String.class))
                .expectNext("string-value")
                .verifyComplete();

        StepVerifier.create(cacheManager.get("int-key", Integer.class))
                .expectNext(42)
                .verifyComplete();

        StepVerifier.create(cacheManager.get("object-key", TestObject.class))
                .expectNextMatches(obj -> obj.getValue().equals("test"))
                .verifyComplete();
    }

    @Test
    void testExpiredEntryRemoval() throws InterruptedException {
        CacheManager shortCache = new CacheManager(Duration.ofMillis(50));
        String key = "expired";
        
        shortCache.put(key, "value").block();
        assertEquals(1, shortCache.size());
        
        Thread.sleep(100);
        
        // Getting expired entry should remove it
        shortCache.get(key, String.class).block();
        assertEquals(0, shortCache.size());
    }

    @Test
    void testGetWithOtherType() {
        cacheManager.put("key", "text").block();
        assertNull(cacheManager.get("key", Integer.class).block());
    }

    @Test
    void testEvictPathRemovesEverythingBelow() {
        List<String> keys =
                List.of("/repos/o/app", "/repos/O/App/issues/1", "/repos/o/app?x=1", "/repos/o/app-2", "/user");
        for (String key : keys) {
            cacheManager.put(key, key).block();
        }

        cacheManager.evictPath("/repos/o/app").block();

        assertEquals(2, cacheManager.size());
        assertNotNull(cacheManager.get("/repos/o/app-2", String.class).block());
        assertNotNull(cacheManager.get("/user", String.class).block());
    }

    @Test
    void testFullCacheDropsEntryClosestToExpiring() {
        CacheManager small = new CacheManager(Duration.ofMinutes(5), 2);
        small.put("soon", 1, Duration.ofMinutes(1)).block();
        small.put("late", 2).block();
        small.put("late", 3).block();
        small.put("new", 4).block();

        assertEquals(2, small.size());
        assertNull(small.get("soon", Integer.class).block());
        assertEquals(3, small.get("late", Integer.class).block());
    }

    @Test
    void testFullCacheDropsExpiredEntriesFirst() {
        CacheManager small = new CacheManager(Duration.ofMinutes(5), 2);
        small.put("expired", 1, Duration.ZERO).block();
        small.put("valid", 2, Duration.ofMinutes(1)).block();
        small.put("new", 3).block();

        assertEquals(2, small.size());
        assertEquals(2, small.get("valid", Integer.class).block());
    }

    static class TestObject {
        private final String value;

        TestObject(String value) {
            this.value = value;
        }

        String getValue() {
            return value;
        }
    }
}
