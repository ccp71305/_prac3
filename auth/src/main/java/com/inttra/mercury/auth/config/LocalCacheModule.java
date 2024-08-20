package com.inttra.mercury.auth.config;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.GuavaCacheMetrics;
import com.inttra.mercury.cache.ServiceCache;
import com.inttra.mercury.sso.saml.model.EntityReferrer;
import com.inttra.mercury.sso.saml.services.metadata.ReferrerHostProvider;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
public class LocalCacheModule extends AbstractModule {

    public static final String REFERRER_HOSTS_CACHE = "REFERRER_HOSTS_CACHE";
    private final int EXPIRE_DURATION_30 = 30;
    private Environment environment;

    public LocalCacheModule(Environment environment) {
        this.environment = environment;
    }

    /**
     * Configures a {@link Binder} via the exposed methods.
     */
    @Override
    protected void configure() {

    }

    @Provides
    @Named(REFERRER_HOSTS_CACHE)
    @Singleton
    public ServiceCache<String, Set<EntityReferrer>> provideReferrerHostCache(ReferrerHostProvider provider) {
        CacheLoader<String, Optional<Set<EntityReferrer>>> referrerHostCacheLoader = new CacheLoader<String, Optional<Set<EntityReferrer>>>() {
            @Override
            public Optional<Set<EntityReferrer>> load(String key) throws Exception {
                log.debug("Loading {} with key {}", REFERRER_HOSTS_CACHE, key);
                return  Optional.ofNullable(provider.getAllEntityReferrers());
            }
        };

        ServiceCache<String, Set<EntityReferrer>> cache = new ServiceCache<>(
                CacheBuilder.newBuilder()
                        .expireAfterWrite(EXPIRE_DURATION_30, TimeUnit.MINUTES)
                        .recordStats()
                        .build(referrerHostCacheLoader),
                REFERRER_HOSTS_CACHE
        );

        environment.metrics().registerAll(GuavaCacheMetrics.metricsFor(cache));
        return cache;
    }
}
