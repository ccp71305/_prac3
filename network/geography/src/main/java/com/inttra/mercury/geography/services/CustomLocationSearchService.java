package com.inttra.mercury.geography.services;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.persistence.PartnerCustomLocationDao;
import com.inttra.mercury.search.SearchIndex;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Singleton;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Singleton
public class CustomLocationSearchService {
  
  private static final int MAX_RESULTS = 20;
  private static final String INTTRA_COMPANY_ID = "1000";
  
  private final SearchIndex<CustomLocation> allCustomLocIndex;
  private final PartnerCustomLocationDao partnerCustomLocationDao;
  private final PartnerCustomLocationCacheImpl partnerCustomLocationCache;
  
  @Inject
  public CustomLocationSearchService(PartnerCustomLocationCacheImpl partnerCustomLocationCache,
                                     PartnerCustomLocationDao partnerCustomLocationDao){
    this.partnerCustomLocationCache = partnerCustomLocationCache;
    this.partnerCustomLocationDao = partnerCustomLocationDao;
    allCustomLocIndex = new SearchIndex<>(Collections.emptyList());
    
    primeCache();
  }
  
  public void primeCache(){
    // init cache, and populate all INTTRA OWNED and individual company owned Custom Locations
    // for each custom location entry call cache.insert
    List<String> companies = partnerCustomLocationDao.getDistinctCompanies();

    for (String company : companies) {
      List<CustomLocation> customLocations = partnerCustomLocationDao.getAllCustomLocationsByInttraCompanyId(company);
      PartnerCustomLocationCacheKey key = PartnerCustomLocationCacheKey.builder()
          .companyKey(company).build();
      partnerCustomLocationCache.insertNewRecordToCache(key, customLocations);
    }
  }
  
  public List<CustomLocation> search(String input, List<String> inttraCompanyIdList) {
    log.debug("Search String ="+input);
    final String searchBy = "|" + input.toUpperCase();
    
    // check if the custom locations owned by the given List of Companies already exist in cache
    // if not present, the cache provider will load the custom locations for the carrier and booker, store in cache and return

    if(inttraCompanyIdList == null || inttraCompanyIdList.isEmpty()) {
        throw new IllegalArgumentException("At least one companyId must be provided.");
    }

    inttraCompanyIdList = inttraCompanyIdList.stream()
            .filter(id -> !Strings.isNullOrEmpty(id))
            .distinct().collect(Collectors.toList());

    List<String> totalInttraCompanyIdList = new ArrayList<>();
    totalInttraCompanyIdList.add(INTTRA_COMPANY_ID);
    totalInttraCompanyIdList.addAll(inttraCompanyIdList);
    totalInttraCompanyIdList.addAll(partnerCustomLocationDao.getParentCompanyIds(inttraCompanyIdList));

    totalInttraCompanyIdList = totalInttraCompanyIdList.stream()
            .filter(id -> !Strings.isNullOrEmpty(id))
            .distinct().collect(Collectors.toList());

    List<CustomLocation> customLocations = partnerCustomLocationCache.getCustomLocations(totalInttraCompanyIdList);
    
    log.debug("Number of Custom Locations found="+customLocations.size());
    
    final Map<String, CustomLocation> searchMap = new HashMap<>();
    customLocations.stream()
        .forEach(cl -> searchMap.put(cl.getSearchString(), cl));
  
      return allCustomLocIndex.search(searchMap, any -> true, searchBy, MAX_RESULTS);
  }
}
