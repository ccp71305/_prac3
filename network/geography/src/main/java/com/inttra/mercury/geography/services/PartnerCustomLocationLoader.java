package com.inttra.mercury.geography.services;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.persistence.PartnerCustomLocationDao;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

@Singleton
@Slf4j
public class PartnerCustomLocationLoader {
    private final PartnerCustomLocationDao partnerCustomLocationDao;

    @Inject
    public PartnerCustomLocationLoader(PartnerCustomLocationDao partnerCustomLocationDao){
        this.partnerCustomLocationDao = partnerCustomLocationDao;
    }
    
    // Called by Cache
    public Optional<List<CustomLocation>> getCustomLocations(String companyId){
        // This log can give us metrics on how often database is called to get Custom Locations
        log.info("Cache Miss : Custom Locations not present in cache for cache key = "+companyId);
        return Optional.of(partnerCustomLocationDao.getAllCustomLocationsByInttraCompanyId(companyId));
    }
    
}
