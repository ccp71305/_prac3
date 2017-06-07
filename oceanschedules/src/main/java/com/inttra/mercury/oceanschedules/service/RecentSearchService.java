package com.inttra.mercury.oceanschedules.service;

import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.persistence.UserDataDao;
import com.inttra.mercury.oceanschedules.rto.LocationSearch;
import com.inttra.mercury.oceanschedules.rto.geography.Geography;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Singleton
@Slf4j
public class RecentSearchService {

    private static final int MAX_RESULT_SIZE = 12;

    private UserDataDao userDataDao;

    private final GeoLocationService geoLocationService;

    @Inject
    public RecentSearchService(UserDataDao userDataDao, GeoLocationService geoLocationService) {
        this.userDataDao = userDataDao;
        this.geoLocationService = geoLocationService;
    }


    @Transactional
    public void saveRecentLocationSearch(LocationSearch inputLocationSearch, Integer userId) throws IOException {
        log.debug("save location search: {}", inputLocationSearch);
        List<LocationSearch> recentSearches = userDataDao.selectRecentSearch(userId);

        // remove duplicate and append to the end
        recentSearches = recentSearches.stream()
                .filter(e -> !inputLocationSearch.equals(e))
                .collect(Collectors.toList());
        recentSearches.add(inputLocationSearch);

        // skip first few if have more than 12
        int skipped = Math.max(0, recentSearches.size() - MAX_RESULT_SIZE);
        recentSearches = recentSearches.stream().skip(skipped).collect(Collectors.toList());
        userDataDao.insertOrUpdateRecentSearch(userId, recentSearches);
    }


    public List<LocationSearch> getRecentSearch(Integer userId) throws IOException {
        List<LocationSearch> locationSearches = userDataDao.selectRecentSearch(userId);
        enrichWithGeographyData(locationSearches);

        // filter out those still null
        locationSearches = locationSearches.stream()
                .filter(e -> e.getDestination() != null && e.getOrigin() != null )
                .collect(Collectors.toList());
        return Lists.reverse(locationSearches);
    }

    private void enrichWithGeographyData(List<LocationSearch> locationSearches) {
        locationSearches.parallelStream().forEach(locationSearch -> {
            // populate origin
            if (GeoLocationService.simpleCache.containsKey(locationSearch.getOriginPort())) {
                locationSearch.setOrigin(GeoLocationService.simpleCache.get(locationSearch.getOriginPort()));
            } else {
                geoLocationService.getGeoLocationDataByCode(locationSearch.getOriginPort()).ifPresent( geo -> {
                    String location = getGeographyLocation(geo);
                    locationSearch.setOrigin(location);
                    GeoLocationService.simpleCache.put(locationSearch.getOriginPort(), location);
                 });
                
            }

            // populate destination
            if (GeoLocationService.simpleCache.containsKey(locationSearch.getDestinationPort())) {
                locationSearch.setDestination(GeoLocationService.simpleCache.get(locationSearch.getDestinationPort()));
            } else {
                geoLocationService.getGeoLocationDataByCode(locationSearch.getDestinationPort()).ifPresent( geo -> {
                    String location = getGeographyLocation(geo);
                    locationSearch.setDestination(location);
                    GeoLocationService.simpleCache.put(locationSearch.getDestinationPort(), location);
                 });
            }
        });
    }

    


    private String getGeographyLocation(Geography geography) {
        List<String> locations = new ArrayList<>();
        locations.add(geography.getLocationName());
        locations.add(geography.getCountryName());
        String joinedLocation = locations.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
       return joinedLocation;
    }
}
