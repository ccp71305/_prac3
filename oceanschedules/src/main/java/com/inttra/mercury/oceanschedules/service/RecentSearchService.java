package com.inttra.mercury.oceanschedules.service;

import com.google.common.collect.Lists;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.persistence.UserDataDao;
import com.inttra.mercury.oceanschedules.restclient.AbstractOSRestExchangeService;
import com.inttra.mercury.oceanschedules.rto.LocationSearch;
import com.inttra.mercury.oceanschedules.rto.geography.Geography;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.transactional.Transactional;

import javax.ws.rs.client.Client;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Singleton
@Slf4j
public class RecentSearchService extends AbstractOSRestExchangeService {

    private static final int MAX_RESULT_SIZE = 12;

    private static final String DATE_PATTERN = "yyyy-MM-dd";

    private UserDataDao userDataDao;

    private ServiceLocator serviceLocator;

    // TODO: optimize later
    private Map<String, String> simpleCache = new HashMap<>();

    @Inject
    public RecentSearchService(UserDataDao userDataDao, ServiceLocator serviceLocator, Client client) {
        this.userDataDao = userDataDao;
        this.serviceLocator = serviceLocator;
        this.client = client;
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
            if (simpleCache.containsKey(locationSearch.getOriginPort())) {
                locationSearch.setOrigin(simpleCache.get(locationSearch.getOriginPort()));
            } else {
                List<Geography> response = getGeographies(locationSearch.getOriginPort());
                getGeographyLocation(response).ifPresent(location -> {
                    locationSearch.setOrigin(location);
                    simpleCache.put(locationSearch.getOriginPort(), location);
                });
            }

            // populate destination
            if (simpleCache.containsKey(locationSearch.getDestinationPort())) {
                locationSearch.setDestination(simpleCache.get(locationSearch.getDestinationPort()));
            } else {
                List<Geography> response = getGeographies(locationSearch.getDestinationPort());
                getGeographyLocation(response).ifPresent(location -> {
                    locationSearch.setDestination(location);
                    simpleCache.put(locationSearch.getDestinationPort(), location);
                });
            }
        });
    }


    List<Geography> getGeographies(String port) {
        ServiceDiscoveryConfig serviceDiscoveryConfig = prepareRequestConfig(port);
        List<Geography> response = Collections.emptyList();

        try {
            response = doPerformRestRequest(serviceDiscoveryConfig, Geography.class);
        } catch(Exception e) {
            log.error("Exception when fetch geo data", e);
        }
        return response;
    }


    private ServiceDiscoveryConfig prepareRequestConfig(String port) {
        ServiceDiscoveryConfig serviceDiscoveryConfig = serviceLocator.getGeographyResource();
        Map<String, String> queryParams = new HashMap<>();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(DATE_PATTERN);
        String date = simpleDateFormat.format(new Date());
        queryParams.put("effectiveDate", date);
        serviceDiscoveryConfig.setQueryParams(queryParams);
        serviceDiscoveryConfig.setPath("/" + port);
        return serviceDiscoveryConfig;
    }


    private Optional<String> getGeographyLocation(List<Geography> geographies) {
        if (!geographies.isEmpty()) {
            Geography geography = geographies.get(0);
            List<String> locations = new ArrayList<>();
            locations.add(geography.getLocationName());
            locations.add(geography.getSubdivisionName());
            locations.add(geography.getCountryName());
            String joinedLocation = locations.stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining(", "));
           return Optional.of(joinedLocation);
        }
        return Optional.empty();
    }
}
