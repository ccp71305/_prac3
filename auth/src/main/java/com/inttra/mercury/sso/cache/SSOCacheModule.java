package com.inttra.mercury.sso.cache;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.GuavaCacheMetrics;
import com.inttra.mercury.cache.ServiceCache;
import com.inttra.mercury.sso.common.model.IdReferrer;
import com.inttra.mercury.sso.common.model.UrlDetail;
import com.inttra.mercury.sso.common.persistence.UrlDetailDao;
import com.inttra.mercury.sso.oauth.model.OAuthMetadata;
import com.inttra.mercury.sso.oauth.model.OAuthMetadataType;
import com.inttra.mercury.sso.oauth.persistence.OAuthMetadataDao;
import com.inttra.mercury.sso.oauth.services.OAuthMetadataService;
import com.inttra.mercury.sso.saml.model.SAMLMetadata;
import com.inttra.mercury.sso.saml.services.metadata.MetadataService;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
public class SSOCacheModule extends AbstractModule {

    public static final String SSO_URL_MAPPER_CACHE = "SSO_URL_MAPPER_CACHE";
    public static final String OAUTH_REFERRER_HOST_CACHE = "OAUTH_REFERRER_HOST_CACHE";
    public static final String ENTITY_ID_AUTH_PROVIDER_CACHE = "ENTITY_ID_AUTH_PROVIDER_CACHE";
    private final int EXPIRE_DURATION_30 = 30;
    private Environment environment;

    public SSOCacheModule(Environment environment) {
        this.environment = environment;
    }


    /**
     * Configures a {@link Binder} via the exposed methods.
     */
    @Override
    protected void configure() {

    }

    @Provides
    @Named(SSO_URL_MAPPER_CACHE)
    @Singleton
    public ServiceCache<String, List<UrlDetail>> provideUrlMappingDetail(UrlDetailDao urlDetailProvider) {
        CacheLoader<String, Optional<List<UrlDetail>>> urlMappingDetailCacheLoader = new CacheLoader<String, Optional<List<UrlDetail>>>() {
            @Override
            public Optional<List<UrlDetail>> load(String key) throws Exception {
                log.debug("Loading {} with key {}", SSO_URL_MAPPER_CACHE, key);
                return  Optional.ofNullable(urlDetailProvider.getAllUrlMappingDetails());
            }
        };

        ServiceCache<String, List<UrlDetail>> cache = new ServiceCache<>(
                CacheBuilder.newBuilder()
                        .expireAfterWrite(EXPIRE_DURATION_30, TimeUnit.MINUTES)
                        .recordStats()
                        .build(urlMappingDetailCacheLoader),
                SSO_URL_MAPPER_CACHE
        );

        environment.metrics().registerAll(GuavaCacheMetrics.metricsFor(cache));
        return cache;
    }

    @Provides
    @Named(OAUTH_REFERRER_HOST_CACHE)
    @Singleton
    public ServiceCache<String, Set<IdReferrer>> provideReferrerHostCacheOAUTH(OAuthMetadataDao provider) {
        CacheLoader<String, Optional<Set<IdReferrer>>> referrerHostCacheLoader = new CacheLoader<String, Optional<Set<IdReferrer>>>() {
            @Override
            public Optional<Set<IdReferrer>> load(String key) throws Exception {
                log.debug("Loading {} with key {}", OAUTH_REFERRER_HOST_CACHE, key);
                List<OAuthMetadata> oAuthMetadataList = provider.findAll();
                Set<IdReferrer> idReferrerSet = oAuthMetadataList.stream()
                        .filter(metadata -> OAuthMetadataType.PROVIDER.equals(OAuthMetadataType.valueOf(metadata.getMetadataType())))
                        .filter(OAuthMetadata::getActiveFlag)
                        .map(metadata -> IdReferrer.builder()
                                .id(metadata.getId())
                                .referrerHosts(new HashSet<>(metadata.getReferrerHostList()))
                                .build())
                        .collect(Collectors.toSet());
                return  Optional.ofNullable(idReferrerSet);
            }
        };

        ServiceCache<String, Set<IdReferrer>> cache = new ServiceCache<>(
                CacheBuilder.newBuilder()
                        .expireAfterWrite(EXPIRE_DURATION_30, TimeUnit.MINUTES)
                        .recordStats()
                        .build(referrerHostCacheLoader),
                OAUTH_REFERRER_HOST_CACHE
        );

        environment.metrics().registerAll(GuavaCacheMetrics.metricsFor(cache));
        return cache;
    }

    @Provides
    @Named(ENTITY_ID_AUTH_PROVIDER_CACHE)
    @Singleton
    public ServiceCache<String, String> provideEntityAuthProviderNamesMapping(MetadataService metadataService, OAuthMetadataService oAuthMetadataService) {
        CacheLoader<String, Optional<String>> entityAuthProviderCacheLoader = new CacheLoader<String, Optional<String>>() {
            @Override
            public Optional<String> load(String key) throws Exception {
                log.debug("Loading {} with key {}", ENTITY_ID_AUTH_PROVIDER_CACHE, key);

                // check for saml
                SAMLMetadata samlMetadata = metadataService.get(key);
                if(samlMetadata != null) {
                    return Optional.ofNullable(samlMetadata.getIdpProviderName());
                }

                // check for OPENID
                OAuthMetadata oAuthMetadata = oAuthMetadataService.get(key, OAuthMetadataType.PROVIDER.name());
                if(oAuthMetadata != null) {
                    return Optional.ofNullable(oAuthMetadata.getAuthenticationProviderName());
                }

                return Optional.empty();
            }
        };

        ServiceCache<String, String> cache = new ServiceCache<>(
                CacheBuilder.newBuilder()
                        .expireAfterWrite(EXPIRE_DURATION_30, TimeUnit.MINUTES)
                        .recordStats()
                        .build(entityAuthProviderCacheLoader),
                ENTITY_ID_AUTH_PROVIDER_CACHE
        );

        environment.metrics().registerAll(GuavaCacheMetrics.metricsFor(cache));
        return cache;
    }
}
