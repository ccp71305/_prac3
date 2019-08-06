package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import com.inttra.mercury.oceanschedules.config.ApiAggregationStrategy;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.enrichment.EnrichmentFunction;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.rto.CutoffOffset;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.util.ResourceOwner;
import com.inttra.mercury.oceanschedules.util.SharedUtil;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.ENRICH_DESTINATION_GEOGRAPHY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ENRICH_ORIGIN_GEOGRAPHY;
import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.mapContainsKey;

/**
 * handles enrichment of aggregated schedule data
 *
 */
@Slf4j
public class EnrichmentService {

    private final Map<String, EnrichmentFunction> enrichmentFunctionMap;
    private final EnrichmentFunction inttraScheduleEnrichmentFunction;
    private final GeographyClient geographyClient;
    private final CutoffOffsetService cutoffOffsetService;
    private final NetworkParticipantClient networkParticipantClient;

    @Inject
    public EnrichmentService(ApiAggregationStrategy apiAggregationStrategy,
                             GeographyClient geographyClient,
                             CutoffOffsetService cutoffOffsetService,
                             NetworkParticipantClient networkParticipantClient) {
        enrichmentFunctionMap = apiAggregationStrategy.getEnrichmentFunctionMap();
        inttraScheduleEnrichmentFunction = apiAggregationStrategy.
                getInttraScheduleEnrichmentFunction();
        this.geographyClient = geographyClient;
        this.cutoffOffsetService = cutoffOffsetService;
        this.networkParticipantClient = networkParticipantClient;
    }

    public List<Schedule> enrichScheduleData(ServiceDiscoveryConfig serviceDiscoveryConfig,
                                             List<Schedule> scheduleData) {
        if (serviceDiscoveryConfig != null && scheduleData != null && !scheduleData.isEmpty()) {
            if (serviceDiscoveryConfig.getOwner().equals(ResourceOwner.INTTRA.getOwner())) {
                inttraScheduleEnrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);
            } else {
                String owner = serviceDiscoveryConfig.getOwner();
                String enrichmentFunctionMapKey = ApiAggregationStrategy.
                        buildScheduleFunctionMapKey(owner);
                if (mapContainsKey(enrichmentFunctionMap, enrichmentFunctionMapKey)) {
                    EnrichmentFunction enrichmentFunction = enrichmentFunctionMap.get(
                            enrichmentFunctionMapKey);
                    enrichmentFunction.accept(scheduleData, serviceDiscoveryConfig);
                } else {
                    log.error(
                            "enrichScheduleData() -> no function available to enrich schedule data for owner " +
                                    owner);
                }
            }
        }
        return scheduleData;
    }

    public void enrichSchedules(List<InttraSchedule> schedules, Map<String, Object> validatedInputQueryParams) {
        Geography originPort = (Geography) validatedInputQueryParams.get(ENRICH_ORIGIN_GEOGRAPHY);
        Set<String> originPortAlternatives = originPort.getIdentifiersAndAssociations();
        Geography destPort = (Geography) validatedInputQueryParams.get(ENRICH_DESTINATION_GEOGRAPHY);
        Set<String> destPortAlternatives = destPort.getIdentifiersAndAssociations();
        schedules.forEach( schedule -> {
            enrichScheduleCarrierName(schedule);
            enrichScheduleOriginPort(schedule, originPort, originPortAlternatives);
            enrichScheduleDestinationPort(schedule, destPort, destPortAlternatives);
            enrichScheduleCutoffDate(schedule);
            enrichScheduleDuration(schedule);
            enrichLegs(schedule.getLegs(), originPort, originPortAlternatives, destPort, destPortAlternatives);
        });
    }

    // Set carrier name for the given scac code
    private void enrichScheduleCarrierName(InttraSchedule schedule) {
        if (schedule.getCarrierName() == null && schedule.getScac() != null) {
            CarrierData carrierData = networkParticipantClient.getCarrierDataByScacCode(schedule.getScac());
            schedule.setCarrierName(carrierData.getCarrierName());
        }
    }

    // Set Origin names
    private void enrichScheduleOriginPort(InttraSchedule schedule, Geography originPort , Set<String> originPortAlternatives) {
        if (originPortAlternatives.contains(schedule.getOriginUnloc())) {
            schedule.setOriginCityName(originPort.getLocationName());
            schedule.setOriginSubdivision(originPort.getSubdivisionName());
            schedule.setOriginCountry(originPort.getCountryName());
        } else {
            Optional<Geography> optGeography = geographyClient.getGeoLocationDataByCode(schedule.getOriginUnloc());
            optGeography.ifPresent(geography -> {
                schedule.setOriginCityName(geography.getLocationName());
                schedule.setOriginSubdivision(geography.getSubdivisionName());
                schedule.setOriginCountry(geography.getCountryName());
            });
        }
    }

    // Set Destination names
    private void enrichScheduleDestinationPort(InttraSchedule schedule, Geography destPort , Set<String> destPortAlternatives) {
        if (destPortAlternatives.contains(schedule.getDestinationUnloc())) {
            schedule.setDestinationCityName(destPort.getLocationName());
            schedule.setDestinationSubdivision(destPort.getSubdivisionName());
            schedule.setDestinationCountry(destPort.getCountryName());
        } else {
            Optional<Geography> optGeography = geographyClient.getGeoLocationDataByCode(schedule.getDestinationUnloc());
            optGeography.ifPresent(geography -> {
                schedule.setDestinationCityName(geography.getLocationName());
                schedule.setDestinationSubdivision(geography.getSubdivisionName());
                schedule.setDestinationCountry(geography.getCountryName());
            });
        }
    }

    // Set estimated terminal cutoff date when terminal cutoff is not present (null)
    private void enrichScheduleCutoffDate(InttraSchedule schedule) {
        LocalDateTime originDepartureDate = schedule.getOriginDepartureDate();
        if (schedule.getTerminalCutoff() == null && originDepartureDate != null) {
            Optional<CutoffOffset> optCutoffOffset = cutoffOffsetService.getByScacAndLocation(schedule.getScac(), schedule.getOriginUnloc());
            optCutoffOffset.ifPresent(cutoffOffset -> {
                int terminalCutoffOffset = cutoffOffset.getTerminalCutoffOffset();
                LocalDateTime estimatedTerminalCutoff = originDepartureDate.minusDays(terminalCutoffOffset);
                schedule.setEstimatedTerminalCutoff(estimatedTerminalCutoff);
                schedule.setTerminalCutoff(estimatedTerminalCutoff);
            });
        }
    }

    // Set total duration, if not set
    private void enrichScheduleDuration(InttraSchedule schedule) {
        if (schedule.getTotalDuration() == null) {
            schedule.setTotalDuration(SharedUtil.durationInDays(schedule.getOriginDepartureDate(), schedule.getDestinationArrivalDate()));
        }
    }

    // Update INTTRA Schedule Legs
    private void enrichLegs(List<InttraLeg> legs, Geography originPort, Set<String> originPortAlternatives, Geography destPort, Set<String> destPortAlternatives) {
        if (legs != null) {
            legs.forEach( leg -> {
                enrichScheduleLegDeparturePort(leg, originPort, originPortAlternatives);
                enrichScheduleLegArrivalPort(leg, destPort, destPortAlternatives);
                enrichLegDuration(leg);
            });
        }
    }

    // Set Departure Port Names
    private void enrichScheduleLegDeparturePort(InttraLeg leg, Geography originPort , Set<String> originPortAlternatives) {
        if (originPortAlternatives.contains(leg.getDepartureUnloc())) {
            leg.setDepartureCityName(originPort.getLocationName());
            leg.setDepartureSubdivision(originPort.getSubdivisionName());
            leg.setDepartureCountry(originPort.getCountryName());
        } else {
            Optional<Geography> optGeography = geographyClient.getGeoLocationDataByCode(leg.getDepartureUnloc());
            optGeography.ifPresent(geography -> {
                leg.setDepartureCityName(geography.getLocationName());
                leg.setDepartureSubdivision(geography.getSubdivisionName());
                leg.setDepartureCountry(geography.getCountryName());
            });
        }
    }

    // Set Arrival Port Names
    private void enrichScheduleLegArrivalPort(InttraLeg leg, Geography destPort , Set<String> destPortAlternatives) {
        if (destPortAlternatives.contains(leg.getArrivalUnloc())) {
            leg.setArrivalCityName(destPort.getLocationName());
            leg.setArrivalSubdivision(destPort.getSubdivisionName());
            leg.setArrivalCountry(destPort.getCountryName());
        } else {
            Optional<Geography> optGeography = geographyClient.getGeoLocationDataByCode(leg.getArrivalUnloc());
            optGeography.ifPresent(geography -> {
                leg.setArrivalCityName(geography.getLocationName());
                leg.setArrivalSubdivision(geography.getSubdivisionName());
                leg.setArrivalCountry(geography.getCountryName());
            });
        }
    }

    // Set leg duration, if not set
    private void enrichLegDuration(InttraLeg leg) {
        if (leg.getTransitDuration() == null) {
            leg.setTransitDuration(SharedUtil.durationInDays(leg.getDepartureDate(), leg.getArrivalDate()));
        }
    }
}
