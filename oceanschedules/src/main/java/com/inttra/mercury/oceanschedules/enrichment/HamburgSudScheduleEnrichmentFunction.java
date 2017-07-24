package com.inttra.mercury.oceanschedules.enrichment;

import com.inttra.mercury.oceanschedules.client.GeographyClient;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import com.inttra.mercury.oceanschedules.rto.geography.Geography;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * This class handles enrichment of hamburg sud schedule data
 *
 */
public class HamburgSudScheduleEnrichmentFunction implements EnrichmentFunction {

    private final GeographyClient geographyClient;

    public HamburgSudScheduleEnrichmentFunction(GeographyClient geographyClient) {
        this.geographyClient = geographyClient;
    }

    /**
     * This method handles required enrichment of Hamburg Sud schedule data
     * which includes adding geography data, filtering of transshipment data,
     * and populating the parent schedule object with origin and departure data
     *
     * @param scheduleData
     * @param requestQueryParams
     */
    @Override
    public void accept(List<Schedule> scheduleData, Map<String, Object> requestQueryParams) {
        if (scheduleData == null) {
            return;
        }
        enrichTransportLegsWithGeographyData(scheduleData);
        filterTransshipments(scheduleData);
        updateScheduleOriginsAndDepartures(scheduleData);
    }

    private void enrichTransportLegsWithGeographyData(List<Schedule> scheduleData) {
        Set<String> unLocCodes = EnrichmentHelper.extractTransportLegUnLocCodes(scheduleData);
        Map<String, Geography> geographyData = geographyClient.buildGeographyMap(unLocCodes);
        applyTransportLegGeographyEnrichment(scheduleData, geographyData);
    }

    private void applyTransportLegGeographyEnrichment(List<Schedule> scheduleData, Map<String, Geography> geographyData) {
        scheduleData.stream().forEach((Schedule schedule) -> {
            schedule.getLegs().stream().forEach((TransportLeg leg) -> {
                if (FunctionUtils.mapContainsKey(geographyData, leg.getDepartureUnloc())) {
                    EnrichmentHelper.applyDepartureEnrichment(leg, geographyData.get(leg.getDepartureUnloc()));
                }
                if (FunctionUtils.mapContainsKey(geographyData, leg.getArrivalUnloc())) {
                    EnrichmentHelper.applyArrivalEnrichment(leg, geographyData.get(leg.getArrivalUnloc()));
                }
            });
        });
    }

    private void filterTransshipments(List<Schedule> scheduleData) {
        scheduleData.stream().forEach((Schedule schedule) -> {
            //TODO:: rebuild transport legs based on calculated transshipments and set transshipment/directOnly indicator
        });
    }

    /**
     * This method updates origin and departure data in the parent schedule
     * object for each schedule in the supplied list Hamburg Sud does not
     * provide this data, hence, it must be built from the transport leg data
     *
     * @param scheduleData
     */
    private void updateScheduleOriginsAndDepartures(List<Schedule> scheduleData) {
        scheduleData.stream().forEach((Schedule schedule) -> {
            List<TransportLeg> transportLegs = schedule.getLegs();
            if (!transportLegs.isEmpty()) {
                TransportLeg originTransportLeg = transportLegs.get(0);
                TransportLeg destinationTransportLeg = transportLegs.get(transportLegs.size() - 1);
                updateScheduleOrigin(schedule, originTransportLeg);
                updateScheduleDestination(schedule, destinationTransportLeg);
            }
        });

    }

    private void updateScheduleOrigin(Schedule schedule, TransportLeg originTransportLeg) {
        if (schedule != null && originTransportLeg != null) {
            schedule.setOriginUnloc(originTransportLeg.getDepartureUnloc());
            schedule.setOriginCountry(originTransportLeg.getDepartureCountry());
            schedule.setOriginCityName(originTransportLeg.getDepartureCityName());
            schedule.setOriginSubdivision(originTransportLeg.getDepartureSubdivision());
            schedule.setOriginTerminal(originTransportLeg.getDepartureTerminal());
            schedule.setOriginDepartureDate(originTransportLeg.getDepartureDate());
        }
    }

    private void updateScheduleDestination(Schedule schedule, TransportLeg destinationTransportLeg) {
        if (schedule != null && destinationTransportLeg != null) {
            schedule.setDestinationUnloc(destinationTransportLeg.getArrivalUnloc());
            schedule.setDestinationCountry(destinationTransportLeg.getArrivalCountry());
            schedule.setDestinationCityName(destinationTransportLeg.getArrivalCityName());
            schedule.setDestinationSubdivision(destinationTransportLeg.getArrivalSubdivision());
            schedule.setDestinationTerminal(destinationTransportLeg.getArrivalTerminal());
            schedule.setDestinationArrivalDate(destinationTransportLeg.getArrivalDate());
        }
    }
}
