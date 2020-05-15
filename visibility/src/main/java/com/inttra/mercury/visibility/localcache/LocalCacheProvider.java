package com.inttra.mercury.visibility.localcache;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import lombok.extern.slf4j.Slf4j;
import org.aopalliance.intercept.MethodInvocation;

import javax.inject.Singleton;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
@Singleton
class LocalCacheProvider {

    /**
     * Caches group -> key will be cache name and value will be the corresponding ServiceCache.<br/><br/>
     *
     * For each cache -> key will be the parameters of the annotated method, value will be the network service result<br/><br/>
     *
     * For example:<br/>
     * <blockquote><pre>
     * &#064;WithLocalCache(...)
     * public Optional getNetworkData(A, B, C) {
     * }
     * </pre></blockquote>
     *
     * The key will be List contains A,B,C. Value will be Optional.
     */
    private final Map<String, ServiceCache<MethodInvocationKeyWrapper, Object>> caches = new HashMap<>();

    public Object getValue(String cacheName, MethodInvocationKeyWrapper keyWrapper) {
        Optional<Object> result = getCache(cacheName).getValue(keyWrapper);
        return result.orElse(null);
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
        CacheLoader<MethodInvocationKeyWrapper, Optional<Object>> cacheLoader = new CacheLoader<>() {
            @Override
            public Optional<Object> load(MethodInvocationKeyWrapper keyWrapper) {
                return fetchDataFromNetworkService(keyWrapper);
            }
        };
        LoadingCache<MethodInvocationKeyWrapper, Optional<Object>> loadingCache = CacheBuilder.newBuilder()
                .recordStats()
                .expireAfterWrite(expireAfterWriteInMinutes, TimeUnit.MINUTES)
                .maximumSize(maximumSize)
                .softValues()
                .build(cacheLoader);
        ServiceCache<MethodInvocationKeyWrapper, Object> cache = new ServiceCache<>(loadingCache, cacheName);
        caches.put(cacheName, cache);
    }

    private Optional<Object> fetchDataFromNetworkService(MethodInvocationKeyWrapper keyWrapper) {
        try {
            String methodName = keyWrapper.getInterceptorMethodInvocation().getMethod().getName();
            log.info("Fetch data from network service {} with param {}", methodName, keyWrapper.getCacheKey());
            MethodInvocation methodInvocation = keyWrapper.getInterceptorMethodInvocation();
            keyWrapper.dereferenceMethodInvocation();
            Object result = methodInvocation.proceed();
            return Optional.ofNullable(result);
        } catch (Throwable t) {
            throw new RuntimeException(t);
        }
    }

    private ServiceCache<MethodInvocationKeyWrapper, Object> getCache(String cacheName) {
        return caches.get(cacheName);
    }

    public int getNumberOfCaches() {
        return caches.size();
    }

    public long getNumberOfRecordInCache(String cacheName) {
        return getCache(cacheName).size();
    }
}
