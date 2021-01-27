package com.inttra.mercury.geography.services;

import com.google.inject.Inject;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.persistence.PartnerCustomLocationDao;
import com.inttra.mercury.search.SearchIndex;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Singleton;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Singleton
public class CustomLocationSearchService {
  
  private static final int MAX_RESULTS = 20;
  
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
  
  public List<CustomLocation> search(String input, String carrierId, String bookerId) {
    log.debug("Search String ="+input);
    final String searchBy = "|" + input.toUpperCase();
    
    log.debug("Getting Custom Locations for Carrier Company ="+ carrierId + " and Booker Company ="+bookerId);
    // check if the custom locations owned by the given carrier and booker already exist in cache
    // if not present, the cache provider will load the custom locations for the carrier and booker, store in cache and return
    List<CustomLocation> customLocations = partnerCustomLocationCache.getCustomLocations(carrierId, bookerId);
    
    log.debug("Number of Custom Locations found="+customLocations.size());
    
    final Map<String, CustomLocation> searchMap = new HashMap<>();
    customLocations.stream()
        .forEach(cl -> searchMap.put(cl.getSearchString(), cl));
  
      return allCustomLocIndex.search(searchMap, any -> true, searchBy, MAX_RESULTS);
  }
}
