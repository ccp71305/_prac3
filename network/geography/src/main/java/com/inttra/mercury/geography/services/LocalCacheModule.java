package com.inttra.mercury.geography.services;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.geography.config.CustomLocationCacheConfig;
import com.inttra.mercury.geography.config.GuavaCacheMetrics;
import com.inttra.mercury.geography.model.CustomLocation;
import com.mysql.cj.util.StringUtils;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
public class LocalCacheModule  extends AbstractModule {
  public static final String PARTNER_CUSTOM_LOCATION_CACHE = "PARTNER_CUSTOM_LOCATION_CACHE";
  public static int EXPIRE_DURATION_DEFAULT = 30;
  public static int INITIAL_CAPACITY_DEFAULT = 1000;
  public static long MAX_SIZE_DEFAULT = 5000;
  public static String DEFAULT_CACHE_ACCESS_STRATEGY = "expireAfterWrite";
  private Environment environment;
  private CustomLocationCacheConfig config;
  
  
  public LocalCacheModule(CustomLocationCacheConfig config, Environment environment){
    this.environment = environment;
    this.config = config;
  }
  
  @Provides
  @Named(PARTNER_CUSTOM_LOCATION_CACHE)
  @Singleton
  public ServiceCache<PartnerCustomLocationCacheKey, List<CustomLocation>> provideCustomLocationCache(PartnerCustomLocationLoader loader){
    CacheLoader<PartnerCustomLocationCacheKey, Optional<List<CustomLocation>>> cacheLoader = new CacheLoader<PartnerCustomLocationCacheKey, Optional<List<CustomLocation>>>() {
      @Override
      public Optional<List<CustomLocation>> load(final PartnerCustomLocationCacheKey key) throws Exception {
        log.debug("Loading {} with key {}", PARTNER_CUSTOM_LOCATION_CACHE, key);
        return loader.getCustomLocations(key.getCompanyKey());
      }
    };
    
    ServiceCache<PartnerCustomLocationCacheKey, List<CustomLocation>> cache = new ServiceCache<>(
        buildCache(cacheLoader),
        PARTNER_CUSTOM_LOCATION_CACHE
    );
    environment.metrics().registerAll(GuavaCacheMetrics.metricsFor(cache));
    return cache;
  }
  

  private LoadingCache<PartnerCustomLocationCacheKey, Optional<List<CustomLocation>>> buildCache(CacheLoader<PartnerCustomLocationCacheKey, Optional<List<CustomLocation>>> cacheLoader){
    int expireDuration = config.getCacheExpiration() !=0? config.getCacheExpiration():EXPIRE_DURATION_DEFAULT;
    int initialCapacity = config.getInitialCapacity() !=0? config.getInitialCapacity():INITIAL_CAPACITY_DEFAULT;
    long maxSize = config.getMaxSize() !=0? config.getMaxSize():MAX_SIZE_DEFAULT;
    
    LoadingCache<PartnerCustomLocationCacheKey, Optional<List<CustomLocation>>> cache = null;
    String strategy = validateInputCacheStrategy();
    log.debug("Cache StrategyUsed: " + strategy);
    
    if("expireAfterWrite".equalsIgnoreCase(strategy)){
      cache = CacheBuilder.newBuilder()
          .expireAfterWrite(expireDuration, TimeUnit.MINUTES)
          .initialCapacity(initialCapacity)
          .maximumSize(maxSize)
          .recordStats()
          .build(cacheLoader);
    }else{
      cache = CacheBuilder.newBuilder()
          .expireAfterAccess(expireDuration, TimeUnit.MINUTES)
          .initialCapacity(initialCapacity)
          .maximumSize(maxSize)
          .recordStats()
          .build(cacheLoader);
    }
    return cache;
  }
  
  private String validateInputCacheStrategy(){
    String strategy = null;
    if(!StringUtils.isNullOrEmpty(config.getCacheStrategy())){
      strategy = config.getCacheStrategy();
      if(!strategy.equalsIgnoreCase("expireAfterAccess") &&
          !strategy.equalsIgnoreCase("expireAfterWrite")){
        log.info("Invalid strategy, switching to default 'expireAfterAccess");
        strategy = DEFAULT_CACHE_ACCESS_STRATEGY;
      }
    }
    return strategy;
  }
  @Override
  protected void configure() {
  
  }
}
