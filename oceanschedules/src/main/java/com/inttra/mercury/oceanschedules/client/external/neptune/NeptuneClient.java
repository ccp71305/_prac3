package com.inttra.mercury.oceanschedules.client.external.neptune;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.neptune.model.Funresponse;
import com.inttra.mercury.oceanschedules.client.external.neptune.model.NeptunePortPair;
import com.inttra.mercury.oceanschedules.client.external.neptune.model.NeptuneRequest;
import com.inttra.mercury.oceanschedules.client.external.neptune.model.NeptuneResponse;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.persistence.cache.RealTimeCacheDao;
import lombok.extern.slf4j.Slf4j;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import org.apache.commons.lang3.StringUtils;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.*;

@Singleton
@Slf4j
public class NeptuneClient extends ExternalClient<NeptuneResponse> {
    public static final String PAYLOAD = "_PAYLOAD";
    private static final GenericType<NeptuneResponse> responseType = new GenericType<NeptuneResponse>() {
    };
    private static final String NEPTUNE_RESPONSE_DATE_PATTERN = "yyyy-MM-dd HH:mm:ss.S";
    private static final DateTimeFormatter NEPTUNE_RESPONSE_DATE_FORMATTER = DateTimeFormatter.ofPattern(NEPTUNE_RESPONSE_DATE_PATTERN);
    private static final DateTimeFormatter INTTRA_INPUT_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final String NEPTUNE_SCAC = "NPDT";

    private static final String LINER = "Liner";
    private static final String MAINLINE = "Mainline";
    private static final String DEFAULTIMONUMBER = "9999999";
    private final ObjectMapper mapper = new ObjectMapper();


    @Inject
    public NeptuneClient(@Named(NEPTUNE_DEF_KEY) ExternalServiceDefinition externalServiceDefinition,
                         Client client,
                         ElasticSearchClient elasticSearchClient, RealTimeCacheDao realTimeCacheDao) {
        super(externalServiceDefinition, client, elasticSearchClient, realTimeCacheDao);
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
    }

    @Override
    protected MultivaluedMap<String, Object> mapInputQueryParamsToCarrierRequestQueryParams(Map<String, Object> inputQueryParam) {
        MultivaluedMap<String, Object> paramMap = new MultivaluedHashMap<>(1);
        NeptuneRequest neptuneRequest = new NeptuneRequest();
        neptuneRequest.setMode("portpair");
        neptuneRequest.setService("");
        neptuneRequest.setVessel("");
        neptuneRequest.setOrigin(inputQueryParam.get(ORIGIN_PORT).toString());
        neptuneRequest.setDelivery(inputQueryParam.get(DESTINATION_PORT).toString());
        neptuneRequest.setType("");
        setNeptuneRequestDate(neptuneRequest, inputQueryParam);
        JsonNode valuesNode = mapper.valueToTree(neptuneRequest);
        JsonNode jsonData = mapper.createObjectNode().set("values", valuesNode);
        paramMap.add(NEPTUNE_SCAC + PAYLOAD, jsonData);
        return paramMap;
    }

    @Override
    protected List<InttraSchedule> mapCarrierResponseToSchedules(NeptuneResponse carrierResponse) {

        if (carrierResponse == null || carrierResponse.getFunresponse() == null || carrierResponse.getFunresponse().isEmpty()) {
            return Collections.emptyList();
        }
        return carrierResponse.getFunresponse()
                .parallelStream()
                .map(this::createInttraSchedule)
                .collect(Collectors.toList());
    }

    private LocalDateTime parseNeptuneDate(String dateStr) {
        if (StringUtils.isBlank(dateStr)) {
            log.warn("Date string is blank or null: [{}]", dateStr);
            return null;
        }
        try {
            return LocalDateTime.parse(dateStr, NEPTUNE_RESPONSE_DATE_FORMATTER);
        } catch (Exception e) {
            log.error("Failed to parse Neptune date [{}]: {}", dateStr, e.getMessage());
            return null;
        }
    }

    private InttraSchedule createInttraSchedule(Funresponse neptuneSchedule) {
        List<InttraLeg> inttraLegs = createlegs(neptuneSchedule);
        InttraSchedule inttraSchedule = InttraSchedule.builder()
                .scac(NEPTUNE_SCAC)
                .serviceName(neptuneSchedule.getServiceName())
                .vesselName(neptuneSchedule.getVesselName())
                .voyageNumber((neptuneSchedule.getVoyageNumber() != null ? neptuneSchedule.getVoyageNumber() : "") + (neptuneSchedule.getBound() != null ? neptuneSchedule.getBound() : ""))
                .imoNumber(StringUtils.isNotBlank(neptuneSchedule.getVesselImo()) ? neptuneSchedule.getVesselImo() : DEFAULTIMONUMBER)
                .originUnloc(neptuneSchedule.getOrigin())
                .destinationUnloc(neptuneSchedule.getDelivery())
                .originDepartureDate(parseNeptuneDate(neptuneSchedule.getEtd()))
                .destinationArrivalDate(parseNeptuneDate(neptuneSchedule.getEta()))
                .legs(inttraLegs)
                .build();

        if (inttraSchedule.getLegs() != null && inttraSchedule.getLegs().size() > 1) {
            inttraSchedule.setScheduleType(TRANSSHIPMENT);
        } else {
            inttraSchedule.setScheduleType(DIRECT);
            inttraSchedule.setLegs(null);
        }
        return inttraSchedule;
    }

    private List<InttraLeg> createlegs(Funresponse neptuneSchedules) {
        List<NeptunePortPair> portPairs = neptuneSchedules.getNeptunePortPairs();
        if (portPairs == null || portPairs.isEmpty()) {
            return null;
        }
        AtomicInteger sequence = new AtomicInteger();
        return portPairs
                .stream()
                .map(portPair -> {
                    boolean isLiner = MAINLINE.equalsIgnoreCase(portPair.getScheduleType());
                    sequence.getAndIncrement();
                    return InttraLeg.builder()
                            .sequence(sequence.get())
                            .transportID(StringUtils.isNotBlank(portPair.getVesselImo()) ? portPair.getVesselImo() : (isLiner ? DEFAULTIMONUMBER : null))
                            .serviceName(portPair.getServiceName())
                            .transportType(isLiner ? LINER : portPair.getScheduleType())
                            .transportName(isLiner ? portPair.getVesselName() : portPair.getScheduleType())
                            .conveyanceNumber((portPair.getVoyageNumber() != null ? portPair.getVoyageNumber() : "") + (portPair.getBound() != null ? portPair.getBound() : ""))
                            .departureUnloc(portPair.getPol())
                            .departureTerminal(portPair.getPolTerminalName())
                            .departureDate(parseNeptuneDate(portPair.getEtd()))
                            .arrivalUnloc(portPair.getPod())
                            .arrivalTerminal(portPair.getPodTerminalName())
                            .arrivalDate(parseNeptuneDate(portPair.getEta()))
                            .transshipmentIndicator(sequence.get() != 1)
                            .build();
                })
                .collect(Collectors.toList());
    }

    public void setNeptuneRequestDate(NeptuneRequest values, Map<String, Object> inputQueryParam) {
        values.setFromdate(inputQueryParam.get(SEARCH_DATE).toString());
        LocalDate fromDate = LocalDate.parse((String) inputQueryParam.get(SEARCH_DATE), INTTRA_INPUT_DATE_FORMATTER);
        Integer weeksOut = (Integer) inputQueryParam.get(WEEKS_OUT);
        int days = weeksOut * 7;
        LocalDate toDate = fromDate.plusDays(days);

        values.setTodate(toDate.toString());
    }

    @Override
    protected GenericType<NeptuneResponse> getResponseType() {
        return responseType;
    }
}
