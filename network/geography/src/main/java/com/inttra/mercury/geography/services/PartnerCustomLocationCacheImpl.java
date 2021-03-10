package com.inttra.mercury.geography.services;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.geography.model.CustomLocation;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Singleton
public class PartnerCustomLocationCacheImpl {
    private final ServiceCache<PartnerCustomLocationCacheKey, List<CustomLocation>> partnerCustomLocationCache;
    
    @Inject
    public PartnerCustomLocationCacheImpl(
        @Named(LocalCacheModule.PARTNER_CUSTOM_LOCATION_CACHE) ServiceCache<PartnerCustomLocationCacheKey, List<CustomLocation>> partnerCustomLocationCache) {
        this.partnerCustomLocationCache = partnerCustomLocationCache;
    }
    
    public List<CustomLocation> getCustomLocations(List<String> inttraCompanyIds) {
        if(inttraCompanyIds != null && !inttraCompanyIds.isEmpty()) {
            inttraCompanyIds = inttraCompanyIds.stream().filter(id -> !Strings.isNullOrEmpty(id))
                    .distinct().collect(Collectors.toList()); // get distinct

            return inttraCompanyIds.stream()
                    .filter(inttraCompanyId -> !Strings.isNullOrEmpty(inttraCompanyId))
                    .map(inttraCompanyId -> partnerCustomLocationCache.getValue(PartnerCustomLocationCacheKey
                                                                                    .builder()
                                                                                    .companyKey(inttraCompanyId)
                                                                                    .build()))
                    .filter(result -> result.isPresent())
                    .map(result -> result.get())
                    .flatMap(List::stream)
                    .distinct()
                    .collect(Collectors.toList());

        }

        return Collections.emptyList();
    }

    public CustomLocation getCustomLocation(List<String> inttraCompanyIds, String unlocCode) {
        CustomLocation resultCustomLocation = null;
        if(inttraCompanyIds != null && !inttraCompanyIds.isEmpty()) {
            inttraCompanyIds = inttraCompanyIds.stream().filter(id -> !Strings.isNullOrEmpty(id))
                    .distinct().collect(Collectors.toList()); // get distinct

            for (String inttraCompanyId : inttraCompanyIds.stream().collect(Collectors.toSet())) {

                Optional<List<CustomLocation>> customLocations = partnerCustomLocationCache.getValue(PartnerCustomLocationCacheKey.builder()
                                                                                                    .companyKey(inttraCompanyId).build());
                if(customLocations != null && customLocations.isPresent()) {
                    resultCustomLocation = customLocations.get().stream().filter(Objects::nonNull)
                            .filter(csLoc -> unlocCode.equalsIgnoreCase(csLoc.getUnlocCode()))
                            .findFirst().orElse(null);

                    if(resultCustomLocation != null) {
                        break;
                    }
                }
            }
        }

        return resultCustomLocation;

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
