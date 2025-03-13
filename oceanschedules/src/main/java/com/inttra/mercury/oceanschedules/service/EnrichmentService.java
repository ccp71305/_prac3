package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.GeographyClient;
import com.inttra.mercury.oceanschedules.client.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.model.CutoffOffset;
import com.inttra.mercury.oceanschedules.util.SharedUtil;
import org.apache.commons.lang3.StringUtils;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.ENRICH_DESTINATION_GEOGRAPHY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ENRICH_ORIGIN_GEOGRAPHY;

/**
 * handles enrichment of aggregated schedule data
 *
 */
@Slf4j
public class EnrichmentService {

    public static final String DEFAULT_VESSEL_NAME = "TO BE DECIDED";
    public static final int NINETY_DAYS_IN_HOURS = 2160;
    public static final int HOURS_IN_A_DAY = 24;
    public static final int SIX_HOURS = 6;

    private final GeographyClient geographyClient;
    private final CutoffOffsetService cutoffOffsetService;
    private final NetworkParticipantClient networkParticipantClient;

    @Inject
    public EnrichmentService(GeographyClient geographyClient,
                             CutoffOffsetService cutoffOffsetService,
                             NetworkParticipantClient networkParticipantClient) {
        this.geographyClient = geographyClient;
        this.cutoffOffsetService = cutoffOffsetService;
        this.networkParticipantClient = networkParticipantClient;
    }

    public void enrichSchedules(List<InttraSchedule> schedules, Map<String, Object> validatedInputQueryParams) {
        AtomicBoolean legsValid = new AtomicBoolean(true);
        Geography originPort = (Geography) validatedInputQueryParams.get(ENRICH_ORIGIN_GEOGRAPHY);
        Set<String> originPortAlternatives = originPort.getIdentifiersAndAssociations();
        Geography destPort = (Geography) validatedInputQueryParams.get(ENRICH_DESTINATION_GEOGRAPHY);
        Set<String> destPortAlternatives = destPort.getIdentifiersAndAssociations();
        schedules.forEach( schedule -> {
            enrichScheduleCarrierName(schedule);
            if(StringUtils.isNotBlank(schedule.getOriginUnloc())){
                enrichScheduleOriginPort(schedule, originPort, originPortAlternatives);
            }
            if(StringUtils.isNotBlank(schedule.getDestinationUnloc())){
                enrichScheduleDestinationPort(schedule, destPort, destPortAlternatives);
            }
            enrichScheduleCutoffDate(schedule);
            enrichScheduleDuration(schedule);
            defaultRoroBbflag(schedule);
            legsValid.set(enrichLegs(schedule.getLegs(), originPort, originPortAlternatives, destPort, destPortAlternatives).get());
            enrichVesselName(schedule);
        });

        // Remove schedules if valid UNLOC, voyage number, arrival date and destination date are not provided
        schedules.removeIf(schedule -> ( schedule.getOriginDepartureDate() == null )
                || ( schedule.getDestinationArrivalDate() == null )
                || ( schedule.getVoyageNumber() == null || schedule.getVoyageNumber().isEmpty())
                || ( schedule.getOriginUnloc() == null || schedule.getOriginUnloc().isEmpty())
                || ( schedule.getDestinationUnloc() == null || schedule.getDestinationUnloc().isEmpty()) || !legsValid.get());
    }

    //Default allowsRORO and allowsBreakbulk fields to False in case null
    private void defaultRoroBbflag(InttraSchedule schedule) {
        schedule.setAllowsRORO(schedule.getAllowsRORO()!=null?schedule.getAllowsRORO():Boolean.FALSE);
        schedule.setAllowsBreakbulk(schedule.getAllowsBreakbulk()!=null?schedule.getAllowsBreakbulk():Boolean.FALSE);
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
            });
        }
    }

    // Set total duration, if not set
    private void enrichScheduleDuration(InttraSchedule schedule) {
        schedule.setTotalDuration(SharedUtil.durationInDays(schedule.getOriginDepartureDate(), schedule.getDestinationArrivalDate()));
    }

    // Update INTTRA Schedule Legs
    private AtomicBoolean enrichLegs(List<InttraLeg> legs, Geography originPort, Set<String> originPortAlternatives, Geography destPort, Set<String> destPortAlternatives) {
        AtomicBoolean legsValid= new AtomicBoolean(true);
        if (legs != null) {
            legs.forEach( leg -> {
                if(StringUtils.isNotBlank(leg.getDepartureUnloc())){
                    enrichScheduleLegDeparturePort(leg, originPort, originPortAlternatives);
                }else{
                    legsValid.set(false);
                }
                if(StringUtils.isNotBlank(leg.getArrivalUnloc())){
                    enrichScheduleLegArrivalPort(leg, destPort, destPortAlternatives);
                }else{
                    legsValid.set(false);
                }
                enrichLegDuration(leg);
            });
        }
        return legsValid;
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
        leg.setTransitDuration(SharedUtil.durationInDays(leg.getDepartureDate(), leg.getArrivalDate()));
    }

    // Default the vessel name to "TO BE DECIDED" if not provided
    private void enrichVesselName(InttraSchedule schedule) {
        if ((schedule.getVesselName() == null) || schedule.getVesselName().isEmpty()) {
            schedule.setVesselName(DEFAULT_VESSEL_NAME);
        }
    }
}
