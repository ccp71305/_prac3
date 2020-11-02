package com.inttra.mercury.geography.services;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.geography.model.CustomLocation;
import com.mysql.cj.util.StringUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Singleton
public class PartnerCustomLocationCacheImpl {
    private static final String INTTRA_COMPANY_ID = "1000";
    private static final String CACHE_KEY_SEPERATOR = "_";
    private final ServiceCache<PartnerCustomLocationCacheKey, List<CustomLocation>> partnerCustomLocationCache;
    
    @Inject
    public PartnerCustomLocationCacheImpl(
        @Named(LocalCacheModule.PARTNER_CUSTOM_LOCATION_CACHE) ServiceCache<PartnerCustomLocationCacheKey, List<CustomLocation>> partnerCustomLocationCache) {
        this.partnerCustomLocationCache = partnerCustomLocationCache;
    }
    
    public List<CustomLocation> getCustomLocations(String carrierId, String bookerId) {
        
        // Always return custom locations for INTTRA COMPANY
        Optional<List<CustomLocation>> inttraOwnedCustomLocations = partnerCustomLocationCache.getValue(PartnerCustomLocationCacheKey.builder()
            .companyKey(INTTRA_COMPANY_ID).build());
        
        log.debug("Number of INTTRA owned Custom Locations ="+ (inttraOwnedCustomLocations.isPresent()? inttraOwnedCustomLocations.get().size(): 0));
        
        String cacheKey = getCacheKey(carrierId, bookerId);
        log.debug("Computed CacheKey for Carried id="+carrierId +", Booker Id ="+bookerId +" = "+cacheKey);
    
        Optional<List<CustomLocation>> otherCustomLocations = Optional.of(Collections.emptyList());
        if(cacheKey != null){
            otherCustomLocations = partnerCustomLocationCache.getValue(PartnerCustomLocationCacheKey.builder()
                .companyKey(cacheKey)
                .build());
        }
    
        log.debug("Number of non-INTTRA owned Custom Locations ="+ (otherCustomLocations.isPresent()? otherCustomLocations.get().size(): 0));
        
        List<CustomLocation> resultSet = new ArrayList<>();
        resultSet.addAll(inttraOwnedCustomLocations.isPresent() ? inttraOwnedCustomLocations.get() : Collections.emptyList());
        resultSet.addAll(otherCustomLocations.isPresent() ? otherCustomLocations.get() : Collections.emptyList());
        return resultSet.stream().distinct().collect(Collectors.toList());
    }
    
    private String getCacheKey(String carrierId, String bookerId) {
        String cacheKey = null;
        if (StringUtils.isNullOrEmpty(carrierId) && !INTTRA_COMPANY_ID.equals(bookerId)) {
            cacheKey = bookerId;
        } else {
          cacheKey = INTTRA_COMPANY_ID.equals(bookerId)? carrierId : carrierId.concat(CACHE_KEY_SEPERATOR).concat(bookerId);
        }
        return cacheKey;
    }
    
    public void insertNewRecordToCache(PartnerCustomLocationCacheKey key, List<CustomLocation> customLocationList) {
        // Check all keys where this company could be present in cache
        Set<PartnerCustomLocationCacheKey> keys = getKeys().stream()
            .filter(k-> k.getCompanyKey().contains(key.getCompanyKey())).collect(Collectors.toSet());;
        
        if(keys.size() == 0){
            // new entry to cache
            this.partnerCustomLocationCache.insertIntoCache(key, customLocationList);
        }else{
            keys.stream().forEach(k-> {
                updateCacheEntry(k, new ArrayList<>(customLocationList));
            });
        }
    }
    
    private void updateCacheEntry(PartnerCustomLocationCacheKey key, List<CustomLocation> customLocationList){
        int size = customLocationList.size();
        List<CustomLocation> existing = getExistingCustomLocationsInCache(key);
    
        if (!existing.isEmpty()) {
            log.info(partnerCustomLocationCache.getCacheName() + " has existing " + existing.size() + " Custom Location entries for key = " + key);
            customLocationList.addAll(existing);
            assert customLocationList.size() > size : "Existing list of CustomLocations was not added";
        }
        this.partnerCustomLocationCache.insertIntoCache(key, customLocationList);
    }
    
    private Set<PartnerCustomLocationCacheKey> getKeys(){
        return partnerCustomLocationCache.getCache().asMap().keySet();
    }
    
    public boolean entryExists(PartnerCustomLocationCacheKey key) {
        return partnerCustomLocationCache.getCache().asMap().containsKey(key);
    }
    
    public int cacheSize(PartnerCustomLocationCacheKey key){
        int size = 0;
        if(entryExists(key)) {
            Optional<List<CustomLocation>> locations = partnerCustomLocationCache.getCache().asMap().get(key);
            size = locations.get().size();
        }
        return size;
    }
    
    // Returns a view of the existing locations from the cache or an empty list if not present
    public List<CustomLocation> getExistingCustomLocationsInCache(PartnerCustomLocationCacheKey key) {
        List<CustomLocation> current;
        if (entryExists(key)) {
            current = partnerCustomLocationCache.getCache().asMap().get(key).get();
        } else {
            current = Collections.emptyList();
        }
        return current;
    }
}
