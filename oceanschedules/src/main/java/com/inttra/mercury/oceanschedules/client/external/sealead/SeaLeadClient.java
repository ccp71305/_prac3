package com.inttra.mercury.oceanschedules.client.external.sealead;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.external.sealead.model.LegResult;
import com.inttra.mercury.oceanschedules.client.external.sealead.model.Results;
import com.inttra.mercury.oceanschedules.client.external.sealead.model.SeaLeadResponse;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.persistence.cache.RealTimeCacheDao;
import com.inttra.mercury.oceanschedules.util.SearchDateType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.*;
import static com.inttra.mercury.oceanschedules.util.SharedUtil.parseDate;

import com.inttra.mercury.oceanschedules.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.model.InttraLeg;

@Singleton
@Slf4j
public class SeaLeadClient extends ExternalClient<SeaLeadResponse> {
    public static final String PAYLOAD = "_PAYLOAD";
    private static final GenericType<SeaLeadResponse> responseType = new GenericType<SeaLeadResponse>() {
    };
    public static final String SEALEAD_SCAC = "SJHH";
    private static final String ORIGIN_DATE_TYPE = "Origin Departure Date";
    private static final String DESTINATION_DATE_TYPE = "Destination Arrival Date";
    private static final String LEG_DEPARTURE_DATE_TYPE = "Leg Departure Date";
    private static final String LEG_ARRIVAL_DATE_TYPE = "Leg Arrival Date";
    public static final String SEALEAD_FILTER = "$filter";
    public static final String SEALEAD_FORMAT = "$format";
    private static final String SEALEAD_FORMAT_VALUE = "json";
    public static final String SEALEAD_EXPAND = "$expand";
    private static final String SEALEAD_EXPAND_VALUE = "ScheduleToLeg";
    public static final String SEALEAD_SAP_CLIENT = "sap-client";
    private static final String SEALEAD_SAP_CLIENT_VALUE = "500";
    private static final String dateFormatter = "T00:00:00'";
    private static final DateTimeFormatter SEALEAD_RESPONSE_DATE_TYPE = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final DateTimeFormatter SEALEAD_RESPONSE_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final ObjectMapper mapper = new ObjectMapper();


    @Inject
    public SeaLeadClient(@Named(SEALEAD_DEF_KEY) ExternalServiceDefinition externalServiceDefinition,
                       Client client,
                       ElasticSearchClient elasticSearchClient, RealTimeCacheDao realTimeCacheDao) {
        super(externalServiceDefinition, client, elasticSearchClient, realTimeCacheDao);
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
    }

    @Override
    protected MultivaluedMap<String, Object> mapInputQueryParamsToCarrierRequestQueryParams(Map<String, Object> inputQueryParam) {
        MultivaluedMap<String, Object> seaLeadRequest = new MultivaluedHashMap<>();
        StringBuilder filter = new StringBuilder(String.format("Originunloc eq '%s' and Destinationunloc eq '%s'",inputQueryParam.get(ORIGIN_PORT).toString(), inputQueryParam.get(DESTINATION_PORT).toString()));
        setSeaLeadRequestDate(filter, inputQueryParam);
        seaLeadRequest.add(SEALEAD_FILTER, filter);
        seaLeadRequest.add(SEALEAD_FORMAT,SEALEAD_FORMAT_VALUE);
        seaLeadRequest.add(SEALEAD_EXPAND, SEALEAD_EXPAND_VALUE);
        seaLeadRequest.add(SEALEAD_SAP_CLIENT, SEALEAD_SAP_CLIENT_VALUE);
        return seaLeadRequest;
    }
    private void setSeaLeadRequestDate(StringBuilder filter, Map<String, Object> inputQueryParam) {
        if (SearchDateType.ByDepartureDate.name().equalsIgnoreCase( (String)inputQueryParam.get(SEARCH_DATE_TYPE))) {
            filter.append(String.format(" and Origindeparturedate eq '%s"+dateFormatter, inputQueryParam.get(SEARCH_DATE)));
        } else {
            filter.append(String.format(" and Destinationarrivaldate eq '%s"+dateFormatter, inputQueryParam.get(SEARCH_DATE)));
        }
    }
    @Override
    protected GenericType<SeaLeadResponse> getResponseType() {
        return responseType;
    }


    @Override
    protected List<InttraSchedule> mapCarrierResponseToSchedules(SeaLeadResponse carrierResponse) {
        if (carrierResponse == null) {
            return Collections.emptyList();
        }
        List<Results> sealeadResults = carrierResponse.getSchedules()!=null?carrierResponse.getSchedules().getResults():null;
        if (sealeadResults == null || sealeadResults.isEmpty()) {
            return Collections.emptyList();
        }

        return sealeadResults
                .parallelStream()
                .map(this::createInttraSchedule)
                .collect(Collectors.toList());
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
                            .departureDate(parseDate(LEG_DEPARTURE_DATE_TYPE, formatDate(legResult.getDepartureDate()), SEALEAD_RESPONSE_DATE_FORMATTER))
                            .arrivalUnloc(legResult.getArrivalunloc())
                            .arrivalTerminal(legResult.getArrivalTerminal())
                            .arrivalDate(parseDate(LEG_ARRIVAL_DATE_TYPE, formatDate(legResult.getArrivalDate()), SEALEAD_RESPONSE_DATE_FORMATTER))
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