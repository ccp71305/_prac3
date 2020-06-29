package com.inttra.mercury.oceanschedules.client.external.cma;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.client.external.cma.model.CmaResult;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.util.SearchDateType;
import com.inttra.mercury.oceanschedules.util.SharedConstants;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import javax.ws.rs.HttpMethod;
import javax.ws.rs.client.Client;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedMap;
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

@RunWith(JMockit.class)
public class CmaClientTest {
    
    private static final String cmsResponseString = "[\n" +
            "    {\n" +
            "        \"transitTime\": 35,\n" +
            "        \"shippingCompany\": \"0001\",\n" +
            "        \"solutionNo\": 1,\n" +
            "        \"specificRoutings\": null,\n" +
            "        \"routingDetails\": [\n" +
            "            {\n" +
            "                \"pointFrom\": {\n" +
            "                    \"point\": {\n" +
            "                        \"code\": \"USNYC\",\n" +
            "                        \"name\": \"NEW YORK, NY\"\n" +
            "                    },\n" +
            "                    \"terminal\": null,\n" +
            "                    \"callId\": null,\n" +
            "                    \"date\": \"2019-07-06T23:00:00-06:00\",\n" +
            "                    \"dateGmt\": \"2019-07-07T05:00:00Z\",\n" +
            "                    \"portCutoffDate\": null,\n" +
            "                    \"portCutoffDateGmt\": null,\n" +
            "                    \"vgmCutoffDate\": null,\n" +
            "                    \"vgmCutoffDateGmt\": null,\n" +
            "                    \"customsCutoffDate\": null,\n" +
            "                    \"customsCutoffDateGmt\": null\n" +
            "                },\n" +
            "                \"pointTo\": {\n" +
            "                    \"point\": {\n" +
            "                        \"code\": \"USLAX\",\n" +
            "                        \"name\": \"LOS ANGELES, CA\"\n" +
            "                    },\n" +
            "                    \"terminal\": {\n" +
            "                        \"code\": \"USLAXMMTC\",\n" +
            "                        \"name\": \"MARINE TERMINAL YANG MING\"\n" +
            "                    },\n" +
            "                    \"callId\": null,\n" +
            "                    \"date\": \"2019-07-16T22:00:00-09:00\",\n" +
            "                    \"dateGmt\": \"2019-07-17T07:00:00Z\",\n" +
            "                    \"portCutoffDate\": null,\n" +
            "                    \"portCutoffDateGmt\": null,\n" +
            "                    \"vgmCutoffDate\": null,\n" +
            "                    \"vgmCutoffDateGmt\": null,\n" +
            "                    \"customsCutoffDate\": null,\n" +
            "                    \"customsCutoffDateGmt\": null\n" +
            "                },\n" +
            "                \"vessel\": null,\n" +
            "                \"voyageReference\": null,\n" +
            "                \"service\": null,\n" +
            "                \"transportMode\": \"RAIL\",\n" +
            "                \"legTransitTime\": 10\n" +
            "            },\n" +
            "            {\n" +
            "                \"pointFrom\": {\n" +
            "                    \"point\": {\n" +
            "                        \"code\": \"USLAX\",\n" +
            "                        \"name\": \"LOS ANGELES, CA\"\n" +
            "                    },\n" +
            "                    \"terminal\": {\n" +
            "                        \"code\": \"USLAXMAPL\",\n" +
            "                        \"name\": \"APL GLOBAL GATEWAY SOUTH\"\n" +
            "                    },\n" +
            "                    \"callId\": \"50000497598\",\n" +
            "                    \"date\": \"2019-07-20T16:00:00-09:00\",\n" +
            "                    \"dateGmt\": \"2019-07-21T01:00:00Z\",\n" +
            "                    \"portCutoffDate\": \"2019-07-16T06:00:00-07:00\",\n" +
            "                    \"portCutoffDateGmt\": \"2019-07-16T13:00:00Z\",\n" +
            "                    \"vgmCutoffDate\": \"2019-07-16T06:00:00-07:00\",\n" +
            "                    \"vgmCutoffDateGmt\": \"2019-07-16T13:00:00Z\",\n" +
            "                    \"customsCutoffDate\": null,\n" +
            "                    \"customsCutoffDateGmt\": null\n" +
            "                },\n" +
            "                \"pointTo\": {\n" +
            "                    \"point\": {\n" +
            "                        \"code\": \"HKHKG\",\n" +
            "                        \"name\": \"HONG KONG\"\n" +
            "                    },\n" +
            "                    \"terminal\": {\n" +
            "                        \"code\": \"HKHKGDHIT\",\n" +
            "                        \"name\": \"HONG KONG INT'L TERMINAL (HIT4)\"\n" +
            "                    },\n" +
            "                    \"callId\": \"50000578155\",\n" +
            "                    \"date\": \"2019-08-07T08:00:00+08:00\",\n" +
            "                    \"dateGmt\": \"2019-08-07T00:00:00Z\",\n" +
            "                    \"portCutoffDate\": \"2019-08-05T20:00:00+08:00\",\n" +
            "                    \"portCutoffDateGmt\": \"2019-08-05T12:00:00Z\",\n" +
            "                    \"vgmCutoffDate\": \"2019-08-06T15:00:00+08:00\",\n" +
            "                    \"vgmCutoffDateGmt\": \"2019-08-06T07:00:00Z\",\n" +
            "                    \"customsCutoffDate\": null,\n" +
            "                    \"customsCutoffDateGmt\": null\n" +
            "                },\n" +
            "                \"vessel\": {\n" +
            "                    \"imo\": \"9674543\",\n" +
            "                    \"code\": \"CGRHO\",\n" +
            "                    \"name\": \"CMA CGM RHONE\"\n" +
            "                },\n" +
            "                \"voyageReference\": \"0TU6OW1MA\",\n" +
            "                \"service\": {\n" +
            "                    \"code\": \"CJX\",\n" +
            "                    \"name\": null,\n" +
            "                    \"internalCode\": \"CJX\"\n" +
            "                },\n" +
            "                \"transportMode\": null,\n" +
            "                \"legTransitTime\": 17\n" +
            "            },\n" +
            "            {\n" +
            "                \"pointFrom\": {\n" +
            "                    \"point\": {\n" +
            "                        \"code\": \"HKHKG\",\n" +
            "                        \"name\": \"HONG KONG\"\n" +
            "                    },\n" +
            "                    \"terminal\": {\n" +
            "                        \"code\": \"HKHKGDHIT\",\n" +
            "                        \"name\": \"HONG KONG INT'L TERMINAL (HIT4)\"\n" +
            "                    },\n" +
            "                    \"callId\": null,\n" +
            "                    \"date\": \"2019-08-08T14:10:00+08:00\",\n" +
            "                    \"dateGmt\": \"2019-08-08T06:10:00Z\",\n" +
            "                    \"portCutoffDate\": null,\n" +
            "                    \"portCutoffDateGmt\": null,\n" +
            "                    \"vgmCutoffDate\": null,\n" +
            "                    \"vgmCutoffDateGmt\": null,\n" +
            "                    \"customsCutoffDate\": null,\n" +
            "                    \"customsCutoffDateGmt\": null\n" +
            "                },\n" +
            "                \"pointTo\": {\n" +
            "                    \"point\": {\n" +
            "                        \"code\": \"CNSHG\",\n" +
            "                        \"name\": \"SANSHAN\"\n" +
            "                    },\n" +
            "                    \"terminal\": {\n" +
            "                        \"code\": \"CNSHGDSHG\",\n" +
            "                        \"name\": \"SANSHAN TERMINAL\"\n" +
            "                    },\n" +
            "                    \"callId\": null,\n" +
            "                    \"date\": \"2019-08-11T16:00:00+08:00\",\n" +
            "                    \"dateGmt\": \"2019-08-11T08:00:00Z\",\n" +
            "                    \"portCutoffDate\": null,\n" +
            "                    \"portCutoffDateGmt\": null,\n" +
            "                    \"vgmCutoffDate\": null,\n" +
            "                    \"vgmCutoffDateGmt\": null,\n" +
            "                    \"customsCutoffDate\": null,\n" +
            "                    \"customsCutoffDateGmt\": null\n" +
            "                },\n" +
            "                \"vessel\": null,\n" +
            "                \"voyageReference\": null,\n" +
            "                \"service\": null,\n" +
            "                \"transportMode\": \"FEEDER\",\n" +
            "                \"legTransitTime\": 3\n" +
            "            }\n" +
            "        ]\n" +
            "    }]";
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final DateTimeFormatter scheduleFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String CMA_ORIGIN_KEY = "placeOfLoading";
    private static final String CMA_DESTINATION_KEY = "placeOfDischarge";
    private static final String CMA_SEARCH_BY_DEPARTURE = "sailingDate";
    private static final String CMA_SEARCH_BY_ARRIVAL = "arrivalDate";
    private static final String CMA_SEARCH_RANGE_IN_DAYS = "searchRange";

    String CMDU = "CMDU";
    String URI = "http://cma.com/api";
    ExternalServiceDefinition externalServiceDefinition;

    @Mocked
    Client client;

    @Mocked
    ElasticSearchClient elasticSearchClient;

    CmaClient cmaClient;
    List<CmaResult> cmaResponse;

    @Before
    public void setUp() throws Exception {
        externalServiceDefinition = new ExternalServiceDefinition();
        externalServiceDefinition.setMethod(HttpMethod.GET);
        externalServiceDefinition.setName("cma");
        externalServiceDefinition.setRetry(1);
        externalServiceDefinition.setScacs(Arrays.asList(CMDU));
        externalServiceDefinition.setUri(URI);
        cmaClient = new CmaClient(externalServiceDefinition, client, elasticSearchClient);

        cmaResponse = mapper.readValue(cmsResponseString, new TypeReference<List<CmaResult>>(){});
    }

    @Test
    public void validMapInputQueryParamsToCarrierRequestQueryParams() {
        String origin = "ORIGIN";
        String dest = "DESTINATION";
        String dateType = SearchDateType.ByDepartureDate.name();
        String searchDate = "2019-07-01";
        int weeksOut = 5;
        Map<String, Object> userRequest = buildRequest(origin, dest, dateType, searchDate, weeksOut);
        MultivaluedMap<String, Object> cmaRequest = cmaClient.mapInputQueryParamsToCarrierRequestQueryParams(userRequest);
        assertEquals(origin,cmaRequest.getFirst(CMA_ORIGIN_KEY));
        assertEquals(dest, cmaRequest.getFirst(CMA_DESTINATION_KEY));
        assertEquals(searchDate, cmaRequest.getFirst(CMA_SEARCH_BY_DEPARTURE));
        assertEquals((weeksOut*7), cmaRequest.getFirst(CMA_SEARCH_RANGE_IN_DAYS));
    }

    @Test
    public void maxDaysMapInputQueryParamsToCarrierRequestQueryParams() {
        String origin = "ORIGIN";
        String dest = "DESTINATION";
        String dateType = SearchDateType.ByDepartureDate.name();
        String searchDate = "2019-07-01";
        int weeksOut = 25;
        Map<String, Object> userRequest = buildRequest(origin, dest, dateType, searchDate, weeksOut);
        MultivaluedMap<String, Object> cmaRequest = cmaClient.mapInputQueryParamsToCarrierRequestQueryParams(userRequest);
        assertEquals(35, cmaRequest.getFirst(CMA_SEARCH_RANGE_IN_DAYS));
    }

    @Test
    public void arrivalDateMapInputQueryParamsToCarrierRequestQueryParams() {
        String origin = "ORIGIN";
        String dest = "DESTINATION";
        String dateType = SearchDateType.ByArrivalDate.name();
        String searchDate = "2019-07-01";
        int weeksOut = 25;
        Map<String, Object> userRequest = buildRequest(origin, dest, dateType, searchDate, weeksOut);
        MultivaluedMap<String, Object> cmaRequest = cmaClient.mapInputQueryParamsToCarrierRequestQueryParams(userRequest);
        assertEquals(searchDate, cmaRequest.getFirst(CMA_SEARCH_BY_ARRIVAL));
    }

    @Test
    public void getResponseType() {
        GenericType<List<CmaResult>> expectedType = new GenericType<List<CmaResult>>() {};
        Object responseType = cmaClient.getResponseType();
        assertEquals(expectedType, responseType);
    }

    @Test
    public void validMapCarrierResponseToSchedules() throws IOException {
        List<InttraSchedule> schedules = cmaClient.mapCarrierResponseToSchedules(cmaResponse);
        InttraSchedule schedule = schedules.get(0);
        assertEquals(cmaResponse.size(), schedules.size());
        assertEquals(CMDU, schedule.getScac());
        assertEquals("CJX", schedule.getServiceName());
        assertEquals("CMA CGM RHONE", schedule.getVesselName());
        assertEquals("0TU6OW1MA", schedule.getVoyageNumber());
        assertEquals("9674543", schedule.getImoNumber());
        assertEquals("USNYC", schedule.getOriginUnloc());
        assertNull(schedule.getOriginTerminal());
        assertEquals("CNSHG", schedule.getDestinationUnloc());
        assertEquals("SANSHAN TERMINAL", schedule.getDestinationTerminal());
        assertEquals("2019-07-06 23:00:00", schedule.getOriginDepartureDate().format(scheduleFormatter));
        assertEquals("2019-08-11 16:00:00", schedule.getDestinationArrivalDate().format(scheduleFormatter));
        assertNull(schedule.getTerminalCutoff());
        // Ignore carrier value. Duration will be calculated during Enrichment
        assertNull(schedule.getTotalDuration());
        assertEquals("transshipment", schedule.getScheduleType());
    }

    @Test
    public void validLegMapCarrierResponseToSchedules() throws IOException {
        List<InttraSchedule> schedules = cmaClient.mapCarrierResponseToSchedules(cmaResponse);
        InttraSchedule schedule = schedules.get(0);
        assertEquals(cmaResponse.get(0).getRoutingDetails().size(), schedule.getLegs().size());

        InttraLeg inttraLeg = schedule.getLegs().get(0);
        assertEquals(1, inttraLeg.getSequence().intValue());
        assertNull(inttraLeg.getTransportID());
        assertNull(inttraLeg.getServiceName());
        assertEquals("RAIL", inttraLeg.getTransportName());
        assertEquals("RAIL", inttraLeg.getTransportType());
        assertNull(inttraLeg.getConveyanceNumber());
        assertEquals("USNYC", inttraLeg.getDepartureUnloc());
        assertNull(inttraLeg.getDepartureTerminal());
        assertEquals("2019-07-06 23:00:00", inttraLeg.getDepartureDate().format(scheduleFormatter));
        assertEquals("USLAX", inttraLeg.getArrivalUnloc());
        assertEquals("MARINE TERMINAL YANG MING", inttraLeg.getArrivalTerminal());
        assertEquals("2019-07-16 22:00:00", inttraLeg.getArrivalDate().format(scheduleFormatter));
        assertFalse(inttraLeg.getTransshipmentIndicator());
        // Ignore carrier value. Duration will be calculated during Enrichment
        assertNull(inttraLeg.getTransitDuration());

        inttraLeg = schedule.getLegs().get(1);
        assertEquals(2, inttraLeg.getSequence().intValue());
        assertEquals("9674543", inttraLeg.getTransportID());
        assertEquals("CJX", inttraLeg.getServiceName());
        assertEquals(SharedConstants.LINER, inttraLeg.getTransportType());
        assertEquals("0TU6OW1MA", inttraLeg.getConveyanceNumber());
        assertEquals("USLAX", inttraLeg.getDepartureUnloc());
        assertEquals("APL GLOBAL GATEWAY SOUTH", inttraLeg.getDepartureTerminal());
        assertEquals("2019-07-20 16:00:00", inttraLeg.getDepartureDate().format(scheduleFormatter));
        assertEquals("HKHKG", inttraLeg.getArrivalUnloc());
        assertEquals("HONG KONG INT'L TERMINAL (HIT4)", inttraLeg.getArrivalTerminal());
        assertEquals("2019-08-07 08:00:00", inttraLeg.getArrivalDate().format(scheduleFormatter));
        assertTrue(inttraLeg.getTransshipmentIndicator());
        // Ignore carrier value. Duration will be calculated during Enrichment
        assertNull(inttraLeg.getTransitDuration());

        inttraLeg = schedule.getLegs().get(2);
        assertEquals(3, inttraLeg.getSequence().intValue());
        assertNull(inttraLeg.getTransportID());
        assertNull(inttraLeg.getServiceName());
        assertEquals("FEEDER", inttraLeg.getTransportType());
        assertNull(inttraLeg.getConveyanceNumber());
        assertEquals("HKHKG", inttraLeg.getDepartureUnloc());
        assertEquals("HONG KONG INT'L TERMINAL (HIT4)", inttraLeg.getDepartureTerminal());
        assertEquals("2019-08-08 14:10:00", inttraLeg.getDepartureDate().format(scheduleFormatter));
        assertEquals("CNSHG", inttraLeg.getArrivalUnloc());
        assertEquals("SANSHAN TERMINAL", inttraLeg.getArrivalTerminal());
        assertEquals("2019-08-11 16:00:00", inttraLeg.getArrivalDate().format(scheduleFormatter));
        assertTrue(inttraLeg.getTransshipmentIndicator());
        // Ignore carrier value. Duration will be calculated during Enrichment
        assertNull(inttraLeg.getTransitDuration());
    }

    @Test
    public void invalidDepartureDate() throws IOException {
        String invalidCmsResponseString = cmsResponseString.replace("2019-07-06T23:00:00-06:00", "2019");
        List<CmaResult> invalidCmaResponse = mapper.readValue(invalidCmsResponseString, new TypeReference<List<CmaResult>>(){});
        List<InttraSchedule> schedules = cmaClient.mapCarrierResponseToSchedules(invalidCmaResponse);
        assertNull(schedules.get(0).getLegs().get(0).getDepartureDate());
    }

    private Map<String, Object> buildRequest(String origin,
                                             String destination,
                                             String dateType,
                                             String searchDate,
                                             int weeksOut) {
        Map<String, Object> inputQueryParam = new HashMap<>();
        inputQueryParam.put(SharedConstants.ORIGIN_PORT, origin);
        inputQueryParam.put(SharedConstants.DESTINATION_PORT, destination);
        inputQueryParam.put(SharedConstants.SEARCH_DATE_TYPE, dateType);
        inputQueryParam.put(SharedConstants.SEARCH_DATE, searchDate);
        inputQueryParam.put(SharedConstants.WEEKS_OUT, weeksOut);
        return inputQueryParam;
    }
}