package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.client.GeographyClient;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.geography.Geography;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * handles enrichment of aggregated schedule data
 *
 */
public class EnrichmentService {

    private final GeographyClient geoLocationService;

    @Inject
    public EnrichmentService(GeographyClient geoLocationService) {
        this.geoLocationService = geoLocationService;
    }

    public void enrichScheduleData(List<Schedule> scheduleData) {
        if (null != scheduleData) {
            Set<String> unLocationCodes = extractUnLocationCodes(scheduleData);
            Map<String, Geography> unLocationCodeMap = buildGeographyList(unLocationCodes);
            applyGeographyEnrichment(scheduleData, unLocationCodeMap);
        }
    }

    private void applyGeographyEnrichment(List<Schedule> scheduleData, Map<String, Geography> unLocationCodeMap) {
        if(null != scheduleData && null != unLocationCodeMap) {
            scheduleData.stream()
                .forEach((Schedule schedule) -> {
                    if(FunctionUtils.mapContainsKey(unLocationCodeMap, schedule.getOriginUnloc())) {
                        applyOriginEnrichment(schedule, unLocationCodeMap.get(schedule.getOriginUnloc()));
                    }
                    if(FunctionUtils.mapContainsKey(unLocationCodeMap, schedule.getDestinationUnloc())) {
                        applyDestinationEnrichment(schedule, unLocationCodeMap.get(schedule.getDestinationUnloc()));
                    }
                });
        }
    }

    private Map<String, Geography> buildGeographyList(Set<String> unLocationCodes) {
        if(null != unLocationCodes) {
            Map<String, Geography> unLocationCodeMap = new HashMap<>();
            unLocationCodes.stream().parallel()
                .forEach((String unLocCode) -> {
                    if(FunctionUtils.mapContainsKey(GeographyClient.simpleCache, unLocCode)) {
                        unLocationCodeMap.put(unLocCode, GeographyClient.simpleCache.get(unLocCode));
                    } else {
                        Optional<Geography> geography = geoLocationService.getGeoLocationDataByCode(unLocCode);
                        if (geography.isPresent()) {
                            unLocationCodeMap.put(unLocCode, geography.get());
                        }
                    }
                });
            return unLocationCodeMap;
        }
        return null;
    }

    private Set<String> extractUnLocationCodes(List<Schedule> scheduleData) {
        if(null != scheduleData) {
            Set<String> unLocationCodes = new HashSet<>();
            scheduleData.stream()
                    .forEach((Schedule schedule) -> {
                        unLocationCodes.add(schedule.getOriginUnloc());
                        unLocationCodes.add(schedule.getDestinationUnloc());
                    });
            return unLocationCodes;
        }
        return null;
    }

    private void applyDestinationEnrichment(Schedule schedule, Geography geography) {
        schedule.setDestinationCountry(geography.getCountryName());
        schedule.setDestinationCityName(geography.getLocationName());
        schedule.setDestinationSubdivision(geography.getSubdivisionName());
    }

    private void applyOriginEnrichment(Schedule schedule, Geography geography) {
        schedule.setOriginCountry(geography.getCountryName());
        schedule.setOriginCityName(geography.getLocationName());
        schedule.setOriginSubdivision(geography.getSubdivisionName());
    }
}
