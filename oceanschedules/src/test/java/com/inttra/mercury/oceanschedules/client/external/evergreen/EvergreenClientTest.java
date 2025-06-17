package com.inttra.mercury.oceanschedules.client.external.evergreen;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.client.external.evergreen.auth.EvergreenAuthClient;
import com.inttra.mercury.oceanschedules.client.external.evergreen.model.EvergreenResponse;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.persistence.cache.RealTimeCacheDao;
import com.inttra.mercury.oceanschedules.util.SharedConstants;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.HttpMethod;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedMap;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.util.SharedConstants;


import jakarta.ws.rs.HttpMethod;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedMap;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class EvergreenClientTest {

    private static final String evergreenResponseString = "[ {\n" +
            "  \"placeOfReceipt\" : {\n" +
            "    \"placeofreceiptLoc\" : \"CNNKG\",\n" +
            "    \"placeofreceiptDate\" : \"2025-02-25T17:00:00+09:00\",\n" +
            "    \"placeofreceiptType\" : \"POTE\"\n" +
            "  },\n" +
            "  \"placeOfDelivery\" : {\n" +
            "    \"placeofdeliveryDate\" : \"2025-03-21\",\n" +
            "    \"placeofdeliveryLoc\" : \"USDAL\",\n" +
            "    \"placeofdeliveryType\" : \"POTE\"\n" +
            "  },\n" +
            "    \"cutOffTimes\": [\n" +
            "      {\n" +
            "        \"cutOffDateTimeCode\": \"FCO\",\n" +
            "        \"cutOffDateTime\": \"2025-06-11T18:00:00+09:00\"\n" +
            "      },\n" +
            "      {\n" +
            "        \"cutOffDateTimeCode\": \"DCO\",\n" +
            "        \"cutOffDateTime\": \"2025-06-11T18:00:00+09:00\"\n" +
            "      },\n" +
            "      {\n" +
            "        \"cutOffDateTimeCode\": \"VCO\",\n" +
            "        \"cutOffDateTime\": \"2025-06-11T18:00:00+09:00\"\n" +
            "      }\n" +
            "    ],\n" +
            "    \"transitTime\": \"24\",\n" +
            "  \"legs\" : [ {\n" +
            "    \"sequenceNumber\" : 1,\n" +
            "    \"transport\" : {\n" +
            "      \"modeOfTransport\" : \"MULTIMODAL\",\n" +
            "      \"servicePartners\" : {\n" +
            "        \"carrierServiceCode\" : \"IMD\",\n" +
            "        \"carrierExportVoyageNumber\" : \"\"\n" +
            "      },\n" +
            "      \"vessel\" : {\n" +
            "        \"name\" : \"\"\n" +
            "      }\n" +
            "    },\n" +
            "    \"departure\" : {\n" +
            "      \"facilityTypeCode\" : \"POTE\",\n" +
            "      \"location\" : {\n" +
            "        \"locationName\" : \"NANJING, CHINA\",\n" +
            "        \"UNLocationCode\" : \"CNNKG\"\n" +
            "      },\n" +
            "      \"dateTime\" : \"2025-02-25T14:00:00+01:00\"\n" +
            "    },\n" +
            "    \"arrival\" : {\n" +
            "      \"facilityTypeCode\" : \"INTE\",\n" +
            "      \"location\" : {\n" +
            "        \"locationName\" : \"SHANGHAI\",\n" +
            "        \"UNLocationCode\" : \"CNSHA\"\n" +
            "      },\n" +
            "      \"dateTime\" : \"2025-03-02T18:00:00+09:00\"\n" +
            "    }\n" +
            "  }, {\n" +
            "    \"sequenceNumber\" : 2,\n" +
            "    \"transport\" : {\n" +
            "      \"modeOfTransport\" : \"VESSEL\",\n" +
            "      \"servicePartners\" : {\n" +
            "        \"carrierServiceCode\" : \"CPS\",\n" +
            "        \"carrierExportVoyageNumber\" : \"1158-023E\"\n" +
            "      },\n" +
            "      \"vessel\" : {\n" +
            "        \"name\" : \"EVER FAME\"\n" +
            "      }\n" +
            "    },\n" +
            "    \"departure\" : {\n" +
            "      \"facilityTypeCode\" : \"POTE\",\n" +
            "      \"location\" : {\n" +
            "        \"locationName\" : \"SHANGHAI\",\n" +
            "        \"UNLocationCode\" : \"CNSHA\"\n" +
            "      },\n" +
            "      \"dateTime\" : \"2025-03-02T10:00:00+08:00\"\n" +
            "    },\n" +
            "    \"arrival\" : {\n" +
            "      \"facilityTypeCode\" : \"POTE\",\n" +
            "      \"location\" : {\n" +
            "        \"locationName\" : \"LOS ANGELES, CA\",\n" +
            "        \"UNLocationCode\" : \"USLAX\"\n" +
            "      },\n" +
            "      \"dateTime\" : \"2025-03-18T01:00:00+08:00\"\n" +
            "    }\n" +
            "  }, {\n" +
            "    \"sequenceNumber\" : 3,\n" +
            "    \"transport\" : {\n" +
            "      \"modeOfTransport\" : \"MULTIMODAL\",\n" +
            "      \"servicePartners\" : {\n" +
            "        \"carrierServiceCode\" : \"IMD\",\n" +
            "        \"carrierExportVoyageNumber\" : \"\"\n" +
            "      },\n" +
            "      \"vessel\" : {\n" +
            "        \"name\" : \"\"\n" +
            "      }\n" +
            "    },\n" +
            "    \"departure\" : {\n" +
            "      \"facilityTypeCode\" : \"INTE\",\n" +
            "      \"location\" : {\n" +
            "        \"locationName\" : \"LOS ANGELES, CA\",\n" +
            "        \"UNLocationCode\" : \"USLAX\"\n" +
            "      },\n" +
            "      \"dateTime\" : \"2025-03-18T12:30:00+09:00\"\n" +
            "    },\n" +
            "    \"arrival\" : {\n" +
            "      \"facilityTypeCode\" : \"POTE\",\n" +
            "      \"location\" : {\n" +
            "        \"locationName\" : \"DALLAS, TX\",\n" +
            "        \"UNLocationCode\" : \"USDAL\"\n" +
            "      },\n" +
            "      \"dateTime\" : \"2025-03-21T14:00:00+01:00\"\n" +
            "    }\n" +
            "  } ]\n" +
            "} ]";

    private static final ObjectMapper mapper = new ObjectMapper();
    private static final DateTimeFormatter scheduleFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    String EGLV = "EGLV";
    String URI = "https://ews.switch-hub.com/server/sol/route/commercial/v1/point-to-point-routes";

    @Mocked
    Client client;

    @Mocked
    ElasticSearchClient elasticSearchClient;

    ExternalServiceDefinition externalServiceDefinition;
    EvergreenClient evergreenClient;
    EvergreenAuthClient evergreenAuthClient;
    OceanSchedulesConfig osConfig;
    List<EvergreenResponse> evergreenResponse;
    RealTimeCacheDao realTimeCacheDao;

    @Before
    public void setUp() throws Exception {
        externalServiceDefinition = new ExternalServiceDefinition();
        externalServiceDefinition.setMethod(HttpMethod.GET);
        externalServiceDefinition.setName("evergreen");
        externalServiceDefinition.setRetry(1);
        externalServiceDefinition.setScacs(Arrays.asList(EGLV));
        externalServiceDefinition.setUri(URI);
        osConfig = new OceanSchedulesConfig();
        evergreenAuthClient = new EvergreenAuthClient(client, osConfig);
        evergreenClient = new EvergreenClient(externalServiceDefinition, client, elasticSearchClient,realTimeCacheDao, evergreenAuthClient, osConfig);

        evergreenResponse = mapper.readValue(evergreenResponseString, new TypeReference<List< EvergreenResponse >>(){});
    }

    @Test
    public void validMapInputQueryParamsToCarrierRequestQueryParams() {
        String origin = "ORIGIN";
        String dest = "DESTINATION";
        String searchDate = "2025-04-18";
        String toDate = "2025-05-16";
        int weeksOut = 4;
        Map<String, Object> userRequest = buildRequest(origin, dest, searchDate, weeksOut);
        MultivaluedMap<String, Object> evergreenRequest = evergreenClient.mapInputQueryParamsToCarrierRequestQueryParams(userRequest);
        assertEquals(origin,evergreenRequest.getFirst(EvergreenClient.PLACEOFRECEIPT));
        assertEquals(dest, evergreenRequest.getFirst(EvergreenClient.PLACEOFDELIVERY));
        assertEquals(searchDate, evergreenRequest.getFirst(EvergreenClient.DEPARTURESTARTDATE).toString());
        assertEquals(toDate, evergreenRequest.getFirst(EvergreenClient.DEPARTUREENDDATE).toString());
    }

    @Test
    public void validMapCarrierResponseToSchedules() {
        List<InttraSchedule> schedules = evergreenClient.mapCarrierResponseToSchedules(evergreenResponseString);

        InttraSchedule schedule = schedules.get(0);
        assertEquals(evergreenResponse.size(), schedules.size());
        assertEquals(EGLV, schedule.getScac());
        assertEquals("CPS", schedule.getServiceName());
        assertEquals("EVER FAME", schedule.getVesselName());
        assertEquals("1158-023E", schedule.getVoyageNumber());
        assertEquals("9999999", schedule.getImoNumber());
        assertEquals("CNNKG", schedule.getOriginUnloc());
        assertNull(schedule.getOriginTerminal());
        assertEquals("USDAL", schedule.getDestinationUnloc());
        assertNull(schedule.getDestinationTerminal());
        assertEquals("2025-02-25 17:00:00", schedule.getOriginDepartureDate().format(scheduleFormatter));
        assertEquals("2025-03-21 00:00:00", schedule.getDestinationArrivalDate().format(scheduleFormatter));
        assertEquals(null, schedule.getTerminalCutoff());
        assertNull(schedule.getTotalDuration());
        assertEquals("transshipment", schedule.getScheduleType());
    }

    @Test
    public void validLegMapCarrierResponseToSchedules() {
        List<InttraSchedule> schedules = evergreenClient.mapCarrierResponseToSchedules(evergreenResponseString);
        InttraSchedule schedule = schedules.get(0);
        assertEquals(evergreenResponse.get(0).getLegs().size(), schedule.getLegs().size());

        InttraLeg inttraLeg = schedule.getLegs().get(0);
        assertEquals(1, inttraLeg.getSequence().intValue());
        assertEquals("9999999", inttraLeg.getTransportID());
        assertEquals("IMD", inttraLeg.getServiceName());
        assertEquals("MULTIMODAL", inttraLeg.getTransportName());
        assertEquals("MULTIMODAL", inttraLeg.getTransportType());
        assertEquals("", inttraLeg.getConveyanceNumber());
        assertEquals("CNNKG", inttraLeg.getDepartureUnloc());
        assertEquals(null, inttraLeg.getDepartureTerminal());
        assertEquals("2025-02-25 14:00:00", inttraLeg.getDepartureDate().format(scheduleFormatter));
        assertEquals("CNSHA", inttraLeg.getArrivalUnloc());
        assertEquals(null, inttraLeg.getArrivalTerminal());
        assertEquals("2025-03-02 18:00:00", inttraLeg.getArrivalDate().format(scheduleFormatter));
        assertFalse(inttraLeg.getTransshipmentIndicator());
        assertNull(inttraLeg.getTransitDuration());

        inttraLeg = schedule.getLegs().get(1);
        assertEquals(2, inttraLeg.getSequence().intValue());
        assertEquals("9999999", inttraLeg.getTransportID());
        assertEquals("CPS", inttraLeg.getServiceName());
        assertEquals("EVER FAME", inttraLeg.getTransportName());
        assertEquals(SharedConstants.LINER, inttraLeg.getTransportType());
        assertEquals("1158-023E", inttraLeg.getConveyanceNumber());
        assertEquals("CNSHA", inttraLeg.getDepartureUnloc());
        assertEquals(null, inttraLeg.getDepartureTerminal());
        assertEquals("2025-03-02 10:00:00", inttraLeg.getDepartureDate().format(scheduleFormatter));
        assertEquals("USLAX", inttraLeg.getArrivalUnloc());
        assertEquals(null, inttraLeg.getArrivalTerminal());
        assertEquals("2025-03-18 01:00:00", inttraLeg.getArrivalDate().format(scheduleFormatter));
        assertTrue(inttraLeg.getTransshipmentIndicator());
        assertNull(inttraLeg.getTransitDuration());

        inttraLeg = schedule.getLegs().get(2);
        assertEquals(3, inttraLeg.getSequence().intValue());
        assertEquals("9999999", inttraLeg.getTransportID());
        assertEquals("IMD", inttraLeg.getServiceName());
        assertEquals("MULTIMODAL", inttraLeg.getTransportName());
        assertEquals("MULTIMODAL", inttraLeg.getTransportType());
        assertEquals("", inttraLeg.getConveyanceNumber());
        assertEquals("USLAX", inttraLeg.getDepartureUnloc());
        assertEquals(null, inttraLeg.getDepartureTerminal());
        assertEquals("2025-03-18 12:30:00", inttraLeg.getDepartureDate().format(scheduleFormatter));
        assertEquals("USDAL", inttraLeg.getArrivalUnloc());
        assertEquals(null, inttraLeg.getArrivalTerminal());
        assertEquals("2025-03-21 14:00:00", inttraLeg.getArrivalDate().format(scheduleFormatter));
        assertTrue(inttraLeg.getTransshipmentIndicator());
        assertNull(inttraLeg.getTransitDuration());
    }

    @Test
    public void getResponseType() {
        GenericType<String> expectedType = new GenericType<String>() {};
        Object responseType = evergreenClient.getResponseType();
        assertEquals(expectedType, responseType);
    }

    private Map<String, Object> buildRequest(String origin,
                                             String destination,
                                             String searchDate,
                                             int weeksOut) {
        Map<String, Object> inputQueryParam = new HashMap<>();
        inputQueryParam.put(SharedConstants.ORIGIN_PORT, origin);
        inputQueryParam.put(SharedConstants.DESTINATION_PORT, destination);
        inputQueryParam.put(SharedConstants.SEARCH_DATE, searchDate);
        inputQueryParam.put(SharedConstants.WEEKS_OUT, weeksOut);
        inputQueryParam.put(SharedConstants.SEARCH_DATE_TYPE, "byDepartureDate");
        return inputQueryParam;
    }
}