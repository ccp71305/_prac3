package com.inttra.mercury.booking.config;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.networkservices.participantaddon.ParticipantAddOnCacheKey;
import com.inttra.mercury.booking.networkservices.participantaddon.ParticipantAddOnServiceImpl;
import com.inttra.mercury.booking.networkservices.participantaddon.model.ParticipantAddOn;
import com.inttra.mercury.booking.networkservices.subscription.model.Subscription;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsServiceImpl;
import com.inttra.mercury.booking.dgs.service.DGSServiceImpl;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.DGSDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.networkservices.ServiceCache;
import com.inttra.mercury.booking.networkservices.alias.ParticipantAliasCacheKey;
import com.inttra.mercury.booking.networkservices.alias.ParticipantsAliasServiceImp;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.geography.CountryCacheKey;
import com.inttra.mercury.booking.networkservices.geography.PartnerCustomLocationCacheKey;
import com.inttra.mercury.booking.networkservices.geography.GeographyCacheKey;
import com.inttra.mercury.booking.networkservices.geography.GeographyServiceImpl;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.participant.model.ParticipantHierarchy;
import com.inttra.mercury.booking.networkservices.referencedata.ContainerTypeCategoryCacheKey;
import com.inttra.mercury.booking.networkservices.referencedata.PackageTypeCacheKey;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataServiceImpl;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.booking.networkservices.subscription.SubscriptionServiceImpl;
import com.inttra.mercury.booking.networkservices.userservice.UserServiceImpl;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Named;
import org.apache.lucene.document.IntRange;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
public class LocalCacheModule extends AbstractModule {

    public static final String COUNTRY_CACHE = "COUNTRY_CACHE";
    public static final String GEOGRAPHY_CACHE = "GEOGRAPHY_CACHE";
    public static final String PARTICIPANT_CACHE = "PARTICIPANT_CACHE";
    public static final String CONTAINER_TYPE_CACHE = "CONTAINER_TYPE_CACHE";
    public static final String CONTAINER_TYPE_BY_CATEGORY_CACHE = "CONTAINER_TYPE_BY_CATEGORY_CACHE";
    public static final String PACKAGE_TYPE_CACHE = "PACKAGE_TYPE_CACHE";
    public static final String ALIAS_CACHE = "ALIAS_CACHE";
    public static final String MULTIPLE_ALIAS_CACHE = "MULTIPLE_ALIAS_CACHE";
    public static final String PARTICIPANT_CHILDREN_CACHE = "PARTICIPANT_CHILDREN_CACHE";
    public static final String PARTNER_CUSTOM_LOCATION_CACHE = "PARTNER_CUSTOM_LOCATION_CACHE";
    public static final String SUBSCRIPTION_CACHE = "SUBSCRIPTION_CACHE";
    public static final String EDIID_SUBSCRIPTION_CACHE = "EDIID_SUBSCRIPTION_CACHE";
    public static final String OV_CACHE = "OV_CACHE";
    public static final String USER_CACHE = "USER_CACHE";
    public static final String DGS_DETAILS_CACHE = "DGS_DETAILS_CACHE";
    public static final String DGS_SEARCH_CACHE = "DGS_SEARCH_CACHE";
    public static final String PARTICIPANT_ADDON_CACHE = "PARTICIPANT_ADDON_CACHE";
    private final int EXPIRE_DURATION_30 = 30;
    private final int EXPIRE_DURATION_DAY = 1440;

    private Environment environment;

     public LocalCacheModule(Environment environment) {
        this.environment = environment;
    }

    @Provides
    @Named(GEOGRAPHY_CACHE)
    @Singleton
    public ServiceCache<GeographyCacheKey, Geography> provideGeographyCache(GeographyServiceImpl geographyService) {
        CacheLoader<GeographyCacheKey, Optional<Geography>> geographyCacheLoader = new CacheLoader<GeographyCacheKey, Optional<Geography>>() {
            @Override
            public Optional<Geography> load(final GeographyCacheKey key) throws Exception {
                log.debug("Loading {} with key {}", GEOGRAPHY_CACHE, key);
                if (LocationIdentifierType.UNLOC == key.getIdentifierType()) {
                    return geographyService.getByLocationCode(key.getIdentifierValue());
                } else if (LocationIdentifierType.PartnerAlias == key.getIdentifierType()) {
                    return geographyService.getByAlias(key.getIdentifierValue(), key.getOwnerId());
                } else {
                    return geographyService.getGeographyById(key.getGeographyId());
                }
            }
        };

        ServiceCache<GeographyCacheKey, Geography> cache = new ServiceCache<>(
            CacheBuilder.newBuilder()
                .expireAfterWrite(EXPIRE_DURATION_30, TimeUnit.MINUTES)
                .recordStats()
                .build(geographyCacheLoader),
            GEOGRAPHY_CACHE
        );

        environment.metrics().registerAll(GuavaCacheMetrics.metricsFor(cache));

        return cache;
    }

    @Provides
    @Named(COUNTRY_CACHE)
    @Singleton
    public ServiceCache<CountryCacheKey, Country> provideCountryCache(GeographyServiceImpl geographyService) {
        CacheLoader<CountryCacheKey, Optional<Country>> countryCacheLoader = new CacheLoader<CountryCacheKey, Optional<Country>>() {
            @Override
            public Optional<Country> load(final CountryCacheKey key) throws Exception {
                // By Code or By Id
                log.debug("Loading {} with key {}", COUNTRY_CACHE, key);
                if (key.getCountryCodeType() != null) {
                    return geographyService.getCountryByISOCode(key.getCountryCodeValue());
                } else if (key.getCountryName() != null) {
                    return geographyService.getCountryByName(key.getCountryName());
                } else {
                    return geographyService.getCountryById(key.getCountryId());
                }
            }
        };

        ServiceCache<CountryCacheKey, Country> cache = new ServiceCache<>(
            CacheBuilder.newBuilder()
                .expireAfterWrite(EXPIRE_DURATION_DAY, TimeUnit.MINUTES)
                .recordStats()
                .build(countryCacheLoader),
            COUNTRY_CACHE
        );

        environment.metrics().registerAll(GuavaCacheMetrics.metricsFor(cache));

        return cache;
    }

    @Provides
    @Named(PARTICIPANT_CACHE)
    @Singleton
    public ServiceCache<String, NetworkParticipant> provideCompanyIdToParticipantCache(NetworkParticipantServiceImpl networkParticipantService) {
        CacheLoader<String, Optional<NetworkParticipant>> cacheLoader = new CacheLoader<String, Optional<NetworkParticipant>>() {
            @Override
            public Optional<NetworkParticipant> load(final String inttraCompanyId) throws Exception {
                log.debug("Loading {} with key {}", PARTICIPANT_CACHE, inttraCompanyId);
                return networkParticipantService.getByInttraCompanyId(inttraCompanyId);
            }
        };

        ServiceCache<String, NetworkParticipant> cache = new ServiceCache<>(
            CacheBuilder.newBuilder()
                .expireAfterWrite(EXPIRE_DURATION_30, TimeUnit.MINUTES)
                .recordStats()
                .build(cacheLoader),
            PARTICIPANT_CACHE);

        environment.metrics().registerAll(GuavaCacheMetrics.metricsFor(cache));

        return cache;
    }

    @Provides
    @Named(PACKAGE_TYPE_CACHE)
    @Singleton
    public ServiceCache<PackageTypeCacheKey, PackageType> providePackageTypeCache(ReferenceDataServiceImpl referenceDataService) {
        CacheLoader<PackageTypeCacheKey, Optional<PackageType>> cacheLoader = new CacheLoader<PackageTypeCacheKey, Optional<PackageType>>() {
            @Override
            public Optional<PackageType> load(final PackageTypeCacheKey key) throws Exception {
                log.debug("Loading {} with key {}", PACKAGE_TYPE_CACHE, key);
                if (PackageTypeCodeType.IMO != key.getPackageTypeCodeType()) {
                    return referenceDataService.getPackageType(key.getPackageTypeCodeType(), key.getPackageTypeCodeValue());
                } else {
                    return referenceDataService.getDangerousPackageType(key.getPackageTypeCodeType(), key.getPackageTypeCodeValue());
                }
            }
        };

        ServiceCache<PackageTypeCacheKey, PackageType> cache = new ServiceCache<>(
            CacheBuilder.newBuilder()
                .expireAfterWrite(EXPIRE_DURATION_30, TimeUnit.MINUTES)
                .recordStats()
                .build(cacheLoader),
            PACKAGE_TYPE_CACHE);

        environment.metrics().registerAll(GuavaCacheMetrics.metricsFor(cache));

        return cache;
    }

    @Provides
    @Named(CONTAINER_TYPE_CACHE)
    @Singleton
    public ServiceCache<String, ContainerType> provideContainerTypeCache(ReferenceDataServiceImpl referenceDataService) {
        CacheLoader<String, Optional<ContainerType>> cacheLoader = new CacheLoader<String, Optional<ContainerType>>() {
            @Override
            public Optional<ContainerType> load(final String key) throws Exception {
                log.debug("Loading {} with key {}", CONTAINER_TYPE_CACHE, key);
                return referenceDataService.getContainerGroupType(key);
            }
        };

        ServiceCache<String, ContainerType> cache = new ServiceCache<>(
            CacheBuilder.newBuilder()
                .expireAfterWrite(EXPIRE_DURATION_30, TimeUnit.MINUTES)
                .recordStats()
                .build(cacheLoader),
            CONTAINER_TYPE_CACHE);

        environment.metrics().registerAll(GuavaCacheMetrics.metricsFor(cache));

        return cache;
    }

    @Provides
    @Named(CONTAINER_TYPE_BY_CATEGORY_CACHE)
    @Singleton
    public ServiceCache<ContainerTypeCategoryCacheKey, List<ContainerType>> provideContainerTypeByCategoryCache(ReferenceDataServiceImpl referenceDataService) {
        CacheLoader<ContainerTypeCategoryCacheKey, Optional<List<ContainerType>>> cacheLoader = new CacheLoader<ContainerTypeCategoryCacheKey, Optional<List<ContainerType>>>() {
            @Override
            public Optional<List<ContainerType>> load(final ContainerTypeCategoryCacheKey key) throws Exception {
                log.debug("Loading {} with key {}", CONTAINER_TYPE_BY_CATEGORY_CACHE, key);
                List<ContainerType> value = referenceDataService.getContainersByTypeCategory(key.getTypeCategories());
                return value == null || value.isEmpty() ? Optional.empty() : Optional.of(value);
            }
        };

        ServiceCache<ContainerTypeCategoryCacheKey, List<ContainerType>> cache = new ServiceCache<>(
            CacheBuilder.newBuilder()
                .expireAfterWrite(EXPIRE_DURATION_30, TimeUnit.MINUTES)
                .recordStats()
                .build(cacheLoader),
            CONTAINER_TYPE_BY_CATEGORY_CACHE);

        environment.metrics().registerAll(GuavaCacheMetrics.metricsFor(cache));

        return cache;
    }

    @Provides
    @Named(ALIAS_CACHE)
    @Singleton
    public ServiceCache<ParticipantAliasCacheKey, Alias> provideParticipantAliasCache(ParticipantsAliasServiceImp participantsAliasService) {
        CacheLoader<ParticipantAliasCacheKey, Optional<Alias>> cacheLoader = new CacheLoader<ParticipantAliasCacheKey, Optional<Alias>>() {
            @Override
            public Optional<Alias> load(final ParticipantAliasCacheKey key) throws Exception {
                log.debug("Loading {} with key {}", ALIAS_CACHE, key);
                if (key.getParticipantId() != null && key.getOwnerId() != null) {
                    return participantsAliasService.getByParticipantId(key.getParticipantId(), key.getOwnerId());
                }
                return Optional.empty();
            }
        };

        ServiceCache<ParticipantAliasCacheKey, Alias> cache = new ServiceCache<>(
            CacheBuilder.newBuilder()
                .expireAfterWrite(EXPIRE_DURATION_30, TimeUnit.MINUTES)
                .recordStats()
                .build(cacheLoader),
            ALIAS_CACHE);

        environment.metrics().registerAll(GuavaCacheMetrics.metricsFor(cache));

        return cache;
    }


    @Provides
    @Named(MULTIPLE_ALIAS_CACHE)
    @Singleton
    public ServiceCache<ParticipantAliasCacheKey, List<Alias>> provideParticipantMultipleAliasCache(ParticipantsAliasServiceImp participantsAliasService) {
        CacheLoader<ParticipantAliasCacheKey, Optional<List<Alias>>> cacheLoader = new CacheLoader<ParticipantAliasCacheKey, Optional<List<Alias>>>() {
            @Override
            public Optional<List<Alias>> load(final ParticipantAliasCacheKey key) throws Exception {
                log.debug("Loading {} with key {}", MULTIPLE_ALIAS_CACHE, key);
                if (key.getAliasName() != null && key.getOwnerId() != null){
                    return participantsAliasService.getByAliasName(key.getAliasName(), key.getOwnerId());
                }
                return Optional.empty();
            }
        };

        ServiceCache<ParticipantAliasCacheKey, List<Alias>> cache = new ServiceCache<>(
                CacheBuilder.newBuilder()
                        .expireAfterWrite(EXPIRE_DURATION_30, TimeUnit.MINUTES)
                        .recordStats()
                        .build(cacheLoader),
                MULTIPLE_ALIAS_CACHE);

        environment.metrics().registerAll(GuavaCacheMetrics.metricsFor(cache));

        return cache;
    }


    @Provides
    @Named(PARTICIPANT_CHILDREN_CACHE)
    @Singleton
    public ServiceCache<String, List<ParticipantHierarchy>> provideCompanyIdToChildrenCache(NetworkParticipantServiceImpl networkParticipantService) {
        CacheLoader<String, Optional<List<ParticipantHierarchy>>> cacheLoader = new CacheLoader<String, Optional<List<ParticipantHierarchy>>>() {
            @Override
            public Optional<List<ParticipantHierarchy>> load(final String inttraCompanyId) throws Exception {
                log.debug("Loading {} with key {}", PARTICIPANT_CHILDREN_CACHE, inttraCompanyId);
                return networkParticipantService.getAllChildren(inttraCompanyId);
            }
        };

        ServiceCache<String, List<ParticipantHierarchy>> cache = new ServiceCache<>(
                CacheBuilder.newBuilder()
                        .expireAfterWrite(EXPIRE_DURATION_30, TimeUnit.MINUTES)
                        .recordStats()
                        .build(cacheLoader),
                PARTICIPANT_CHILDREN_CACHE);

        environment.metrics().registerAll(GuavaCacheMetrics.metricsFor(cache));

        return cache;
    }

    @Provides
    @Named(PARTNER_CUSTOM_LOCATION_CACHE)
    @Singleton
    public ServiceCache<PartnerCustomLocationCacheKey, Geography> provideCustomGeographyCache(GeographyServiceImpl geographyService) {
        CacheLoader<PartnerCustomLocationCacheKey, Optional<Geography>> geographyCacheLoader = new CacheLoader<PartnerCustomLocationCacheKey, Optional<Geography>>() {
            @Override
            public Optional<Geography> load(final PartnerCustomLocationCacheKey key) throws Exception {
                log.debug("Loading {} with key {}", PARTNER_CUSTOM_LOCATION_CACHE, key);
                return geographyService.getPartnerCustomGeography(key.getInttraCompanyId(), key.getUnlocCode());
            }
        };

        ServiceCache<PartnerCustomLocationCacheKey, Geography> cache = new ServiceCache<>(
                CacheBuilder.newBuilder()
                        .expireAfterWrite(EXPIRE_DURATION_30, TimeUnit.MINUTES)
                        .recordStats()
                        .build(geographyCacheLoader),
                PARTNER_CUSTOM_LOCATION_CACHE
        );

        environment.metrics().registerAll(GuavaCacheMetrics.metricsFor(cache));

        return cache;
    }

    @Provides
    @Named(SUBSCRIPTION_CACHE)
    @Singleton
    public ServiceCache<String, List<Subscription>> provideCompanyIdToSubscriptionCache(SubscriptionServiceImpl subscriptionService) {
        CacheLoader<String, Optional<List<Subscription>>> cacheLoader = new CacheLoader<String, Optional<List<Subscription>>>() {
            @Override
            public Optional<List<Subscription>> load(final String inttraCompanyId) {
                log.debug("Loading {} with key {}", SUBSCRIPTION_CACHE, inttraCompanyId);
                return Optional.of(subscriptionService.getSubscriptions(Integer.parseInt(inttraCompanyId)));
            }
        };

        ServiceCache<String, List<Subscription>> cache = new ServiceCache<>(
                CacheBuilder.newBuilder()
                        .expireAfterWrite(EXPIRE_DURATION_30, TimeUnit.MINUTES)
                        .recordStats()
                        .build(cacheLoader),
                SUBSCRIPTION_CACHE);

        environment.metrics().registerAll(GuavaCacheMetrics.metricsFor(cache));

        return cache;
    }

    @Provides
    @Named(EDIID_SUBSCRIPTION_CACHE)
    @Singleton
    public ServiceCache<String, List<Subscription>> provideEdiIdToSubscriptionCache(SubscriptionServiceImpl subscriptionService) {
        CacheLoader<String, Optional<List<Subscription>>> cacheLoader = new CacheLoader<String, Optional<List<Subscription>>>() {
            @Override
            public Optional<List<Subscription>> load(final String ediId) {
                log.debug("Loading {} with key {}", EDIID_SUBSCRIPTION_CACHE, ediId);
                return Optional.of(subscriptionService.getSubscriptionsByEdiId(ediId));
            }
        };

        ServiceCache<String, List<Subscription>> cache = new ServiceCache<>(
                CacheBuilder.newBuilder()
                        .expireAfterWrite(EXPIRE_DURATION_30, TimeUnit.MINUTES)
                        .recordStats()
                        .build(cacheLoader),
                EDIID_SUBSCRIPTION_CACHE);

        environment.metrics().registerAll(GuavaCacheMetrics.metricsFor(cache));

        return cache;
    }
    
    @Provides
    @Named(OV_CACHE)
    @Singleton
    public ServiceCache<String, List<OptionalValidation>> provideOVCache(OptionalValidationsServiceImpl ovservice) {
        CacheLoader<String, Optional<List<OptionalValidation>>> cacheLoader = new CacheLoader<String, Optional<List<OptionalValidation>>>() {
            @Override
            public Optional<List<OptionalValidation>> load(final String companyId) {
                log.debug("Loading {} with key {}", OV_CACHE, companyId);
                return Optional.of(ovservice.getOptionalValidations(companyId));                
            }
        };
        
        ServiceCache<String, List<OptionalValidation>> cache = new ServiceCache<>(
            CacheBuilder.newBuilder()
                .expireAfterWrite(EXPIRE_DURATION_30, TimeUnit.MINUTES)
                .recordStats()
                .build(cacheLoader),
            OV_CACHE);
        
        environment.metrics().registerAll(GuavaCacheMetrics.metricsFor(cache));
        
        return cache;
    }

    @Provides
    @Named(USER_CACHE)
    @Singleton
    public ServiceCache<String, User> provideUserCache(UserServiceImpl userService) {
        CacheLoader<String, Optional<User>> cacheLoader = new CacheLoader<String, Optional<User>>() {
            @Override
            public Optional<User> load(final String userId) {
                log.debug("Loading {} with key {}", USER_CACHE , userId);
                User user = userService.getUserById(userId);
                if (user == null) {
                    return Optional.empty();
                }
                return Optional.of(user);
            }
        };

        ServiceCache<String, User> userCache = new ServiceCache<>(
                CacheBuilder.newBuilder()
                        .expireAfterWrite(EXPIRE_DURATION_30, TimeUnit.MINUTES)
                        .recordStats()
                        .build(cacheLoader),
                USER_CACHE);

        environment.metrics().registerAll(GuavaCacheMetrics.metricsFor(userCache));

        return userCache;
    }

    @Provides
    @Named(DGS_DETAILS_CACHE)
    @Singleton
    public ServiceCache<String, DGSDetails> provideDGSCache(DGSServiceImpl dgsService) {
        CacheLoader<String, Optional<DGSDetails>> cacheLoader = new CacheLoader<String, Optional<DGSDetails>>() {
            @Override
            public Optional<DGSDetails> load(final String key) {
                log.debug("Loading {} with key {}", DGS_DETAILS_CACHE, key);
                String[] tokens = key.split("-");
                DGSDetails dgsDetails = null;
                if (tokens != null && tokens.length >1) {
                     dgsDetails = dgsService.getDGSDetailsByUndgNumberAndVariant(tokens[0], tokens[1]);
                } else if (tokens != null && tokens.length >0) {
                    dgsDetails = dgsService.getDGSDetailsByUndgNumberAndVariant(tokens[0], null);
                }
                if (dgsDetails == null) {
                    return Optional.empty();
                }
                return Optional.of(dgsDetails);
            }
        };

        ServiceCache<String, DGSDetails> dgsCache = new ServiceCache<>(
                CacheBuilder.newBuilder()
                        .expireAfterWrite(EXPIRE_DURATION_DAY, TimeUnit.MINUTES)
                        .recordStats()
                        .build(cacheLoader),
                DGS_DETAILS_CACHE);

        environment.metrics().registerAll(GuavaCacheMetrics.metricsFor(dgsCache));

        return dgsCache;
    }

    @Provides
    @Named(DGS_SEARCH_CACHE)
    @Singleton
    public ServiceCache<String, List<DGSDetails>> provideDGSSearchCache(DGSServiceImpl dgsService) {
        CacheLoader<String, Optional<List<DGSDetails>>> cacheLoader = new CacheLoader<String, Optional<List<DGSDetails>>>() {
            @Override
            public Optional<List<DGSDetails>> load(final String undgNumber) {
                log.debug("Loading {} with key {}", DGS_SEARCH_CACHE, undgNumber);
                return Optional.of(dgsService.searchDGS(undgNumber));
            }
        };

        ServiceCache<String, List<DGSDetails>> cache = new ServiceCache<>(
                CacheBuilder.newBuilder()
                        .expireAfterWrite(EXPIRE_DURATION_DAY, TimeUnit.MINUTES)
                        .recordStats()
                        .build(cacheLoader),
                DGS_SEARCH_CACHE);

        environment.metrics().registerAll(GuavaCacheMetrics.metricsFor(cache));

        return cache;

    }    

    @Override
    protected void configure() {

    }

    @Provides
    @Named(PARTICIPANT_ADDON_CACHE)
    @Singleton
    public ServiceCache<ParticipantAddOnCacheKey, List<ParticipantAddOn>> provideCompanyIdToAddOnCache(ParticipantAddOnServiceImpl participantAddOnService) {
        CacheLoader<ParticipantAddOnCacheKey, Optional<List<ParticipantAddOn>>> cacheLoader = new CacheLoader<ParticipantAddOnCacheKey, Optional<List<ParticipantAddOn>>>() {
            @Override
            public Optional<List<ParticipantAddOn>> load(ParticipantAddOnCacheKey key) {
                log.debug("Loading {} with keys {} , {}", PARTICIPANT_ADDON_CACHE, key.getInttraCompanyId(), key.getAddOnType());
                return Optional.of(participantAddOnService.getParticipantAddOn(Integer.parseInt(key.getInttraCompanyId()), key.getAddOnType()));
            }
        };

        ServiceCache<ParticipantAddOnCacheKey, List<ParticipantAddOn>> cache = new ServiceCache<>(
                CacheBuilder.newBuilder()
                        .expireAfterWrite(EXPIRE_DURATION_30, TimeUnit.MINUTES)
                        .recordStats()
                        .build(cacheLoader),
                PARTICIPANT_ADDON_CACHE);

        environment.metrics().registerAll(GuavaCacheMetrics.metricsFor(cache));

        return cache;
    }

}
