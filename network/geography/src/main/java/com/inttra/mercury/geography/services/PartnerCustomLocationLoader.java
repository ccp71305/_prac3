package com.inttra.mercury.geography.services;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.persistence.PartnerCustomLocationDao;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Singleton
@Slf4j
public class PartnerCustomLocationLoader {
    private final PartnerCustomLocationDao partnerCustomLocationDao;
    private final static String CACHE_KEY_SEPERATOR = "_";
    
    @Inject
    public PartnerCustomLocationLoader(PartnerCustomLocationDao partnerCustomLocationDao){
        this.partnerCustomLocationDao = partnerCustomLocationDao;
    }
    
    // Called by Cache
    public Optional<List<CustomLocation>> getCustomLocations(String cacheKey){
        // This log can give us metrics on how often database is called to get Custom Locations
        log.info("Cache Miss : Custom Locations not present in cache for cache key ="+cacheKey);
        
        // cacheKey would be in the form 1000 or bookerId or carrierId_bookerId
        String [] companies = cacheKey.split(CACHE_KEY_SEPERATOR);
        final List<CustomLocation> customLocationsList = new ArrayList<>();
        
        Arrays.stream(companies)
            .forEach(company -> customLocationsList.addAll(partnerCustomLocationDao.getAllCustomLocationsByInttraCompanyId(company)));
        
        // get distinct custom locations
        return Optional.of(new ArrayList(new HashSet<>(customLocationsList)));
    }
    
}
