package com.inttra.mercury.oceanschedules.portpair.generator.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.portpair.generator.config.CarrierConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.config.PortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.mapper.service.EnrichmentService;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.APIClient;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.SharedUtil;
import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.InttraLeg;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.external.wisetech.Leg;
import com.inttra.mercury.oceanschedules.process.common.model.external.wisetech.WisetechResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Slf4j
public class WisetechScheduleMapper implements InttraSchedulesMapper {

    private static final String TBD = "TBD";
    private static final String SEA = "SEA";
    private static final String WATER = "WATER";
    private static final String DEFAULT_IMO = "9999999";
    private static final String WATER_TRANSPORT = "Water Transport";
    DateTimeFormatter WISETECH_RESPONSE_DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final String LEG_DEPARTURE_DATE_TYPE = "Leg Departure Date";
    private static final String LEG_ARRIVAL_DATE_TYPE = "Leg Arrival Date";
    private static final Map<String, String> scacReplacementMap = Map.of("SLSD", "SBLF");


    private final CarrierConfig wisetechCarrierConfig;
    private final EnrichmentService enrichmentService;

    @Inject
    public WisetechScheduleMapper(PortPairGeneratorConfig config, APIClient client,
                                  @Named("wisetech") CarrierConfig wisetechCarrierConfig, EnrichmentService enrichmentService) {

        this.wisetechCarrierConfig = wisetechCarrierConfig;
        this.enrichmentService = enrichmentService;
    }

    @Override
    public List<String> getScacCodes() {
        return wisetechCarrierConfig.getScacs();
    }

    @Override
    public Set<InttraSchedule> createInttraSchedules(ExternalAPIResponse externalAPIResponse) {
        List<WisetechResponse> wisetechSchedules = ObjectMapperUtil.fromJsonArrayString(
                externalAPIResponse.getCarrierAPIResponse(),
                new TypeReference<List<WisetechResponse>>() {
                });

        if (wisetechSchedules != null && !wisetechSchedules.isEmpty()) {
            return wisetechSchedules
                    .parallelStream()
                    .map(this::createInttraSchedule)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
        }
        return Collections.emptySet();
    }

    private InttraSchedule createInttraSchedule(WisetechResponse wisetechSchedule) {
        try {
            List<Leg> wisetechLegs = wisetechSchedule.getLegs();

            if (wisetechLegs == null || wisetechLegs.isEmpty()) {
                log.warn("Skipping schedule: No legs present");
                return null;
            }

            List<InttraLeg> inttraLegs = createLegs(wisetechLegs);
            int noOfLegs = inttraLegs.size();

            if (inttraLegs.isEmpty()) {
                log.warn("Skipping schedule: Failed to create inttra legs");
                return null;
            }

            InttraLeg firstLeg = inttraLegs.get(0);
            InttraLeg lastLeg = inttraLegs.get(noOfLegs - 1);
            Optional<InttraLeg> linerLeg = getFirstLinerLeg(inttraLegs);
            
            String scacCode = wisetechSchedule.getCarrier() != null ? wisetechSchedule.getCarrier().getCode() : null;
            if (scacCode != null && scacReplacementMap.containsKey(scacCode)) {
                scacCode = scacReplacementMap.get(scacCode);
            }

            InttraSchedule inttraSchedule = InttraSchedule.builder()
                    .scac(scacCode)
                    .vesselName(linerLeg.map(InttraLeg::getTransportName).orElse(null))
                    .serviceName(linerLeg.map(InttraLeg::getServiceName).orElse(null))
                    .imoNumber(linerLeg.map(InttraLeg::getTransportID).orElse(null))
                    .voyageNumber(linerLeg.map(InttraLeg::getConveyanceNumber).orElse(null))
                    .originUnloc(firstLeg.getDepartureUnloc())
                    .originDepartureDate(firstLeg.getDepartureDepartureDate())
                    .destinationUnloc(lastLeg.getArrivalUnloc())
                    .destinationArrivalDate(lastLeg.getArrivalArrivalDate())
                    .scheduleType(noOfLegs == 1 ? SharedUtil.DIRECT : SharedUtil.TRANSSHIPMENT)
                    .legs(noOfLegs > 1 ? inttraLegs : null)
                    .build();

            // Set cutoff dates
            setCutoffDates(wisetechSchedule, inttraSchedule);

            // Enrich schedule with geography data
            enrichmentService.enrichInttraSchedule(inttraSchedule);

            return inttraSchedule;
        } catch (Exception e) {
            log.warn("Skipping schedule due to exception: {}", e.getMessage());
            return null;
        }
    }

    private List<InttraLeg> createLegs(List<Leg> wisetechLegs) {
        AtomicInteger sequence = new AtomicInteger();
        return wisetechLegs.stream()
                .map(wisetechLeg -> {
                    sequence.getAndIncrement();
                    try {
                        return createInttraLeg(wisetechLeg, sequence.get());
                    } catch (Exception e) {
                        log.error("Failed to create leg for sequence {}: {}", sequence.get(), e.getMessage());
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private InttraLeg createInttraLeg(Leg wisetechLeg, int sequence) {
        String serviceName = null;

        // Get service name from TradeLane.Code/Name
        if (wisetechLeg.getVoyage() != null && wisetechLeg.getVoyage().getTradeLane() != null) {
            if (StringUtils.isNotBlank(wisetechLeg.getVoyage().getTradeLane().getCode())) {
                serviceName = wisetechLeg.getVoyage().getTradeLane().getCode();
            } else if (StringUtils.isNotBlank(wisetechLeg.getVoyage().getTradeLane().getName())) {
                serviceName = wisetechLeg.getVoyage().getTradeLane().getName();
            }
        }

        // Determine transport type and name based on LegType
        String transportType;
        String transportName;

        if (SEA.equalsIgnoreCase(wisetechLeg.getLegType())) {
            // Sea leg maps to Liner
            transportType = SharedUtil.LINER;

            // For Sea legs: use vessel name if provided, else "TBD"
            if (wisetechLeg.getVoyage() != null && wisetechLeg.getVoyage().getVessel() != null && StringUtils.isNotBlank(wisetechLeg.getVoyage().getVessel().getVesselName())) {
                transportName = wisetechLeg.getVoyage().getVessel().getVesselName();
            } else {
                transportName = TBD;
            }
        } else {
            // Non-sea leg: transportType set to LegType, transportName set from transportType
            transportType = WATER.equalsIgnoreCase(wisetechLeg.getLegType()) ? WATER_TRANSPORT : wisetechLeg.getLegType();
            transportName = transportType;
        }

        return InttraLeg.builder()
                .sequence(sequence)
                .transportID(wisetechLeg.getVoyage() != null && wisetechLeg.getVoyage().getVessel() != null && StringUtils.isNotBlank(wisetechLeg.getVoyage().getVessel().getImoNumber()) ? wisetechLeg.getVoyage().getVessel().getImoNumber() : DEFAULT_IMO)
                .serviceName(serviceName)
                .transportType(transportType)
                .transportName(transportName)
                .conveyanceNumber(wisetechLeg.getVoyage() != null && StringUtils.isNotBlank(wisetechLeg.getVoyage().getCode()) ? wisetechLeg.getVoyage().getCode() : TBD)
                .departureUnloc(wisetechLeg.getLoadPort() != null ? wisetechLeg.getLoadPort().getUnloco() : null)
                .departureDepartureDate(parseDateTime(LEG_DEPARTURE_DATE_TYPE, wisetechLeg.getEtd()))
                .arrivalUnloc(wisetechLeg.getDischargePort() != null ? wisetechLeg.getDischargePort().getUnloco() : null)
                .arrivalArrivalDate(parseDateTime(LEG_ARRIVAL_DATE_TYPE, wisetechLeg.getEta()))
                .transshipmentIndicator(sequence != 1)
                .build();
    }

    private Optional<InttraLeg> getFirstLinerLeg(List<InttraLeg> inttraLegs) {
        return inttraLegs.stream()
                .filter(leg -> SharedUtil.LINER.equals(leg.getTransportType()))
                .findFirst();
    }

    private void setCutoffDates(WisetechResponse wisetechSchedule, InttraSchedule inttraSchedule) {
        inttraSchedule.setTerminalCutoff(parseDateTime("Terminal Cutoff", wisetechSchedule.getCtoCutOff()));
        inttraSchedule.setSiCutoff(parseDateTime("SI Cutoff", wisetechSchedule.getDocCutOff()));
        inttraSchedule.setHazBkCutoff(parseDateTime("Haz Cutoff", wisetechSchedule.getHazCutOff()));
        inttraSchedule.setVgmCutoff(parseDateTime("VGM Cutoff", wisetechSchedule.getVgmCutOff()));
        inttraSchedule.setReeferCutoff(parseDateTime("Reefer Cutoff", wisetechSchedule.getReeferCutOff()));
    }

    private LocalDateTime parseDateTime(String dateType, String dateTimeValue) {
        if (StringUtils.isBlank(dateTimeValue)) {
            return null;
        }
        try {

            return LocalDateTime.parse(dateTimeValue, WISETECH_RESPONSE_DATE_FORMATTER);

        } catch (Exception e) {
            log.warn("Could not parse {} with value '{}': {}", dateType, dateTimeValue, e.getMessage());
            return null;
        }
    }
}
