package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchEnrichmentFields;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * This class contains helper methods without side effects common to the
 * enrichment functions.
 *
 */
public class EnrichmentHelper {

    /**
     * This method extracts origin and destination unLocCodes from the list of
     * schedule objects and returns a unique Set of them
     *
     * @param scheduleData
     * @return
     */
    public static Set<String> extractScheduleUnLocCodes(List<Schedule> scheduleData) {
        Set<String> unLocationCodes = new HashSet<>();
        if (scheduleData != null) {
            scheduleData.stream()
                    .forEach((Schedule schedule) -> {
                        unLocationCodes.add(schedule.getOriginUnloc());
                        unLocationCodes.add(schedule.getDestinationUnloc());
                    });
        }
        return unLocationCodes;
    }

    public static void applyDestinationEnrichment(Schedule schedule, Geography geography) {
        schedule.setDestinationCountry(geography.getCountryName());
        schedule.setDestinationCityName(geography.getLocationName());
        schedule.setDestinationSubdivision(geography.getSubdivisionName());
    }

    public static void applyOriginEnrichment(Schedule schedule, Geography geography) {
        schedule.setOriginCountry(geography.getCountryName());
        schedule.setOriginCityName(geography.getLocationName());
        schedule.setOriginSubdivision(geography.getSubdivisionName());
    }

    /**
     * This method extracts arrival and departure unLocCodes from each list of
     * transport leg objects provided with a schedule and returns a unique Set
     * of them
     *
     * @param scheduleData
     * @return
     */
    public static Set<String> extractTransportLegUnLocCodes(List<Schedule> scheduleData) {
        Set<String> unLocCodes = new HashSet<>();
        if (scheduleData != null) {
            scheduleData.stream().forEach((Schedule schedule) -> {
                if (schedule.getLegs() != null) {
                    schedule.getLegs().stream().forEach((TransportLeg leg) -> {
                        if (leg != null) {
                            if (leg.getArrivalUnloc() != null) {
                                unLocCodes.add(leg.getArrivalUnloc());
                            }
                            if (leg.getDepartureUnloc() != null) {
                                unLocCodes.add(leg.getDepartureUnloc());
                            }
                        }
                    });
                }
            });
        }
        return unLocCodes;
    }

    public static void applyDepartureEnrichment(TransportLeg transportLeg, Geography geography) {
        transportLeg.setDepartureCountry(geography.getCountryName());
        transportLeg.setDepartureCityName(geography.getLocationName());
        transportLeg.setDepartureSubdivision(geography.getSubdivisionName());
    }

    public static void applyArrivalEnrichment(TransportLeg transportLeg, Geography geography) {
        transportLeg.setArrivalCountry(geography.getCountryName());
        transportLeg.setArrivalCityName(geography.getLocationName());
        transportLeg.setArrivalSubdivision(geography.getSubdivisionName());
    }


    /**
     * This function will overwrite the mapped value for unloc codes
     * that match the Origin and Destination alternate location codes
     *
     * @param source : Map of unloc code to a Geography object
     * @param requestQueryParams: Requested parameter list containing the origin/destination Geography objects
     * @return
     */
    public static Map<String, Geography> setAlternateUnloc(Map<String, Geography> source, Map<String, Object> requestQueryParams) {
        if (requestQueryParams != null && source != null) {
            updateMapWithAlternateGeography(source, ScheduleSearchHelper.getQueryParameterValue(requestQueryParams, ScheduleSearchEnrichmentFields.ORIGIN_GEOGRAPHY.getAttribute(), Geography.class));
            updateMapWithAlternateGeography(source, ScheduleSearchHelper.getQueryParameterValue(requestQueryParams, ScheduleSearchEnrichmentFields.DESTINATION_GEOGRAPHY.getAttribute(), Geography.class));
        }
        return source;
    }

    /**
     * For each alternate location code in the given Geography object
     * add or replace the mapped value for that location code to the given Geography object
     *
     * @param source: Map of unloc codes to a Geography object
     * @param geography: Overriding Geography object
     */
    private static void updateMapWithAlternateGeography(Map<String, Geography> source, Geography geography) {
        if (geography != null) {
            Set<String> alternateUnlocs = geography.getIdentifiersAndAssociations();
            for (String unloc : alternateUnlocs) {
                source.put(unloc, geography);
            }
        }
    }
}
