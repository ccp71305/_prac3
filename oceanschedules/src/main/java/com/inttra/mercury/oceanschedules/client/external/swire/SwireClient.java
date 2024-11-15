package com.inttra.mercury.oceanschedules.client.external.swire;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.swire.model.*;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.persistence.cache.RealTimeCacheDao;
import com.inttra.mercury.oceanschedules.util.SearchDateType;
import lombok.extern.slf4j.Slf4j;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import org.apache.commons.lang3.StringUtils;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.*;
import static com.inttra.mercury.oceanschedules.util.SharedUtil.parseDate;

@Singleton
@Slf4j
public class SwireClient extends ExternalClient<SwireResponse> {
    public static final String PAYLOAD = "_PAYLOAD";
    private static final GenericType<SwireResponse> responseType = new GenericType<SwireResponse>() {
    };
    private static final String SWIRE_RESPONSE_DATE_PATTERN = "yyyy-MM-dd HH:mm:ss.S";
    private static final DateTimeFormatter SWIRE_RESPONSE_DATE_FORMATTER = DateTimeFormatter.ofPattern(SWIRE_RESPONSE_DATE_PATTERN);
    public static final String SWIRE_SCAC = "CHVW";

    private static final String ORIGIN_DATE_TYPE = "Origin Departure Date";
    private static final String DESTINATION_DATE_TYPE = "Destination Arrival Date";
    private static final String LEG_DEPARTURE_DATE_TYPE = "Leg Departure Date";
    private static final String LEG_ARRIVAL_DATE_TYPE = "Leg Arrival Date";

    private static final DateTimeFormatter INTTRA_INPUT_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

   private final  ObjectMapper mapper = new ObjectMapper();


    @Inject
    public SwireClient(@Named(SWIRE_DEF_KEY) ExternalServiceDefinition externalServiceDefinition,
                       Client client,
                       ElasticSearchClient elasticSearchClient, RealTimeCacheDao realTimeCacheDao) {
        super(externalServiceDefinition, client, elasticSearchClient, realTimeCacheDao);
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
    }

    @Override
    protected MultivaluedMap<String, Object> mapInputQueryParamsToCarrierRequestQueryParams(Map<String, Object> inputQueryParam) {
        MultivaluedMap<String, Object> paramMap = new MultivaluedHashMap<>(1);
        SwireRequest swireRequest = new SwireRequest();
        swireRequest.setMode("portpair");
        swireRequest.setOrigin(inputQueryParam.get(ORIGIN_PORT).toString());
        swireRequest.setDelivery(inputQueryParam.get(DESTINATION_PORT).toString());
        setSwireRequestDate(swireRequest, inputQueryParam);
        JsonNode valuesNode = mapper.valueToTree(swireRequest);
        JsonNode jsonData = mapper.createObjectNode().set("values", valuesNode);
        paramMap.add(SWIRE_SCAC+ PAYLOAD, jsonData);
        return paramMap;
    }
    public void setSwireRequestDate(SwireRequest values, Map<String, Object> inputQueryParam) {
        values.setFromdate(inputQueryParam.get(SEARCH_DATE).toString());
        LocalDate fromDate = LocalDate.parse((String) inputQueryParam.get(SEARCH_DATE), INTTRA_INPUT_DATE_FORMATTER);
        Integer weeksOut = (Integer) inputQueryParam.get(WEEKS_OUT);
        int days = weeksOut * 7;
        LocalDate toDate = fromDate.plusDays(days);

        values.setTodate(toDate.toString());
    }
    @Override
    protected GenericType<SwireResponse> getResponseType() {
        return responseType;
    }


    @Override
    protected List<InttraSchedule> mapCarrierResponseToSchedules(SwireResponse carrierResponse) {
        if (carrierResponse == null) {
            return Collections.emptyList();
        }
        List<Funresponse> swireServices = carrierResponse.getFunresponse();
        if (swireServices == null || swireServices.isEmpty()) {
            return Collections.emptyList();
        }


        return swireServices
                .parallelStream()
                .map(this::createInttraSchedule)
                .collect(Collectors.toList());
    }

    private InttraSchedule createInttraSchedule(Funresponse swireSchedule) {
        ArrayList<SwirePortPair> swirePortPairs = swireSchedule.getSwirePortPairs();
        int noOfPortpairs = swirePortPairs.size();
        SwirePortPair firstLinerLeg= getFirstLinerLeg(swirePortPairs);
        InttraSchedule inttraSchedule = InttraSchedule.builder()
                .scac(SWIRE_SCAC)
                .serviceName(firstLinerLeg!=null?firstLinerLeg.getServiceName():null)
                .vesselName(firstLinerLeg !=null ?firstLinerLeg.getVesselName():null)
                .voyageNumber(firstLinerLeg!=null ?firstLinerLeg.getVoyageNumber():null)
                .imoNumber(firstLinerLeg!=null?firstLinerLeg.getVesselImo():null)
                .originUnloc(swirePortPairs.get(0) !=null? swirePortPairs.get(0).getPol():null)
                .originTerminal(swirePortPairs.get(0) !=null ? swirePortPairs.get(0).getPolTerminalName(): null)
                .originDepartureDate(parseDate(ORIGIN_DATE_TYPE, swirePortPairs.get(0) !=null? swirePortPairs.get(0).getEtd():null, SWIRE_RESPONSE_DATE_FORMATTER))
                .destinationUnloc(swirePortPairs.get(noOfPortpairs - 1)!= null ? swirePortPairs.get(noOfPortpairs - 1).getPod():null)
                .destinationTerminal(swirePortPairs.get(noOfPortpairs - 1)!= null ? swirePortPairs.get(noOfPortpairs - 1).getPodTerminalName():null)
                .destinationArrivalDate(parseDate(DESTINATION_DATE_TYPE, swirePortPairs.get(noOfPortpairs - 1)!= null ? swirePortPairs.get(noOfPortpairs - 1).getEta():null, SWIRE_RESPONSE_DATE_FORMATTER))
                .legs(createlegs(swireSchedule))
                .build();

        if (inttraSchedule.getLegs() != null && inttraSchedule.getLegs().size() > 1) {
            inttraSchedule.setScheduleType(TRANSSHIPMENT);
        } else {
            inttraSchedule.setScheduleType(DIRECT);
            inttraSchedule.setLegs(null);
        }
        return inttraSchedule;
    }

    private SwirePortPair getFirstLinerLeg(ArrayList<SwirePortPair> swirePortPairs) {
        return swirePortPairs.stream().filter(swirePortPair -> MAINLINE.equalsIgnoreCase(swirePortPair.getScheduleType())).findFirst().orElse(null);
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
                            .transportType(MAINLINE.equalsIgnoreCase(swirePortPair.getScheduleType()) ? LINER : swirePortPair.getScheduleType())
                            .transportName(StringUtils.isNotEmpty(swirePortPair.getVesselName())?swirePortPair.getVesselName():swirePortPair.getScheduleType())
                            .conveyanceNumber(swirePortPair.getVoyageNumber())
                            .departureUnloc(swirePortPair.getPol())
                            .departureTerminal(swirePortPair.getPolTerminalName())
                            .departureDate(parseDate(LEG_DEPARTURE_DATE_TYPE, swirePortPair.getEtd(), SWIRE_RESPONSE_DATE_FORMATTER))
                            .arrivalUnloc(swirePortPair.getPod())
                            .arrivalTerminal(swirePortPair.getPodTerminalName())
                            .arrivalDate(parseDate(LEG_ARRIVAL_DATE_TYPE, swirePortPair.getEta(), SWIRE_RESPONSE_DATE_FORMATTER))
                            .transshipmentIndicator(sequence.get() != 1)
                            .build();
                })
                .collect(Collectors.toList());
    }

}