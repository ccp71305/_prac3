package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.client.networkservices.geography.GeographyClient;
import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.persistence.userData.UserDataDao;
import com.inttra.mercury.oceanschedules.persistence.userData.model.LocationSearch;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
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

    private final GeographyClient geoLocationService;

    private enum GeographyFormat {
        WITH_SUBDIVISION, WITHOUT_SUBDIVISION
    }

    @Inject
    public RecentSearchService(UserDataDao userDataDao, GeographyClient geoLocationService) {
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
                .filter(e -> e.getDestination() != null && e.getOrigin() != null)
                .collect(Collectors.toList());
        return Lists.reverse(locationSearches);
    }

    private void enrichWithGeographyData(List<LocationSearch> locationSearches) {
        locationSearches.parallelStream().forEach(locationSearch -> {
            // populate origin
            geoLocationService.getGeoLocationDataByCode(locationSearch.getOriginPort()).ifPresent(geo -> {
                locationSearch.setOriginWithoutSubdivision(getGeographyLocation(geo, GeographyFormat.WITHOUT_SUBDIVISION));
                locationSearch.setOrigin(getGeographyLocation(geo, GeographyFormat.WITH_SUBDIVISION));
                locationSearch.setOriginDetails(geo);
            });

            // populate destination
            geoLocationService.getGeoLocationDataByCode(locationSearch.getDestinationPort()).ifPresent(geo -> {
                locationSearch.setDestinationWithoutSubdivision(getGeographyLocation(geo, GeographyFormat.WITHOUT_SUBDIVISION));
                locationSearch.setDestination(getGeographyLocation(geo, GeographyFormat.WITH_SUBDIVISION));
                locationSearch.setDestinationDetails(geo);
            });
        });
    }

    private String getGeographyLocation(Geography geography, GeographyFormat withSubdivision) {
        List<String> locations = new ArrayList<>();
        locations.add(geography.getLocationName());
        if (withSubdivision == GeographyFormat.WITH_SUBDIVISION) {
            locations.add(geography.getSubdivisionName());
        }
        locations.add(geography.getCountryName());
        return locations.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.joining(", "));
    }
}
