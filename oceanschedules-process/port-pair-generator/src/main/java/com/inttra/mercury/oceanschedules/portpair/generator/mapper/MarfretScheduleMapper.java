package com.inttra.mercury.oceanschedules.portpair.generator.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.portpair.generator.config.CarrierConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.config.PortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.mapper.service.EnrichmentService;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.APIClient;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.InttraLeg;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.external.marfret.*;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Singleton
@Slf4j
public class MarfretScheduleMapper implements InttraSchedulesMapper {
    public static final String LINER = "Liner";
    public static final String OCEAN_VESSEL = "Ocean Vessel";

    private static final String MF_RESPONSE_DATE_PATTERN = "yyyy-MM-dd HH:mm:ss";
    private static final DateTimeFormatter MF_RESPONSE_DATE_FORMATTER = DateTimeFormatter.ofPattern(MF_RESPONSE_DATE_PATTERN);

    private static final String MF_SCAC = "MFUS";
    private static final String ORIGIN_DATE_TYPE = MF_SCAC + " Origin Departure Date";
    private static final String DESTINATION_DATE_TYPE = MF_SCAC + " Destination Arrival Date";
    private static final String TERMINAL_CUTOFF_DATE_TYPE = MF_SCAC + " Terminal Cutoff Date";
    private static final String BK_CUTOFF_DATE_TYPE = MF_SCAC + " Booking Cutoff Date";
    private static final String SI_CUTOFF_DATE_TYPE = MF_SCAC + " SI Cutoff Date";
    private static final String HZ_BK_CUTOFF_DATE_TYPE = MF_SCAC + " Hazardous BK Cutoff Date";
    private static final String VGM_CUTOFF_DATE_TYPE = MF_SCAC + " VGM Cutoff Date";
    private static final String REEFER_CUTOFF_DATE_TYPE = MF_SCAC + " Reefer Cutoff Date";
    private static final String LEG_DEPARTURE_DATE_TYPE = MF_SCAC + " Leg Departure Date";
    private static final String LEG_ARRIVAL_DATE_TYPE = MF_SCAC + " Leg Arrival Date";

    private final CarrierConfig marfretCarrierConfig;
    private final EnrichmentService enrichmentService;

    @Inject
    public MarfretScheduleMapper(PortPairGeneratorConfig config, APIClient client,
                             @Named("marfret") CarrierConfig marfretCarrierConfig, EnrichmentService enrichmentService) {

        this.marfretCarrierConfig = marfretCarrierConfig;
        this.enrichmentService = enrichmentService;
    }

    @Override
    public List<String> getScacCodes() {
        return marfretCarrierConfig.getScacs();
    }

    @Override
    public Set<InttraSchedule> createInttraSchedules(ExternalAPIResponse externalAPIResponse) {
        List<MarfretSchedule> marfretSchedules = ObjectMapperUtil.fromJsonArrayString(
                externalAPIResponse.getCarrierAPIResponse(),
                new TypeReference<List<MarfretSchedule>>() {}
        );

        if (marfretSchedules == null || marfretSchedules.isEmpty()) {
            return Collections.emptySet();
        }
        return marfretSchedules
                .parallelStream()
                .map(this::createInttraSchedule)
                .collect(Collectors.toSet());
    }


    private InttraSchedule createInttraSchedule(MarfretSchedule mfSchedule) {
        InttraSchedule inttraSchedule =  InttraSchedule.builder()
                .scac(MF_SCAC)
                .serviceName(mfSchedule.getServiceName())
                .vesselName(mfSchedule.getVesselName())
                .voyageNumber(mfSchedule.getVoyageNumber())
                .imoNumber(mfSchedule.getImoNumber())

                .originUnloc(mfSchedule.getOriginUnloc())
                .originTerminal(mfSchedule.getOriginTerminal())
                .originDepartureDate(parseDate(ORIGIN_DATE_TYPE, mfSchedule.getOriginDepartureDate(), MF_RESPONSE_DATE_FORMATTER))

                .destinationUnloc(mfSchedule.getDestinationUnloc())
                .destinationTerminal(mfSchedule.getDestinationTerminal())
                .destinationArrivalDate(parseDate(DESTINATION_DATE_TYPE, mfSchedule.getDestinationArrivalDate(), MF_RESPONSE_DATE_FORMATTER))

                .terminalCutoff(parseDate(TERMINAL_CUTOFF_DATE_TYPE, mfSchedule.getTerminalCutoff(), MF_RESPONSE_DATE_FORMATTER))
                .bkCutoff(parseDate(BK_CUTOFF_DATE_TYPE, mfSchedule.getBkCutoff(), MF_RESPONSE_DATE_FORMATTER))
                .siCutoff(parseDate(SI_CUTOFF_DATE_TYPE, mfSchedule.getSiCutoff(), MF_RESPONSE_DATE_FORMATTER))
                .hazBkCutoff(parseDate(HZ_BK_CUTOFF_DATE_TYPE, mfSchedule.getHazBkCutoff(), MF_RESPONSE_DATE_FORMATTER))
                .vgmCutoff(parseDate(VGM_CUTOFF_DATE_TYPE, mfSchedule.getVgmCutoff(), MF_RESPONSE_DATE_FORMATTER))
                .reeferCutoff(parseDate(REEFER_CUTOFF_DATE_TYPE, mfSchedule.getReeferCutoff(), MF_RESPONSE_DATE_FORMATTER))
                .legs(createlegs(mfSchedule))
                .build();

        enrichmentService.enrichInttraSchedule(inttraSchedule);
        return inttraSchedule;
    }

    private List<InttraLeg> createlegs(MarfretSchedule mfSchedule) {
        List<MarfretLeg> marfretLegs = mfSchedule.getLegs();
        if ( marfretLegs == null || marfretLegs.isEmpty()) {
            return null;
        }
        return marfretLegs
                .stream()
                .map(mfLeg ->{
                    return InttraLeg.builder()
                            .sequence(mfLeg.getSequence())
                            .transportID(mfLeg.getTransportID())
                            .serviceName(mfLeg.getServiceName())
                            .transportType(OCEAN_VESSEL.equalsIgnoreCase(mfLeg.getTransportType())?LINER:mfLeg.getTransportType())
                            .transportName(mfLeg.getTransportName())
                            .conveyanceNumber(mfLeg.getConveyanceNumber())
                            .departureUnloc(mfLeg.getDepartureUnloc())
                            .departureTerminal(mfLeg.getDepartureTerminal())
                            .departureDepartureDate(parseDate(LEG_DEPARTURE_DATE_TYPE, mfLeg.getDepartureDate(), MF_RESPONSE_DATE_FORMATTER))
                            .arrivalUnloc(mfLeg.getArrivalUnloc())
                            .arrivalTerminal(mfLeg.getArrivalTerminal())
                            .arrivalArrivalDate(parseDate(LEG_ARRIVAL_DATE_TYPE, mfLeg.getArrivalDate(), MF_RESPONSE_DATE_FORMATTER))
                            .transshipmentIndicator(mfLeg.getSequence()!=1)
                            .build();
                })
                .collect(Collectors.toList());
    }
    public static LocalDateTime parseDate(String dateType, String dateValue, DateTimeFormatter formatter) {
        if (Strings.isNullOrEmpty(dateValue)) {
            return null;
        }
        try {
            return LocalDateTime.parse(dateValue, formatter);
        } catch (Exception e) {
            log.warn("Could not parse date type \"{}\" due to {}", dateType, e.getMessage());
            return null;
        }
    }
}