package com.iyzipay.gateway.resilience;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class FallbackCache {

    private static class CacheEntry {
        final Object value;
        final long timestamp;

        CacheEntry(Object value, long timestamp) {
            this.value = value;
            this.timestamp = timestamp;
        }

        boolean isExpired(long ttlMs) {
            return System.currentTimeMillis() - timestamp > ttlMs;
        }
    }

    private final Map<String, CacheEntry> cache = new ConcurrentHashMap<String, CacheEntry>();

    private static class Holder {
        private static final FallbackCache INSTANCE = new FallbackCache();
    }

    public static FallbackCache getInstance() {
        return Holder.INSTANCE;
    }

    private FallbackCache() {
    }

    public void put(String key, Object value) {
        cache.put(key, new CacheEntry(value, System.currentTimeMillis()));
    }

    public Object get(String key, long ttlMs) {
        CacheEntry entry = cache.get(key);
        if (entry == null) {
            return null;
        }
        if (entry.isExpired(ttlMs)) {
            cache.remove(key);
            return null;
        }
        return entry.value;
    }

    public void invalidate(String key) {
        cache.remove(key);
    }

    public void clear() {
        cache.clear();
    }

    public int size() {
        return cache.size();
    }
}
