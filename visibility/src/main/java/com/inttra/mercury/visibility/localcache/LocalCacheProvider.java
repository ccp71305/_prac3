package com.inttra.mercury.visibility.localcache;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import lombok.extern.slf4j.Slf4j;
import org.aopalliance.intercept.MethodInvocation;

import javax.inject.Singleton;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
@Singleton
class LocalCacheProvider {

    /**
     * Caches group -> key will be cache name and value will be the corresponding ServiceCache
     * For each cache -> key will be the parameters of the annotated method, value will be the network service result
     *
     * for example
     *
     * @WithLocalCache(...)
     * public Optional getNetworkData(A, B, C) {}
     *
     * The key will be List contains A,B,C. Value will be Optional
     */
    private Map<String, ServiceCache<List<Object>, Object>> caches = new HashMap<>();

    public Object getValue(String cacheName, List<Object> key, Class returnType) {
        // TODO: get value from cache
        return null;
    }

    public void addNewCacheIfNotExists(WithLocalCache annotation) {
        String cacheName = annotation.cacheName();
        if (getCache(cacheName) == null) {
            synchronized (this.caches) {
                if (getCache(cacheName) == null) {
                    addNewCache(cacheName, annotation.maximumSize(), annotation.expireAfterWriteInMinutes());
                }
            }
        }
    }

    private void addNewCache(String cacheName, int maximumSize, int expireAfterWriteInMinutes) {
        log.info("Initializing local cache with name {}, maximumSize {}, minutesOfExpireAfterWrite {}", cacheName, maximumSize, expireAfterWriteInMinutes);
        CacheLoader<List<Object>, Optional<Object>> cacheLoader = new CacheLoader<>() {
            @Override
            public Optional<Object> load(List<Object> keyWrapper) {
                // TODO: fetch data from network service
                return Optional.empty();
            }
        };
        LoadingCache<List<Object>, Optional<Object>> loadingCache = CacheBuilder.newBuilder()
                .recordStats()
                .expireAfterWrite(expireAfterWriteInMinutes, TimeUnit.MINUTES)
                .maximumSize(maximumSize)
                .softValues()
                .build(cacheLoader);
        ServiceCache<List<Object>, Object> cache = new ServiceCache<>(loadingCache, cacheName);
        caches.put(cacheName, cache);
    }

    private ServiceCache<List<Object>, Object> getCache(String cacheName) {
        return caches.get(cacheName);
    }
}
