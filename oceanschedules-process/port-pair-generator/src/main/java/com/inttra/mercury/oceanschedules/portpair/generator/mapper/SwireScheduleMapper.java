package com.inttra.mercury.oceanschedules.portpair.generator.mapper;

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
import com.inttra.mercury.oceanschedules.process.common.model.external.swire.Funresponse;
import com.inttra.mercury.oceanschedules.process.common.model.external.swire.SwirePortPair;
import com.inttra.mercury.oceanschedules.process.common.model.external.swire.SwireResponse;
import org.apache.commons.lang3.StringUtils;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class SwireScheduleMapper implements InttraSchedulesMapper {
    private final CarrierConfig swireCarrierConfig;
    private final EnrichmentService enrichmentService;
    public static final String SWIRE_SCAC = "CHVW";
    private static final String ORIGIN_DATE_TYPE = "Origin Departure Date";
    private static final String DESTINATION_DATE_TYPE = "Destination Arrival Date";
    private static final String LEG_DEPARTURE_DATE_TYPE = "Leg Departure Date";
    private static final String LEG_ARRIVAL_DATE_TYPE = "Leg Arrival Date";
    private static final String SWIRE_RESPONSE_DATE_PATTERN = "yyyy-MM-dd HH:mm:ss.S";
    private static final DateTimeFormatter SWIRE_RESPONSE_DATE_FORMATTER = DateTimeFormatter.ofPattern(SWIRE_RESPONSE_DATE_PATTERN);


    @Inject
    public SwireScheduleMapper(PortPairGeneratorConfig config, APIClient client,
                               @Named("swire") CarrierConfig swireCarrierConfig, EnrichmentService enrichmentService) {

        this.swireCarrierConfig = swireCarrierConfig;
        this.enrichmentService = enrichmentService;
    }

    @Override
    public List<String> getScacCodes() {
        return swireCarrierConfig.getScacs();
    }

    @Override
    public Set<InttraSchedule> createInttraSchedules(ExternalAPIResponse externalAPIResponse) {

        SwireResponse carrierResponse = ObjectMapperUtil.fromJsonString(externalAPIResponse.getCarrierAPIResponse(), SwireResponse.class);
        List<Funresponse> swireServices = carrierResponse.getFunresponse();
        if (swireServices != null && !swireServices.isEmpty()) {
            return swireServices
                    .parallelStream()
                    .map(this::createInttraSchedule)
                    .collect(Collectors.toSet());
        }

        return Collections.emptySet();
    }


    private InttraSchedule createInttraSchedule(Funresponse swireSchedule) {
        ArrayList<SwirePortPair> swirePortPairs = swireSchedule.getSwirePortPairs();
        int noOfPortpairs = swirePortPairs.size();
        SwirePortPair firstLinerLeg = getFirstLinerLeg(swirePortPairs);
        InttraSchedule inttraSchedule = InttraSchedule.builder()
                .scac(SWIRE_SCAC)
                .serviceName(firstLinerLeg != null ? firstLinerLeg.getServiceName() : null)
                .vesselName(firstLinerLeg != null ? firstLinerLeg.getVesselName() : null)
                .voyageNumber(firstLinerLeg != null ? firstLinerLeg.getVoyageNumber() : null)
                .imoNumber(firstLinerLeg != null ? firstLinerLeg.getVesselImo() : null)
                .originUnloc(swirePortPairs.get(0) != null ? swirePortPairs.get(0).getPol() : null)
                .originTerminal(swirePortPairs.get(0) != null ? swirePortPairs.get(0).getPolTerminalName() : null)
                .originDepartureDate(SharedUtil.parseDate(ORIGIN_DATE_TYPE, swirePortPairs.get(0) != null ? swirePortPairs.get(0).getEtd() : null, SWIRE_RESPONSE_DATE_FORMATTER))
                .destinationUnloc(swirePortPairs.get(noOfPortpairs - 1) != null ? swirePortPairs.get(noOfPortpairs - 1).getPod() : null)
                .destinationTerminal(swirePortPairs.get(noOfPortpairs - 1) != null ? swirePortPairs.get(noOfPortpairs - 1).getPodTerminalName() : null)
                .destinationArrivalDate(SharedUtil.parseDate(DESTINATION_DATE_TYPE, swirePortPairs.get(noOfPortpairs - 1) != null ? swirePortPairs.get(noOfPortpairs - 1).getEta() : null, SWIRE_RESPONSE_DATE_FORMATTER))
                .legs(createlegs(swireSchedule))
                .build();

        enrichmentService.enrichInttraSchedule(inttraSchedule);
        return inttraSchedule;
    }

    private SwirePortPair getFirstLinerLeg(ArrayList<SwirePortPair> swirePortPairs) {
        return swirePortPairs.stream().filter(swirePortPair -> SharedUtil.MAINLINE.equalsIgnoreCase(swirePortPair.getScheduleType())).findFirst().orElse(null);
    }

    private List<InttraLeg> createlegs(Funresponse swireSchedule) {
        List<SwirePortPair> swirePortPairs = swireSchedule.getSwirePortPairs();
        if (swirePortPairs == null || swirePortPairs.isEmpty()) {
            return null;
        }
        AtomicInteger sequence = new AtomicInteger();
        return swirePortPairs
                .stream()
                .map(swirePortPair -> {
                    sequence.getAndIncrement();
                    return InttraLeg.builder()
                            .sequence(sequence.get())
                            .transportID(swirePortPair.getVesselImo())
                            .serviceName(swirePortPair.getServiceName())
                            .transportType(SharedUtil.MAINLINE.equalsIgnoreCase(swirePortPair.getScheduleType()) ? SharedUtil.LINER : swirePortPair.getScheduleType())
                            .transportName(StringUtils.isNotEmpty(swirePortPair.getVesselName()) ? swirePortPair.getVesselName() : swirePortPair.getScheduleType())
                            .conveyanceNumber(swirePortPair.getVoyageNumber())
                            .departureUnloc(swirePortPair.getPol())
                            .departureTerminal(swirePortPair.getPolTerminalName())
                            .departureDepartureDate(SharedUtil.parseDate(LEG_DEPARTURE_DATE_TYPE, swirePortPair.getEtd(), SWIRE_RESPONSE_DATE_FORMATTER))
                            .arrivalUnloc(swirePortPair.getPod())
                            .arrivalTerminal(swirePortPair.getPodTerminalName())
                            .arrivalArrivalDate(SharedUtil.parseDate(LEG_ARRIVAL_DATE_TYPE, swirePortPair.getEta(), SWIRE_RESPONSE_DATE_FORMATTER))
                            .transshipmentIndicator(sequence.get() != 1)
                            .build();
                })
                .collect(Collectors.toList());
    }
}
