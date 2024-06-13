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

import static com.inttra.mercury.oceanschedules.util.SharedConstants.CMA_DESTINATION_KEY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.CMA_ORIGIN_KEY;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.CMA_SEARCH_BY_ARRIVAL;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.CMA_SEARCH_BY_DEPARTURE;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.CMA_SEARCH_RANGE_IN_DAYS;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class CmaClientTest {
    
    private static final String cmsResponseString = "[\n" +
            "    {\n" +
            "        \"shippingCompany\": \"0001\",\n" +
            "        \"solutionNo\": 1,\n" +
            "        \"transitTime\": 15,\n" +
            "        \"specificRoutings\": null,\n" +
            "        \"routingDetails\": [\n" +
            "            {\n" +
            "                \"pointFrom\": {\n" +
            "                    \"location\": {\n" +
            "                        \"name\": \"TOKYO\",\n" +
            "                        \"internalCode\": \"JPTYO\",\n" +
            "                        \"locationCodifications\": [\n" +
            "                            {\n" +
            "                                \"codificationType\": \"UN/Locode\",\n" +
            "                                \"codification\": \"JPTYO\"\n" +
            "                            }\n" +
            "                        ],\n" +
            "                        \"facility\": {\n" +
            "                            \"facilityType\": \"Terminal\",\n" +
            "                            \"internalCode\": \"JPTYODOHI\",\n" +
            "                            \"facilityCodifications\": null,\n" +
            "                            \"name\": \"TICT\"\n" +
            "                        }\n" +
            "                    },\n" +
            "                    \"callId\": null,\n" +
            "                    \"departureDateLocal\": \"2020-01-28T04:00:00+09:00\",\n" +
            "                    \"departureDateGmt\": \"2020-01-27T19:00:00Z\",\n" +
            "                    \"portCutoffDate\": null,\n" +
            "                    \"portCutoffDateGmt\": null,\n" +
            "                    \"vgmCutoffDate\": null,\n" +
            "                    \"vgmCutoffDateGmt\": null,\n" +
            "                    \"customsCutoffDate\": null,\n" +
            "                    \"customsCutoffDateGmt\": null,\n" +
            "                    \"cutOff\": {\n" +
            "                        \"portCutoff\": {\n" +
            "                            \"local\": \"2024-06-13T05:30:00+08:00\",\n" +
            "                            \"utc\": \"2024-06-12T21:30:00Z\"\n" +
            "                        },\n" +
            "                        \"vgm\": {\n" +
            "                            \"local\": \"2024-06-13T05:30:00+08:00\",\n" +
            "                            \"utc\": \"2024-06-12T21:30:00Z\"\n" +
            "                        },\n" +
            "                        \"standardBookingAcceptance\": {\n" +
            "                            \"local\": \"2024-06-13T05:30:00+08:00\",\n" +
            "                            \"utc\": \"2024-06-12T21:30:00Z\"\n" +
            "                        },\n" +
            "                        \"specialBookingAcceptance\": {\n" +
            "                            \"local\": \"2024-06-10T05:30:00+08:00\",\n" +
            "                            \"utc\": \"2024-06-09T21:30:00Z\"\n" +
            "                        },\n" +
            "                        \"shippingInstructionAcceptance\": {\n" +
            "                            \"local\": \"2024-06-12T11:00:00+08:00\",\n" +
            "                            \"utc\": \"2024-06-12T03:00:00Z\"\n" +
            "                        },\n" +
            "                        \"shippingInstructionFilingAcceptance\": {\n" +
            "                            \"local\": \"2024-06-12T11:00:00+08:00\",\n" +
            "                            \"utc\": \"2024-06-12T03:00:00Z\"\n" +
            "                        },\n" +
            "                        \"customsAcceptance\": {\n" +
            "                            \"local\": \"2024-06-11T09:00:00+08:00\",\n" +
            "                            \"utc\": \"2024-06-11T01:00:00Z\"\n" +
            "                        },\n" +
            "                        \"advanceFilingCutoff\": {\n" +
            "                            \"local\": \"2024-06-12T12:00:00+08:00\",\n" +
            "                            \"utc\": \"2024-06-12T04:00:00Z\"\n" +
            "                        },\n" +
            "                        \"earliestReceivingDate\": {\n" +
            "                            \"local\": \"2024-06-07T00:01:00+08:00\",\n" +
            "                            \"utc\": \"2024-06-06T16:01:00Z\"\n" +
            "                        }\n" +
            "                    }\n" +
            "                },\n" +
            "                \"pointTo\": {\n" +
            "                    \"location\": {\n" +
            "                        \"name\": \"YOKOHAMA\",\n" +
            "                        \"internalCode\": \"JPYOK\",\n" +
            "                        \"locationCodifications\": [\n" +
            "                            {\n" +
            "                                \"codificationType\": \"UN/Locode\",\n" +
            "                                \"codification\": \"JPYOK\"\n" +
            "                            }\n" +
            "                        ],\n" +
            "                        \"facility\": {\n" +
            "                            \"facilityType\": \"Terminal\",\n" +
            "                            \"internalCode\": \"JPYOKDHBC\",\n" +
            "                            \"facilityCodifications\": null,\n" +
            "                            \"name\": \"HONMOKU BC TERMINAL\"\n" +
            "                        }\n" +
            "                    },\n" +
            "                    \"callId\": null,\n" +
            "                    \"arrivalDateLocal\": \"2020-01-30T04:00:00+09:00\",\n" +
            "                    \"arrivalDateGmt\": \"2020-01-29T19:00:00Z\"\n" +
            "                },\n" +
            "                \"transportation\": {\n" +
            "                    \"transportationPhase\": null,\n" +
            "                    \"meanOfTransport\": \"TRUCK\",\n" +
            "                    \"vehicule\": null,\n" +
            "                    \"voyage\": {\n" +
            "                        \"voyageReference\": \"\",\n" +
            "                        \"service\": null\n" +
            "                    }\n" +
            "                },\n" +
            "                \"legTransitTime\": 2\n" +
            "            },\n" +
            "            {\n" +
            "                \"pointFrom\": {\n" +
            "                    \"location\": {\n" +
            "                        \"name\": \"YOKOHAMA\",\n" +
            "                        \"internalCode\": \"JPYOK\",\n" +
            "                        \"locationCodifications\": [\n" +
            "                            {\n" +
            "                                \"codificationType\": \"UN/Locode\",\n" +
            "                                \"codification\": \"JPYOK\"\n" +
            "                            }\n" +
            "                        ],\n" +
            "                        \"facility\": {\n" +
            "                            \"facilityType\": \"Terminal\",\n" +
            "                            \"internalCode\": \"JPYOKDHBC\",\n" +
            "                            \"facilityCodifications\": null,\n" +
            "                            \"name\": \"HONMOKU BC TERMINAL\"\n" +
            "                        }\n" +
            "                    },\n" +
            "                    \"callId\": \"50001049521\",\n" +
            "                    \"departureDateLocal\": \"2020-02-07T03:00:00+09:00\",\n" +
            "                    \"departureDateGmt\": \"2020-02-06T18:00:00Z\",\n" +
            "                    \"portCutoffDate\": \"2020-02-05T16:30:00+09:00\",\n" +
            "                    \"portCutoffDateGmt\": \"2020-02-05T07:30:00Z\",\n" +
            "                    \"vgmCutoffDate\": \"2020-02-05T16:30:00+09:00\",\n" +
            "                    \"vgmCutoffDateGmt\": \"2020-02-05T07:30:00Z\",\n" +
            "                    \"customsCutoffDate\": null,\n" +
            "                    \"customsCutoffDateGmt\": null\n" +
            "                },\n" +
            "                \"pointTo\": {\n" +
            "                    \"location\": {\n" +
            "                        \"name\": \"HONG KONG\",\n" +
            "                        \"internalCode\": \"HKHKG\",\n" +
            "                        \"locationCodifications\": [\n" +
            "                            {\n" +
            "                                \"codificationType\": \"UN/Locode\",\n" +
            "                                \"codification\": \"HKHKG\"\n" +
            "                            }\n" +
            "                        ],\n" +
            "                        \"facility\": {\n" +
            "                            \"facilityType\": \"Terminal\",\n" +
            "                            \"internalCode\": \"HKHKGDHIT\",\n" +
            "                            \"facilityCodifications\": null,\n" +
            "                            \"name\": \"HONG KONG INTL TERMINAL (HIT4)\"\n" +
            "                        }\n" +
            "                    },\n" +
            "                    \"callId\": \"50001049523\",\n" +
            "                    \"arrivalDateLocal\": \"2020-02-12T10:17:00+08:00\",\n" +
            "                    \"arrivalDateGmt\": \"2020-02-12T02:17:00Z\"\n" +
            "                },\n" +
            "                \"transportation\": {\n" +
            "                    \"transportationPhase\": null,\n" +
            "                    \"meanOfTransport\": \"Vessel\",\n" +
            "                    \"vehicule\": {\n" +
            "                        \"vehiculeType\": \"Vessel\",\n" +
            "                        \"vehiculeName\": \"CALANDRA\",\n" +
            "                        \"reference\": \"9445887\",\n" +
            "                        \"referenceType\": \"IMO\"\n" +
            "                    },\n" +
            "                    \"voyage\": {\n" +
            "                        \"voyageReference\": \"0JC1VS1MA\",\n" +
            "                        \"service\": {\n" +
            "                            \"code\": \"JMVNCMA\",\n" +
            "                            \"internalCode\": \"JMVCNC\"\n" +
            "                        }\n" +
            "                    }\n" +
            "                },\n" +
            "                \"legTransitTime\": 5\n" +
            "            }\n" +
            "        ]\n" +
            "    }\n" +
            "]";
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final DateTimeFormatter scheduleFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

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
        cmaClient = new CmaClient(externalServiceDefinition, client, elasticSearchClient,null);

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
        assertEquals("JMVNCMA", schedule.getServiceName());
        assertEquals("CALANDRA", schedule.getVesselName());
        assertEquals("0JC1VS1MA", schedule.getVoyageNumber());
        assertEquals("9445887", schedule.getImoNumber());
        assertEquals("JPTYO", schedule.getOriginUnloc());
        assertEquals("TICT", schedule.getOriginTerminal());
        assertEquals("HKHKG", schedule.getDestinationUnloc());
        assertEquals("HONG KONG INTL TERMINAL (HIT4)", schedule.getDestinationTerminal());
        assertEquals("2020-01-28 04:00:00", schedule.getOriginDepartureDate().format(scheduleFormatter));
        assertEquals("2020-02-12 10:17:00", schedule.getDestinationArrivalDate().format(scheduleFormatter));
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
        assertEquals("TRUCK", inttraLeg.getTransportName());
        assertEquals("TRUCK", inttraLeg.getTransportType());
        assertNull(inttraLeg.getConveyanceNumber());
        assertEquals("JPTYO", inttraLeg.getDepartureUnloc());
        assertEquals("TICT", inttraLeg.getDepartureTerminal());
        assertEquals("2020-01-28 04:00:00", inttraLeg.getDepartureDate().format(scheduleFormatter));
        assertEquals("JPYOK", inttraLeg.getArrivalUnloc());
        assertEquals("HONMOKU BC TERMINAL", inttraLeg.getArrivalTerminal());
        assertEquals("2020-01-30 04:00:00", inttraLeg.getArrivalDate().format(scheduleFormatter));
        assertFalse(inttraLeg.getTransshipmentIndicator());
        // Ignore carrier value. Duration will be calculated during Enrichment
        assertNull(inttraLeg.getTransitDuration());

        inttraLeg = schedule.getLegs().get(1);
        assertEquals(2, inttraLeg.getSequence().intValue());
        assertEquals("9445887", inttraLeg.getTransportID());
        assertEquals("JMVNCMA", inttraLeg.getServiceName());
        assertEquals(SharedConstants.LINER, inttraLeg.getTransportType());
        assertEquals("CALANDRA", inttraLeg.getTransportName());
        assertEquals("0JC1VS1MA", inttraLeg.getConveyanceNumber());
        assertEquals("JPYOK", inttraLeg.getDepartureUnloc());
        assertEquals("HONMOKU BC TERMINAL", inttraLeg.getDepartureTerminal());
        assertEquals("2020-02-07 03:00:00", inttraLeg.getDepartureDate().format(scheduleFormatter));
        assertEquals("HKHKG", inttraLeg.getArrivalUnloc());
        assertEquals("HONG KONG INTL TERMINAL (HIT4)", inttraLeg.getArrivalTerminal());
        assertEquals("2020-02-12 10:17:00", inttraLeg.getArrivalDate().format(scheduleFormatter));
        assertTrue(inttraLeg.getTransshipmentIndicator());
        // Ignore carrier value. Duration will be calculated during Enrichment
        assertNull(inttraLeg.getTransitDuration());

    }

    @Test
    public void invalidDepartureDate() throws IOException {
        String invalidCmsResponseString = cmsResponseString.replace("2020-01-28T04:00:00+09:00", "2019");
        List<CmaResult> invalidCmaResponse = mapper.readValue(invalidCmsResponseString, new TypeReference<List<CmaResult>>(){});
        List<InttraSchedule> schedules = cmaClient.mapCarrierResponseToSchedules(invalidCmaResponse);
        assertNull(schedules.get(0).getLegs().get(0).getDepartureDate());
    }
    @Test
    public void checkSetCutOffDates(){
        List<InttraSchedule> schedules = cmaClient.mapCarrierResponseToSchedules(cmaResponse);
        InttraSchedule schedule = schedules.get(0);
        assertEquals(cmaResponse.get(0).getRoutingDetails().size(), schedule.getLegs().size());
        assertEquals("2024-06-13T05:30", schedule.getTerminalCutoff().toString());
        assertEquals("2024-06-13T05:30", schedule.getBkCutoff().toString());
        assertEquals("2024-06-13T05:30", schedule.getVgmCutoff().toString());
        assertEquals("2024-06-12T11:00", schedule.getSiCutoff().toString());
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