package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import com.inttra.mercury.oceanschedules.rto.geography.Geography;
import java.util.HashSet;
import java.util.List;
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
        if (null != scheduleData) {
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
     * transport leg objects provided with a schedule and returns a unique Set of them
     *
     * @param scheduleData
     * @return
     */
    public static Set<String> extractTransportLegUnLocCodes(List<Schedule> scheduleData) {
        Set<String> unLocCodes = new HashSet<>();
        if (scheduleData != null) {
            scheduleData.stream().forEach((Schedule schedule) -> {
                schedule.getLegs().stream().forEach((TransportLeg leg) -> {
                    unLocCodes.add(leg.getArrivalUnloc());
                    unLocCodes.add(leg.getDepartureUnloc());
                });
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
}
