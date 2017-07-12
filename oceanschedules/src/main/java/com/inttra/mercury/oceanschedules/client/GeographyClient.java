package com.inttra.mercury.oceanschedules.client;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.restclient.OceanSchedulesRestExchangeService;
import com.inttra.mercury.oceanschedules.rto.geography.Geography;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.TimeAttribute;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;

/**
 * handles retrieving of geo-location data from network services
 *
 */
@Slf4j
public class GeographyClient {

    private final OceanSchedulesRestExchangeService restExchangeService;
    // TODO: optimize later
    public static Map<String, Geography> simpleCache = new HashMap<>();
    private final ServiceLocator serviceLocator;

    @Inject
    public GeographyClient(OceanSchedulesRestExchangeService restExchangeService, ServiceLocator serviceLocator) {
        this.restExchangeService = restExchangeService;
        this.serviceLocator = serviceLocator;
    }

    /**
     * This method takes a geoLocationPort and exchanges a rest call with the
     * corresponding Geography service endpoint to get the geographical data
     * associated with the port
     *
     * @param geoLocationPort requesting geography data of
     * @return
     */
    public Optional<Geography> getGeoLocationDataByCode(String geoLocationPort) {
        ServiceDiscoveryConfig serviceDiscoveryConfig = prepareRequestConfig(geoLocationPort);
        List<Geography> response = Collections.emptyList();
        try {
            response = restExchangeService.exchange(serviceDiscoveryConfig, Geography.class);
        } catch (Exception e) {
            log.error("Exception when fetch geo data", e);
        }
        if (null != response && !response.isEmpty()) {
            storeGeographyInSimpleCache(geoLocationPort, response);
            return Optional.of(response.get(0));
        } else {
            return Optional.empty();
        }
    }

    private void storeGeographyInSimpleCache(String geoLocationPort, List<Geography> response) {
        Geography geo = response.get(0);
        if (null != geo) {
            simpleCache.put(geoLocationPort, geo);
        }
    }

    private ServiceDiscoveryConfig prepareRequestConfig(String port) {
        ServiceDiscoveryConfig serviceDiscoveryConfig = serviceLocator.getGeographyResource();
        Map<String, Object> queryParams = new HashMap<>();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(TimeAttribute.SCHEDULE_QUERY_DATE_RANGE_PATTERN.getAttribute());
        String date = simpleDateFormat.format(new Date());
        queryParams.put("effectiveDate", date);
        serviceDiscoveryConfig.setQueryParams(queryParams);
        serviceDiscoveryConfig.setPath("/" + port);
        return serviceDiscoveryConfig;
    }
}
