package com.inttra.mercury.oceanschedules.portpair.generator.mapper;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.portpair.generator.config.CarrierConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.config.PortPairGeneratorConfig;
import com.inttra.mercury.oceanschedules.portpair.generator.mapper.service.EnrichmentService;
import com.inttra.mercury.oceanschedules.portpair.generator.networkservices.APIClient;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.model.ExternalAPIResponse;
import com.inttra.mercury.oceanschedules.process.common.model.InttraLeg;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.external.sealead.LegResult;
import com.inttra.mercury.oceanschedules.process.common.model.external.sealead.Results;
import com.inttra.mercury.oceanschedules.process.common.model.external.sealead.SeaLeadResponse;
import org.apache.commons.lang3.StringUtils;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.process.common.SharedUtil.*;

public class SealeadScheduleMapper implements InttraSchedulesMapper {

    private final CarrierConfig sealeadCarrierConfig;
    private final EnrichmentService enrichmentService;

    public static final String SEALEAD_SCAC = "SJHH";
    private static final String ORIGIN_DATE_TYPE = "Origin Departure Date";
    private static final String DESTINATION_DATE_TYPE = "Destination Arrival Date";
    private static final String LEG_DEPARTURE_DATE_TYPE = "Leg Departure Date";
    private static final String LEG_ARRIVAL_DATE_TYPE = "Leg Arrival Date";
    private static final DateTimeFormatter SEALEAD_RESPONSE_DATE_TYPE = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final DateTimeFormatter SEALEAD_RESPONSE_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Inject
    public SealeadScheduleMapper(PortPairGeneratorConfig config, APIClient client,
                                 @Named("sealead") CarrierConfig sealeadCarrierConfig, EnrichmentService enrichmentService) {

        this.sealeadCarrierConfig = sealeadCarrierConfig;
        this.enrichmentService = enrichmentService;
    }

    @Override
    public List<String> getScacCodes() {
        return sealeadCarrierConfig.getScacs();
    }

    @Override
    public Set<InttraSchedule> createInttraSchedules(ExternalAPIResponse externalAPIResponse) {

        SeaLeadResponse sealeadResponse = ObjectMapperUtil.fromJsonString(externalAPIResponse.getCarrierAPIResponse(), SeaLeadResponse.class);
        if (sealeadResponse != null && sealeadResponse.getSchedules() != null && !sealeadResponse.getSchedules().getResults().isEmpty()) {
            return sealeadResponse.getSchedules().getResults()
                    .parallelStream()
                    .map(this::createInttraSchedule)
                    .collect(Collectors.toSet());
        }
        return Collections.emptySet();
    }
    private InttraSchedule createInttraSchedule(Results result){

        List<LegResult> legResults = result.getScheduleToLeg()!=null?result.getScheduleToLeg().getLegResults():Collections.emptyList();
        Optional<Results> results = Optional.ofNullable(result);

        InttraSchedule inttraSchedule = (legResults==null || legResults.isEmpty())?createInttraScheduleForDirectSchedules(result):createInttraScheduleForTransshipmentSchedules(result);
        inttraSchedule.setScac(SEALEAD_SCAC);
        inttraSchedule.setBkCutoff((parseDate(DESTINATION_DATE_TYPE, formatDate(results.map(Results::getBkCutoff).orElse(null)), SEALEAD_RESPONSE_DATE_FORMATTER)));
        inttraSchedule.setEstimatedTerminalCutoff(parseDate(DESTINATION_DATE_TYPE, formatDate(results.map(Results::getEstimatedTerminalCutoff).orElse(null)), SEALEAD_RESPONSE_DATE_FORMATTER));
        inttraSchedule.setHazBkCutoff(parseDate(DESTINATION_DATE_TYPE, formatDate(results.map(Results::getHazbkCutoff).orElse(null)), SEALEAD_RESPONSE_DATE_FORMATTER));
        inttraSchedule.setReeferCutoff(parseDate(DESTINATION_DATE_TYPE, formatDate(results.map(Results::getReeferCutoff).orElse(null)), SEALEAD_RESPONSE_DATE_FORMATTER));
        inttraSchedule.setSiCutoff(parseDate(DESTINATION_DATE_TYPE, formatDate(results.map(Results::getSiCutoff).orElse(null)), SEALEAD_RESPONSE_DATE_FORMATTER));
        inttraSchedule.setTerminalCutoff(parseDate(DESTINATION_DATE_TYPE, formatDate(results.map(Results::getTerminalCutoff).orElse(null)), SEALEAD_RESPONSE_DATE_FORMATTER));
        inttraSchedule.setVgmCutoff(parseDate(DESTINATION_DATE_TYPE, formatDate(results.map(Results::getVgmCutoff).orElse(null)), SEALEAD_RESPONSE_DATE_FORMATTER));
        enrichmentService.enrichInttraSchedule(inttraSchedule);
        return inttraSchedule;
    }
    private InttraSchedule createInttraScheduleForDirectSchedules(Results result){
        Optional<Results> results = Optional.ofNullable(result);
        InttraSchedule inttraSchedule = InttraSchedule.builder()
                .serviceName(results.map(Results::getServiceName).orElse(null))
                .vesselName(results.map(Results::getVesselName).orElse(null))
                .voyageNumber(results.map(Results::getVoyageNumber).orElse(null))
                .imoNumber(results.map(Results::getImoNumber).orElse(null))
                .originUnloc(results.map(Results::getOriginunloc).orElse(null))
                .originTerminal(results.map(Results::getOriginTerminal).orElse(null))
                .originDepartureDate(parseDate(DESTINATION_DATE_TYPE, formatDate(results.map(Results::getOriginDepartureDate).orElse(null)), SEALEAD_RESPONSE_DATE_FORMATTER))
                .destinationUnloc(results.map(Results::getDestinationunloc).orElse(null))
                .destinationTerminal(results.map(Results::getDestinationTerminal).orElse(null))
                .destinationArrivalDate(parseDate(DESTINATION_DATE_TYPE, formatDate(results.map(Results::getDestinationArrivalDate).orElse(null)), SEALEAD_RESPONSE_DATE_FORMATTER))
                .scheduleType(DIRECT)
                .legs(null)
                .build();
        return inttraSchedule;
    }
    private InttraSchedule createInttraScheduleForTransshipmentSchedules(Results result){
        List<LegResult> legResults = result.getScheduleToLeg()!=null?result.getScheduleToLeg().getLegResults():Collections.emptyList();
        int noOfLegs = legResults.size();
        Optional<LegResult> firstLeg = Optional.ofNullable(legResults.get(0));
        Optional<LegResult> lastLeg = Optional.ofNullable(legResults.get(noOfLegs-1));
        Optional<Results> results = Optional.ofNullable(result);

        InttraSchedule inttraSchedule = InttraSchedule.builder()
                .serviceName(firstLeg.map(LegResult::getServiceName).orElse(null))
                .vesselName(firstLeg.map(LegResult::getVesselName).orElse(null))
                .voyageNumber(firstLeg.map(LegResult::getVoyageNumber).orElse(null))
                .imoNumber(firstLeg.map(LegResult::getImoNumber).orElse(null))
                .originUnloc(firstLeg.map(LegResult::getDepartureunloc).orElse(null))
                .originTerminal(firstLeg.map(LegResult::getDepartureTerminal).orElse(null))
                .originDepartureDate(parseDate(DESTINATION_DATE_TYPE, formatDate(firstLeg.map(LegResult::getDepartureDate).orElse(null)), SEALEAD_RESPONSE_DATE_FORMATTER))
                .destinationUnloc(lastLeg.map(LegResult::getArrivalunloc).orElse(null))
                .destinationTerminal(lastLeg.map(LegResult::getArrivalTerminal).orElse(null))
                .destinationArrivalDate(parseDate(DESTINATION_DATE_TYPE, formatDate(lastLeg.map(LegResult::getArrivalDate).orElse(null)), SEALEAD_RESPONSE_DATE_FORMATTER))
                .scheduleType(TRANSSHIPMENT)
                .legs(createlegs(result))
                .build();
        return inttraSchedule;
    }
    private List<InttraLeg> createlegs(Results results) {
        List<LegResult> legResults = results.getScheduleToLeg()!=null?results.getScheduleToLeg().getLegResults():null;
        if (legResults == null || legResults.isEmpty()) {
            return null;
        }
        AtomicInteger sequence = new AtomicInteger();
        return legResults
                .stream()
                .map(legResult -> {
                    sequence.getAndIncrement();
                    return InttraLeg.builder()
                            .sequence(sequence.get())
                            .transportID(legResult.getImoNumber())
                            .serviceName(legResult.getServiceName())
                            .transportType(LINER)
                            .transportName(StringUtils.isNotEmpty(legResult.getVesselName())?legResult.getVesselName():null)
                            .conveyanceNumber(legResult.getVoyageNumber())
                            .departureUnloc(legResult.getDepartureunloc())
                            .departureTerminal(legResult.getDepartureTerminal())
                            .departureDepartureDate(parseDate(LEG_DEPARTURE_DATE_TYPE, formatDate(legResult.getDepartureDate()), SEALEAD_RESPONSE_DATE_FORMATTER))
                            .arrivalUnloc(legResult.getArrivalunloc())
                            .arrivalTerminal(legResult.getArrivalTerminal())
                            .arrivalArrivalDate(parseDate(LEG_ARRIVAL_DATE_TYPE, formatDate(legResult.getArrivalDate()), SEALEAD_RESPONSE_DATE_FORMATTER))
                            .transshipmentIndicator(sequence.get() != 1)
                            .build();
                })
                .collect(Collectors.toList());
    }
    private String formatDate(String date) {
        if (StringUtils.isNotEmpty(date)) {
            return SEALEAD_RESPONSE_DATE_FORMATTER.format(SEALEAD_RESPONSE_DATE_TYPE.parse(StringUtils.trim(date)));
        } else {
            return null;
        }
    }

}
