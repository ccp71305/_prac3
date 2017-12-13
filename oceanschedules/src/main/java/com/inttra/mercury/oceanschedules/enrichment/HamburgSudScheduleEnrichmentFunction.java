package com.inttra.mercury.oceanschedules.enrichment;

import com.google.common.base.Strings;
import com.inttra.mercury.oceanschedules.client.GeographyClient;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.rto.CutoffOffset;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.TransportLeg;
import com.inttra.mercury.oceanschedules.rto.geography.Geography;
import com.inttra.mercury.oceanschedules.service.CutoffOffsetService;
import com.inttra.mercury.oceanschedules.util.HamburgSudScheduleResponseData;
import com.inttra.mercury.oceanschedules.util.ScheduleType;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.exceptions.PersistenceException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.mapContainsKey;

/**
 * This class handles enrichment of hamburg sud schedule data
 */
@Slf4j
public class HamburgSudScheduleEnrichmentFunction implements EnrichmentFunction {

    private final GeographyClient geographyClient;

    private final CutoffOffsetService cutoffOffsetService;

    public HamburgSudScheduleEnrichmentFunction(GeographyClient geographyClient,
            CutoffOffsetService cutoffOffsetService) {
        this.geographyClient = geographyClient;
        this.cutoffOffsetService = cutoffOffsetService;
    }

    /**
     * This method handles required enrichment of Hamburg Sud schedule data which includes adding
     * geography data, filtering of transshipment data, and populating the parent schedule object
     * with origin and departure data
     *
     * @param scheduleData
     * @param serviceDiscoveryConfig
     */
    @Override
    public void accept(List<Schedule> scheduleData, ServiceDiscoveryConfig serviceDiscoveryConfig) {
        if (scheduleData == null) {
            return;
        }
        if (serviceDiscoveryConfig != null) {
            setCarrierName(scheduleData, serviceDiscoveryConfig.getCarrierDataMapping());
            convertLegsToTransshipments(scheduleData);
            if (serviceDiscoveryConfig.getHandledRequestParameters() != null) {
                enrichTransportLegsWithGeographyData(scheduleData, serviceDiscoveryConfig.
                        getHandledRequestParameters());
            }
        }
        setScheduleVessel(scheduleData);
        setScheduleType(scheduleData);
        setSchedulePorts(scheduleData);
        setSequenceNumberForLegs(scheduleData);
        applyCutOffOffsetTerminal(scheduleData);
        setTransitDurationForLegs(scheduleData);
    }

    private void setCarrierName(List<Schedule> scheduleData, Map<String, CarrierData> carrierDataMap) {
        if (carrierDataMap != null) {
            Map<String, String> scacToCarrierNameMapping = createScacToCarrierNameMapping(
                    carrierDataMap);
            scheduleData.stream().filter(Objects::nonNull).forEach((Schedule schedule) -> {
                String scac = schedule.getScac();
                if (mapContainsKey(scacToCarrierNameMapping, scac)) {
                    schedule.setCarrierName(scacToCarrierNameMapping.get(scac));
                }
            });
        }
    }

    private Map<String, String> createScacToCarrierNameMapping(
            Map<String, CarrierData> carrierDataMap) {
        Map<String, String> scacToCarrierNameMapping = carrierDataMap.keySet().stream()
                .filter(Objects::nonNull)
                .collect(Collectors
                        .toMap((String key) -> carrierDataMap.get(key).getScacCode(),
                                (String key) -> carrierDataMap.get(key).getCarrierName()));
        return scacToCarrierNameMapping;
    }

    private void convertLegsToTransshipments(List<Schedule> scheduleData) {
        if (scheduleData != null) {
            scheduleData.stream().filter(Objects::nonNull).forEach((Schedule schedule) -> {
                schedule.setLegs(findTransshipments(schedule));
            });
        }
    }

    /**
     * This method searches a schedule's transport legs to find transshipments and returns new
     * transport legs containing only transshipment data (or list of legs when transport changes)
     *
     * @param schedule
     * @return
     */
    private List<TransportLeg> findTransshipments(Schedule schedule) {
        List<TransportLeg> transshipmentOnlyLegs = new ArrayList<>();
        if (schedule != null) {
            boolean found_liner = false;
            List<TransportLeg> transportLegs = schedule.getLegs();
            TransportLeg previousLeg = transportLegs.get(0);
            previousLeg.setTransshipmentIndicator(Boolean.FALSE);

            for (TransportLeg currentLeg : transportLegs) {
                if (HamburgSudScheduleResponseData.TRANSPORT_MODE_LINER.getAttribute()
                        .equalsIgnoreCase(previousLeg.getTransportType())) {
                    found_liner = true;
                }
                // If the vessel doesn't change, then skip this leg
                // A -> B , B -> C become A -> C
                if (Strings.nullToEmpty(currentLeg.getTransportName()).equalsIgnoreCase(
                        Strings.nullToEmpty(previousLeg.getTransportName()))) {
                    previousLeg.setArrivalDate(currentLeg.getArrivalDate());
                    previousLeg.setArrivalTerminal(currentLeg.getArrivalTerminal());
                    previousLeg.setArrivalUnloc(currentLeg.getArrivalUnloc());
                } else {
                    transshipmentOnlyLegs.add(previousLeg);
                    if (found_liner &&
                            HamburgSudScheduleResponseData.TRANSPORT_MODE_LINER.getAttribute()
                                    .equalsIgnoreCase(currentLeg.getTransportType())) {
                        currentLeg.setTransshipmentIndicator(Boolean.TRUE);
                    } else {
                        currentLeg.setTransshipmentIndicator(Boolean.FALSE);
                    }
                    previousLeg = currentLeg;
                }
            }
            //The transhipment indicator tells us the transhipment occurred on a previous leg so when the for loop exits,
            // the final leg has not been accounted for yet. Thus we add the leg to the tail of the transportLegs object.
            transshipmentOnlyLegs.add(previousLeg);
        }
        return transshipmentOnlyLegs;
    }

    private void enrichTransportLegsWithGeographyData(List<Schedule> scheduleData,
            Map<String, Object> handledRequestParameters) {
        Set<String> unLocCodes = EnrichmentHelper.extractTransportLegUnLocCodes(scheduleData);
        Map<String, Geography> geographyData = EnrichmentHelper.setAlternateUnloc(geographyClient.
                buildGeographyMap(unLocCodes), handledRequestParameters);
        applyTransportLegGeographyEnrichment(scheduleData, geographyData);
    }

    private void applyTransportLegGeographyEnrichment(List<Schedule> scheduleData,
            Map<String, Geography> geographyData) {
        scheduleData.stream().forEach((Schedule schedule) -> {
            schedule.getLegs().stream().forEach((TransportLeg leg) -> {
                String departureUnloc = leg.getDepartureUnloc();
                if (mapContainsKey(geographyData, departureUnloc)) {
                    EnrichmentHelper.
                            applyDepartureEnrichment(leg, geographyData.get(departureUnloc));
                }
                String arrivalUnloc = leg.getArrivalUnloc();
                if (mapContainsKey(geographyData, arrivalUnloc)) {
                    EnrichmentHelper.applyArrivalEnrichment(leg, geographyData.get(arrivalUnloc));
                }
            });
        });
    }

    /**
     * This method sets the Schedule Vessel from the first liner (i.e., first vessel)
     *
     */
    private void setScheduleVessel(List<Schedule> scheduleData) {
        if (scheduleData != null) {
            for (Schedule schedule : scheduleData) {
                List<TransportLeg> transportLegs = schedule.getLegs();
                if (transportLegs != null && !transportLegs.isEmpty()) {
                    // loop through legs until first liner is found
                    for (TransportLeg leg : transportLegs) {
                        if (Strings.nullToEmpty(leg.getTransportType()).equalsIgnoreCase(
                                HamburgSudScheduleResponseData.TRANSPORT_MODE_LINER.getAttribute())) {
                            schedule.setVesselName(leg.getTransportName());
                            schedule.setVoyageNumber(leg.getConveyanceNumber());
                            schedule.setImoNumber(leg.getTransportID());
                            break;
                        }
                    }
                }
            }
        }
    }

    /**
     * This method determines the ScheduleType based on the number and type of transshipment legs found.
     * Assumes findTransshipments has been executed already
     *
     * @param scheduleData
     */
    private void setScheduleType(List<Schedule> scheduleData) {
        if (scheduleData != null) {
            for (Schedule schedule : scheduleData) {
                schedule.setScheduleType(ScheduleType.DIRECT.getType());
                List<TransportLeg> transportLegs = schedule.getLegs();
                if (transportLegs != null && !transportLegs.isEmpty()) {
                    if (transportLegs.size() > 1) {
                        for (TransportLeg leg : transportLegs) {
                            Boolean transshipmentIndicator = leg.getTransshipmentIndicator();
                            if (transshipmentIndicator != null && transshipmentIndicator) {
                                schedule.setScheduleType(ScheduleType.TRANSSHIPMENT.getType());
                                break;
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * This method set origin and destiantion ports of schedule
     * And removes transshipment legs when only 1 leg exists
     *
     * @param scheduleData
     */
    private void setSchedulePorts(List<Schedule> scheduleData) {
        if (scheduleData != null) {
            for (Schedule schedule : scheduleData) {
                List<TransportLeg> transportLegs = schedule.getLegs();
                if (transportLegs != null && !transportLegs.isEmpty()) {
                    TransportLeg transportLeg = transportLegs.get(0);
                    updateScheduleOrigin(schedule, transportLeg);
                    transportLeg = transportLegs.get(transportLegs.size() - 1);
                    updateScheduleDestination(schedule, transportLeg);
                    if (transportLegs.size() == 1) {
                        schedule.setLegs(Collections.emptyList());
                    }
                }
            }
        }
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

    private void setSequenceNumberForLegs(List<Schedule> scheduleData) {
        if (scheduleData != null) {
            for (Schedule schedule : scheduleData) {
                int count = 0;
                List<TransportLeg> legs = schedule.getLegs();
                if (legs != null) {
                    for (TransportLeg leg : legs) {
                        leg.setSequence(++count);
                    }
                }
            }
        }
    }

    private void applyCutOffOffsetTerminal(List<Schedule> scheduleData) {
        if (scheduleData != null) {
            for (Schedule schedule : scheduleData) {
                if ((schedule != null) && (schedule.getTerminalCutoff() == null)) {
                    try {
                        Optional<CutoffOffset> cutoffOffsetOptional = cutoffOffsetService.
                                getByScacAndLocation(schedule.getScac(), schedule.getOriginUnloc());
                        cutoffOffsetOptional.ifPresent((CutoffOffset cutoffOffset) ->
                                setEstimatedTerminalCutoffOffset(schedule, cutoffOffset));
                    } catch (PersistenceException pe) {
                        log.error("Database connectivity error", pe);
                        return;
                    }
                }
            }
        }
    }

    private void setEstimatedTerminalCutoffOffset(Schedule schedule, CutoffOffset cutOffOffset) {
        schedule.setEstimatedTerminalCutoff(schedule.getOriginDepartureDate().minusDays(
                cutOffOffset.getTerminalCutoff()));
    }

    private void setTransitDurationForLegs(List<Schedule> scheduleData) {
        if (scheduleData != null) {
            for (Schedule schedule : scheduleData) {
                if (schedule != null) {
                    List<TransportLeg> legs = schedule.getLegs();
                    if (legs != null) {
                        for (TransportLeg leg : legs) {
                            if (leg != null && leg.getArrivalDate() != null && leg.
                                    getDepartureDate() != null) {
                                leg.setTransitDuration(setDayDifference(leg));
                            }
                        }
                    }
                }
            }
        }
    }

    private int setDayDifference(TransportLeg leg) {
        return FunctionUtils.calculateTransitDuration().apply(leg.getDepartureDate(), leg.
                getArrivalDate());
    }

    /**
     * If there is no prior departureLeg being held and a transshipment leg is found, that leg is
     * itself already a valid transshipment leg
     *
     * @param currentLeg
     * @param transshipmentOnlyLegs
     * @param departureLeg
     * @return departureLeg set to the currentLeg if the currentLeg is not a transshipment
     */
    private TransportLeg handleNewDepartureLeg(TransportLeg arrivalLeg, TransportLeg currentLeg,
            List<TransportLeg> transshipmentOnlyLegs, TransportLeg departureLeg) {
        if (currentLeg.getTransshipmentIndicator() && departureLeg != null && arrivalLeg != null) {
            transshipmentOnlyLegs.add(buildTransshipmentLeg(departureLeg, arrivalLeg));
        }
        return currentLeg;
    }

    /**
     * If a prior departure transport leg is known and a transshipment leg is found, add a new
     * transshipment leg to the list of transshipmentOnlyLegs
     *
     * @param currentLeg
     * @param transshipmentOnlyLegs
     * @param departureLeg
     * @return departureLeg set to null if the leg has been used to create a new transshipment leg
     */
    private TransportLeg handlePriorDepartureLeg(TransportLeg arrivalLeg, TransportLeg currentLeg,
            List<TransportLeg> transshipmentOnlyLegs, TransportLeg departureLeg) {
        if (currentLeg.getTransshipmentIndicator()) {
            transshipmentOnlyLegs.add(buildTransshipmentLeg(departureLeg, arrivalLeg));
            departureLeg = currentLeg;
        }
        return departureLeg;
    }

    private TransportLeg buildTransshipmentLeg(TransportLeg departureLeg, TransportLeg arrivalLeg) {
        if (departureLeg != null && arrivalLeg != null) {
            departureLeg.setArrivalDate(arrivalLeg.getArrivalDate());
            departureLeg.setArrivalTerminal(arrivalLeg.getArrivalTerminal());
            departureLeg.setArrivalUnloc(arrivalLeg.getArrivalUnloc());
            departureLeg.setTransshipmentIndicator(Boolean.TRUE);
        }
        return departureLeg;
    }

    /**
     * Updates origin and departure data in the parent schedule object for each schedule
     * in the supplied list Hamburg Sud does not provide this data, hence, it must be built from the
     * transport leg data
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

    private void setTransshipmentIndicatorForFirstLegToFalse(List<Schedule> scheduleData) {
        if (scheduleData != null) {
            for (Schedule schedule : scheduleData) {
                if (schedule != null) {
                    List<TransportLeg> transportLegs = schedule.getLegs();
                    if (transportLegs != null && !transportLegs.isEmpty()) {
                        TransportLeg transportLeg = transportLegs.get(0);
                        if (transportLeg != null) {
                            transportLeg.setTransshipmentIndicator(Boolean.FALSE);
                        }
                    }
                }
            }
        }
    }
}
