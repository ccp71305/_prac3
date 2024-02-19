package com.inttra.mercury.oceanschedules.client.external.one;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.one.auth.OneAuthClient;
import com.inttra.mercury.oceanschedules.client.external.one.auth.model.OneToken;
import com.inttra.mercury.oceanschedules.client.external.one.model.Leg;
import com.inttra.mercury.oceanschedules.client.external.one.model.Schedule;
import com.inttra.mercury.oceanschedules.client.external.one.model.VslSkd;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.persistence.cache.RealTimeCacheDao;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.DESTINATION_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.DIRECT_ONLY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ONE_DEF_KEY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ORIGIN_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SEARCH_DATE;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SEARCH_DATE_TYPE;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.WEEKS_OUT;

@Singleton
@Slf4j
public class OneClient extends ExternalClient<VslSkd> {
    private static final GenericType<VslSkd> responseType = new GenericType<>(){};

    public static final String ONE_ORIGIN_PORT = "originPort";
    public static final String ONE_DESTINATION_PORT = "destinationPort";
    public static final String ONE_SEARCH_BY_DEPARTURE_DATE = "BY_DEPARTURE_DATE";
    public static final String ONE_SEARCH_BY_ARRIVAL_DATE = "BY_ARRIVAL_DATE";
    private static final DateTimeFormatter ONE_RESPONSE_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final OneAuthClient oneAuthClient;


    @Inject
    public OneClient(@Named(ONE_DEF_KEY) ExternalServiceDefinition externalServiceDefinition,
                     Client client,
                     ElasticSearchClient elasticSearchClient,
                     OneAuthClient oneAuthClient,RealTimeCacheDao realTimeCacheDao) {
        super(externalServiceDefinition, client, elasticSearchClient, realTimeCacheDao);
        this.oneAuthClient = oneAuthClient;
    }


    @Override
    protected MultivaluedMap<String, Object> getHeaders() {
        MultivaluedMap<String, Object> headers = super.getHeaders();
        OneToken token = oneAuthClient.getToken();
        headers.add("apikey", token.getClient_id());
        headers.add("Authorization", "Bearer " + token.getAccess_token());
        return headers;
    }


    @Override
    protected MultivaluedMap<String, Object> mapInputQueryParamsToCarrierRequestQueryParams(Map<String, Object> inputQueryParam) {
        MultivaluedMap<String, Object> oneRequest = new MultivaluedHashMap<>();
        oneRequest.add(ONE_ORIGIN_PORT, inputQueryParam.get(ORIGIN_PORT));
        oneRequest.add(ONE_DESTINATION_PORT, inputQueryParam.get(DESTINATION_PORT));
        oneRequest.add(SEARCH_DATE, inputQueryParam.get(SEARCH_DATE));
        oneRequest.add(WEEKS_OUT, inputQueryParam.get(WEEKS_OUT));
        oneRequest.add(DIRECT_ONLY, inputQueryParam.get(DIRECT_ONLY).toString().toUpperCase());

        if (inputQueryParam.get(SEARCH_DATE_TYPE).equals("ByDepartureDate")) {
            oneRequest.add(SEARCH_DATE_TYPE, ONE_SEARCH_BY_DEPARTURE_DATE);
        } else if (inputQueryParam.get(SEARCH_DATE_TYPE).equals("ByArrivalDate")) {
            oneRequest.add(SEARCH_DATE_TYPE, ONE_SEARCH_BY_ARRIVAL_DATE);
        }
        return oneRequest;
    }


    @Override
    protected GenericType<VslSkd> getResponseType() {
        return responseType;
    }


    @Override
    protected List<InttraSchedule> mapCarrierResponseToSchedules(VslSkd carrierResponse) {
        if (carrierResponse == null) {
            return Collections.emptyList();
        }

        List<Schedule> scheduleList = (carrierResponse.getDirectScheduleList() == null) ? carrierResponse.getTranshipmentScheduleList()
                : carrierResponse.getDirectScheduleList();

        return scheduleList
                .parallelStream()
                .map(this::createInttraSchedule)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }


    private InttraSchedule createInttraSchedule(Schedule schedule) {
        InttraSchedule inttraSchedule = null;

        if (schedule != null) {
            inttraSchedule = new InttraSchedule();
            inttraSchedule.setScac(schedule.getScac());
            inttraSchedule.setCarrierName(schedule.getCarrierName());
            inttraSchedule.setServiceName(schedule.getServiceName());
            inttraSchedule.setVesselName(schedule.getVesselName());
            inttraSchedule.setVoyageNumber(schedule.getVoyageNumber());
            inttraSchedule.setImoNumber(schedule.getImoNumber());
            inttraSchedule.setOriginUnloc(schedule.getOriginUnloc());
            inttraSchedule.setOriginTerminal(schedule.getOriginTerminal());
            inttraSchedule.setOriginDepartureDate(parseDate(schedule.getOriginDepartureDateEstimated()));
            inttraSchedule.setDestinationUnloc(schedule.getDestinationUnloc());
            inttraSchedule.setDestinationTerminal(schedule.getDestinationTerminal());
            inttraSchedule.setDestinationArrivalDate(parseDate(schedule.getDestinationArrivalDateEstimated()));
            inttraSchedule.setSiCutoff(parseDate(schedule.getDocCutoff()));
            inttraSchedule.setTerminalCutoff(parseDate(schedule.getTerminalCutoff()));
            inttraSchedule.setVgmCutoff(parseDate(schedule.getVgmCutoff()));
            inttraSchedule.setTotalDuration(schedule.getTransitDurationHrsUtc());

            inttraSchedule.setLegs(createInttraLegs(schedule.getLegs()));

            if (inttraSchedule.getLegs() != null) {
                if (inttraSchedule.getLegs().size() <= 1) {
                    inttraSchedule.setLegs(null);
                    inttraSchedule.setScheduleType("direct");
                } else {
                    inttraSchedule.setScheduleType("transshipment");
                }
            } else {
                inttraSchedule.setScheduleType("direct");
            }
            return inttraSchedule;
        }
        return null;
    }


    private List<InttraLeg> createInttraLegs(List<Leg> legs) {
        if (legs == null || legs.isEmpty()) {
            return Collections.emptyList();
        }

        AtomicInteger counter = new AtomicInteger();
        return legs
                .stream()
                .map(leg -> {
                    int sequence = counter.incrementAndGet();
                    InttraLeg inttraLeg = setInttraLeg(leg);
                    inttraLeg.setSequence(sequence);
                    return inttraLeg;
                })
                .collect(Collectors.toList());
    }


    private InttraLeg setInttraLeg(Leg leg) {
        InttraLeg inttraLeg = new InttraLeg();

        inttraLeg.setTransportID(leg.getTransportID());
        inttraLeg.setTransportType(leg.getTransportType());
        inttraLeg.setTransportName(leg.getTransportName());
        inttraLeg.setServiceName(leg.getServiceName());
        inttraLeg.setConveyanceNumber(leg.getConveyanceNumber());
        inttraLeg.setDepartureUnloc(leg.getDepartureUnloc());
        inttraLeg.setDepartureTerminal(leg.getDepartureTerminal());
        inttraLeg.setDepartureDate(parseDate(leg.getDepartureDateEstimated()));
        inttraLeg.setArrivalUnloc(leg.getArrivalUnloc());
        inttraLeg.setArrivalTerminal(leg.getArrivalTerminal());
        inttraLeg.setArrivalDate(parseDate(leg.getArrivalDateEstimated()));
        inttraLeg.setTransitDuration(leg.getTransitDurationHrsUtc());
        inttraLeg.setTransshipmentIndicator(leg.getTransshipmentIndicator());
        return inttraLeg;
    }


    private LocalDateTime parseDate(String oneDateValue) {
        try {
            if (Strings.isNullOrEmpty(oneDateValue)) {
                return null;
            }
            return LocalDateTime.parse(oneDateValue, ONE_RESPONSE_DATE_FORMATTER);
        } catch (Exception e) {
            log.warn("Could not parse {} with date value {}, using ISO_OFFSET_DATE_TIME (\"yyyy-MM-dd'T'HH:mm:ssxxx\") format", oneDateValue);
            return null;
        }
    }
}
