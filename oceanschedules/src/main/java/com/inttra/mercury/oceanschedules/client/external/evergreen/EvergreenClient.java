package com.inttra.mercury.oceanschedules.client.external.evergreen;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.oceanschedules.client.external.ExternalClient;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.evergreen.auth.EvergreenAuthClient;
import com.inttra.mercury.oceanschedules.client.external.evergreen.auth.model.EvergreenAccessToken;
import com.inttra.mercury.oceanschedules.client.external.evergreen.model.EvergreenResponse;
import com.inttra.mercury.oceanschedules.client.external.evergreen.model.Leg;
import com.inttra.mercury.oceanschedules.config.EvergreenAuthServiceDefinition;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.persistence.cache.RealTimeCacheDao;
import com.inttra.mercury.oceanschedules.util.SearchDateType;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.*;

@Slf4j
public class EvergreenClient extends ExternalClient<String> {

    public static final String PLACEOFRECEIPT = "placeOfReceipt";
    public static final String PLACEOFDELIVERY = "placeOfDelivery";
    public static final String DEPARTURESTARTDATE = "departureStartDate";
    public static final String DEPARTUREENDDATE = "departureEndDate";
    public static final String ARRIVALSTARTDATE = "arrivalStartDate";
    public static final String ARRIVALENDDATE = "arrivalEndDate";
    public static final String EVERGREEN_SCAC = "EGLV";
    public static final String VESSEL = "VESSEL";

    private static final DateTimeFormatter INTTRA_INPUT_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final String TBD = "TBD";

    private static final String AUTHORIZATION = "Authorization";
    private static final String TRANSPORTID = "9999999";

    private static final GenericType<String> responseType = new GenericType<String>() {
    };
    private static final ObjectMapper mapper = new ObjectMapper();

    private static final List<DateTimeFormatter> SUPPORTED_DATE_FORMATTERS = Arrays.asList(
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd")
    );

    private EvergreenAuthClient evergreenAuthClient;
    private EvergreenAuthServiceDefinition definition;

    @Inject
    public EvergreenClient(@Named(EVERGREEN_DEF_KEY) ExternalServiceDefinition externalServiceDefinition, Client client, ElasticSearchClient elasticSearchClient, RealTimeCacheDao realTimeCacheDao, EvergreenAuthClient evergreenAuthClient, OceanSchedulesConfig osConfig) {
        super(externalServiceDefinition, client, elasticSearchClient, realTimeCacheDao);
        this.evergreenAuthClient = evergreenAuthClient;
        this.definition = osConfig.getEvergreenAuthServiceDefinitions();
    }

    @Override
    protected MultivaluedMap<String, Object> getHeaders() {
        MultivaluedMap<String, Object> headers = super.getHeaders();
        EvergreenAccessToken token = evergreenAuthClient.getToken();
        headers.add(AUTHORIZATION, "Bearer " + token.getAccessToken());
        return headers;
    }

    @Override
    protected MultivaluedMap<String, Object> mapInputQueryParamsToCarrierRequestQueryParams(Map<String, Object> inputQueryParam) {
        MultivaluedMap<String, Object> evergreenRequest = new MultivaluedHashMap<>();
        evergreenRequest.add(PLACEOFRECEIPT, inputQueryParam.get(ORIGIN_PORT));
        evergreenRequest.add(PLACEOFDELIVERY, inputQueryParam.get(DESTINATION_PORT));
        setEvergreenRequestDate(evergreenRequest, inputQueryParam);
        return evergreenRequest;
    }

    private void setEvergreenRequestDate(MultivaluedMap<String, Object> evergreenRequest, Map<String, Object> inputQueryParam) {
        LocalDate startDate = LocalDate.parse((String) inputQueryParam.get(SEARCH_DATE), INTTRA_INPUT_DATE_FORMATTER);
        Integer weeksOut = (Integer) inputQueryParam.get(WEEKS_OUT);
        int days = weeksOut * 7;
        LocalDate endDate = startDate.plusDays(days);
        if (SearchDateType.ByDepartureDate.name().equalsIgnoreCase((String) inputQueryParam.get(SEARCH_DATE_TYPE))) {
            evergreenRequest.add(DEPARTURESTARTDATE, startDate.toString());
            evergreenRequest.add(DEPARTUREENDDATE, endDate.toString());
        } else {
            evergreenRequest.add(ARRIVALSTARTDATE, startDate.toString());
            evergreenRequest.add(ARRIVALENDDATE, endDate.toString());
        }
    }

    private static LocalDateTime parseEvergreenResponseDate(String evergreenDate) {
        if (evergreenDate == null) {
            return null;
        }
        for (DateTimeFormatter formatter : SUPPORTED_DATE_FORMATTERS) {
            try {
                // Try parsing as LocalDateTime
                return LocalDateTime.parse(evergreenDate, formatter);
            } catch (Exception e) {
                // Try parsing as LocalDate, then convert to LocalDateTime
                try {
                    LocalDate date = LocalDate.parse(evergreenDate, formatter);
                    return date.atStartOfDay();
                } catch (Exception ignored) {}
            }
        }
        log.warn("Failed to parse Evergreen date string: {}", evergreenDate);
        return null;
    }

    @Override
    protected List<InttraSchedule> mapCarrierResponseToSchedules(String evergreenResponse) {
        List<EvergreenResponse> evergreenSchedules;
        try {
            evergreenSchedules = mapper.readValue(evergreenResponse, new TypeReference<List<EvergreenResponse>>() {
            });
        } catch (Exception e) {
            log.error("Failed to parse evergreen response", e);
            throw new RuntimeException("Failed to parse evergreen response", e);
        }
        if (evergreenSchedules.isEmpty() || evergreenSchedules == null) {
            return Collections.emptyList();
        }

        return evergreenSchedules
                .parallelStream()
                .map(this::createInttraSchedule)
                .filter(inttraSchedule -> null != inttraSchedule)
                .collect(Collectors.toList());
    }

    private InttraSchedule createInttraSchedule(EvergreenResponse evergreenResponse) {
        List<Leg> evergreenLegs = evergreenResponse.getLegs();
        if (evergreenLegs == null || evergreenLegs.isEmpty()) {
            return null;
        }
        List<InttraLeg> inttraLegs = createlegs(evergreenLegs);
        Optional<InttraLeg> linerLeg = getFirstInttraLinerLeg(inttraLegs);
        InttraSchedule inttraSchedule = InttraSchedule.builder()
                .scac(EVERGREEN_SCAC)
                .serviceName(linerLeg.map(InttraLeg::getServiceName).orElse(null))
                .vesselName(linerLeg.map(InttraLeg::getTransportName).orElse(null))
                .voyageNumber(linerLeg.map(InttraLeg::getConveyanceNumber).orElse(null))
                .imoNumber(linerLeg.map(InttraLeg::getTransportID).orElse(null))
                .originUnloc(evergreenResponse.getPlaceOfReceipt().getPlaceofreceiptLoc())
                .destinationUnloc(evergreenResponse.getPlaceOfDelivery().getPlaceofdeliveryLoc())
                .originDepartureDate(parseEvergreenResponseDate(evergreenResponse.getPlaceOfReceipt().getPlaceofreceiptDate()))
                .destinationArrivalDate(parseEvergreenResponseDate(evergreenResponse.getPlaceOfDelivery().getPlaceofdeliveryDate()))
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

    private List<InttraLeg> createlegs(List<Leg> evergreenLegs) {
        AtomicInteger sequence = new AtomicInteger();
        return evergreenLegs
                .stream()
                .map(evergreenLeg -> {
                    Boolean isLiner = VESSEL.equalsIgnoreCase(evergreenLeg.getTransport().getModeOfTransport());
                    Boolean carrierExportVoyageNumberPresent = null != evergreenLeg.getTransport().getServicePartners() && StringUtils.isNotEmpty(evergreenLeg.getTransport().getServicePartners().getCarrierExportVoyageNumber());
                    sequence.getAndIncrement();
                    return InttraLeg.builder()
                            .sequence(sequence.get())
                            .transportID(TRANSPORTID)
                            .serviceName(evergreenLeg.getTransport().getServicePartners().getCarrierServiceCode())
                            .transportType(isLiner ? LINER : evergreenLeg.getTransport().getModeOfTransport())
                            .transportName(isLiner ? evergreenLeg.getTransport().getVessel().getName() : evergreenLeg.getTransport().getModeOfTransport())
                            .conveyanceNumber(!isLiner || (isLiner && carrierExportVoyageNumberPresent) ? evergreenLeg.getTransport().getServicePartners().getCarrierExportVoyageNumber() : TBD)
                            .departureUnloc(evergreenLeg.getDeparture().getLocation().getUNLocationCode())
                            .departureDate(parseEvergreenResponseDate(evergreenLeg.getDeparture().getDateTime()))
                            .arrivalUnloc(evergreenLeg.getArrival().getLocation().getUNLocationCode())
                            .arrivalDate(parseEvergreenResponseDate(evergreenLeg.getArrival().getDateTime()))
                            .transshipmentIndicator(sequence.get() != 1)
                            .build();
                }).collect(Collectors.toList());
    }

    private Optional<InttraLeg> getFirstInttraLinerLeg(List<InttraLeg> inttraLegs) {
        return Optional.ofNullable(inttraLegs.stream().filter(inttraLeg -> LINER.equals(inttraLeg.getTransportType())).findFirst().orElse(null));
    }

    @Override
    protected GenericType getResponseType() {
        return responseType;
    }

}
