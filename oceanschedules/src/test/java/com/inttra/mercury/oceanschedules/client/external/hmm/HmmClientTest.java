package com.inttra.mercury.oceanschedules.client.external.hmm;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.hmm.model.HmmRequest;
import com.inttra.mercury.oceanschedules.client.external.hmm.model.HmmResponse;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.persistence.cache.RealTimeCacheDao;
import com.inttra.mercury.oceanschedules.util.SharedConstants;
import jakarta.ws.rs.HttpMethod;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedMap;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;


public class HmmClientTest {

    private static final String hmmResponseString = "{\n" +
            "    \"resultData\": [\n" +
            "\n" +
            "        {\n" +
            "            \"globaRouteMapNo\": \"P241017085639613\",\n" +
            "            \"loadingPortName\": \"QINGDAO, CHINA\",\n" +
            "            \"loadingPortCode\": \"CNTAO\",\n" +
            "            \"loadingTerminalName\": \"Qingdao New Qianwan Container Terminal\",\n" +
            "            \"loadingTerminalCode\": \"CNTAOQCN\",\n" +
            "            \"vesselOperatorName\": \"YML\",\n" +
            "            \"departureDate\": \"2024-10-16T16:00:00\",\n" +
            "            \"arrivalDate\": \"2024-11-05T08:00:00\",\n" +
            "            \"dischargePortName\": \"LOS ANGELES, CA\",\n" +
            "            \"dischargePortCode\": \"USLAX\",\n" +
            "            \"dischargeTerminalName\": \"TRAPAC TERMINAL, LOS\",\n" +
            "            \"dischargeTerminalCode\": \"USLAXTPC\",\n" +
            "            \"totalTransitDay\": 30,\n" +
            "            \"porFacilityName\": \"CSX WORLD TERMINALS YANTAI CO., LTD.\",\n" +
            "            \"porFacilityCode\": \"CNYNTCSX\",\n" +
            "            \"deliveryFacilityName\": \"UNION PACIFIC - GLOBAL IIII\",\n" +
            "            \"deliveryFaciltyCode\": \"USCHIUP4\",\n" +
            "            \"inlandCutOffTime\": \"2024-10-07T15:04:48\",\n" +
            "            \"cargoCutOffTime\": \"2024-10-14T05:00:00\",\n" +
            "            \"docuCutOffTime\": \"2024-10-14T05:00:00\",\n" +
            "            \"outboundInland\": {\n" +
            "                \"fromLocationName\": \"YANTAI, SHANDONG, CHINA\",\n" +
            "                \"fromUnLocationCode\": \"CNYNT\",\n" +
            "                \"toLocationName\": \"QINGDAO, CHINA\",\n" +
            "                \"toUnLocationCode\": \"CNTAO\",\n" +
            "                \"fromLocationDepatureDate\": \"2024-10-13T05:00:00\",\n" +
            "                \"toLocationArrivalDate\": \"2024-10-14T05:00:00\",\n" +
            "                \"transMode\": \"Barge\"\n" +
            "            },\n" +
            "            \"vessel\": [\n" +
            "                {\n" +
            "                    \"vesselSequence\": 1,\n" +
            "                    \"vesselName\": \"YM TRAVEL\",\n" +
            "                    \"lloydRegisterNo\": \"9878503\",\n" +
            "                    \"vesselCode\": \"JTRV\",\n" +
            "                    \"voyageNumber\": \"0019E\",\n" +
            "                    \"vesselLoop\": \"PS6\",\n" +
            "                    \"loadPort\": \"QINGDAO, CHINA\",\n" +
            "                    \"loadPortCode\": \"CNTAO\",\n" +
            "                    \"dischargePort\": \"LOS ANGELES, CA\",\n" +
            "                    \"dischargePortCode\": \"USLAX\",\n" +
            "                    \"vesselDepartureDate\": \"2024-10-16T16:00:00\",\n" +
            "                    \"vesselArrivalDate\": \"2024-11-05T08:00:00\"\n" +
            "                },\n" +
            "                {\n" +
            "                    \"vesselSequence\": 2\n" +
            "                },\n" +
            "                {\n" +
            "                    \"vesselSequence\": 3\n" +
            "                },\n" +
            "                {\n" +
            "                    \"vesselSequence\": 4\n" +
            "                }\n" +
            "            ],\n" +
            "            \"inboundInland\": {\n" +
            "                \"fromLocationName\": \"LOS ANGELES, CA\",\n" +
            "                \"fromUnLocationCode\": \"USLAX\",\n" +
            "                \"toLocationName\": \"CHICAGO, IL\",\n" +
            "                \"toUnLocationCode\": \"USCHI\",\n" +
            "                \"fromLocationDepatureDate\": \"2024-11-11T07:00:00\",\n" +
            "                \"toLocationArrivalDate\": \"2024-11-12T07:00:00\",\n" +
            "                \"transMode\": \"Rail\"\n" +
            "            }\n" +
            "        }\n" +
            "\n" +
            "   ],\n" +
            "    \"resultCode\": \"Success\",\n" +
            "    \"resultMessage\": \"Success\"\n" +
            "}";

    private static final ObjectMapper mapper = new ObjectMapper();
    private static final DateTimeFormatter scheduleFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String HDMU = "HDMU";
    String URI = "http://apigw.hmm21.com/gateway/ptpSchedule/v1/port-to-port-schedule";

    @Mocked
    Client client;

    @Mocked
    ElasticSearchClient elasticSearchClient;

    ExternalServiceDefinition externalServiceDefinition;
    HmmClient hmmClient;
    OceanSchedulesConfig osConfig;
    HmmResponse hmmResponse;
    RealTimeCacheDao realTimeCacheDao;

    @Before
    public void setUp() throws Exception {
        externalServiceDefinition = new ExternalServiceDefinition();
        externalServiceDefinition.setMethod(HttpMethod.GET);
        externalServiceDefinition.setName("hmm");
        externalServiceDefinition.setRetry(1);
        externalServiceDefinition.setScacs(Arrays.asList(HDMU));
        externalServiceDefinition.setUri(URI);
        osConfig = new OceanSchedulesConfig();
        hmmClient = new HmmClient(externalServiceDefinition, client, elasticSearchClient,realTimeCacheDao);
        hmmResponse = mapper.readValue(hmmResponseString, new TypeReference<HmmResponse>(){});
    }

    @Test
    public void mapInputQueryParamsToCarrierRequestQueryParams() {
        String origin = "ORIGIN";
        String dest = "DESTINATION";
        String searchDate = "2024-12-10";
        int weeksOut = 1;

        HmmRequest hmmRequest = new HmmRequest();
        hmmRequest.setFromLocationCode(origin);
        hmmRequest.setReceiveTermCode("CY");
        hmmRequest.setToLocationCode(dest);
        hmmRequest.setDeliveryTermCode("CY");
        hmmRequest.setWeekTerm("1");
        hmmRequest.setPeriodDate("20241210");
        hmmRequest.setWebSort("D");
        hmmRequest.setWebPriority("A");

        JsonNode expectedJsonNode = mapper.valueToTree(hmmRequest);

        Map<String, Object> userRequest = buildRequest(origin, dest, searchDate, weeksOut);
        MultivaluedMap<String, Object> hmmRequestResult = hmmClient.mapInputQueryParamsToCarrierRequestQueryParams(userRequest);
        assertEquals(expectedJsonNode ,hmmRequestResult.get(HmmClient.HMM_SCAC+HmmClient.PAYLOAD).get(0));

    }

    @Test
    public void mapCarrierResponseToSchedulesSummary() {

        List<InttraSchedule> schedules = hmmClient.mapCarrierResponseToSchedules(hmmResponse);

        InttraSchedule schedule = schedules.get(0);
        assertEquals(hmmResponse.getResultData().size(), schedules.size());
        assertEquals(HDMU, schedule.getScac());
        assertEquals("PS6", schedule.getServiceName());
        assertEquals("YM TRAVEL", schedule.getVesselName());
        assertEquals("0019E", schedule.getVoyageNumber());
        assertEquals("9878503", schedule.getImoNumber());
        assertEquals("CNYNT", schedule.getOriginUnloc());
        assertEquals(null,schedule.getOriginTerminal());
        assertEquals("USCHI", schedule.getDestinationUnloc());
        assertEquals(null, schedule.getDestinationTerminal());
        assertEquals("2024-10-13 05:00:00", schedule.getOriginDepartureDate().format(scheduleFormatter));
        assertEquals("2024-11-12 07:00:00", schedule.getDestinationArrivalDate().format(scheduleFormatter));
        assertEquals("2024-10-14 05:00:00", schedule.getTerminalCutoff().format(scheduleFormatter));
        assertEquals("2024-10-14 05:00:00", schedule.getSiCutoff().format(scheduleFormatter));
        assertNull(schedule.getTotalDuration());
        assertEquals("transshipment", schedule.getScheduleType());
    }

    @Test
    public void mapCarrierResponseToSchedulesLegs() {
        List<InttraSchedule> schedules = hmmClient.mapCarrierResponseToSchedules(hmmResponse);
        InttraSchedule schedule = schedules.get(0);
        assertEquals(3, schedule.getLegs().size());

        InttraLeg inttraLeg = schedule.getLegs().get(0);
        assertEquals(1, inttraLeg.getSequence().intValue());
        assertEquals(null, inttraLeg.getTransportID());
        assertEquals(null, inttraLeg.getServiceName());
        assertEquals("Barge", inttraLeg.getTransportName());
        assertEquals("Barge", inttraLeg.getTransportType());
        assertEquals(null, inttraLeg.getConveyanceNumber());
        assertEquals("CNYNT", inttraLeg.getDepartureUnloc());
        assertEquals(null, inttraLeg.getDepartureTerminal());
        assertEquals("2024-10-13 05:00:00", inttraLeg.getDepartureDate().format(scheduleFormatter));
        assertEquals("CNTAO", inttraLeg.getArrivalUnloc());
        assertEquals(null, inttraLeg.getArrivalTerminal());
        assertEquals("2024-10-14 05:00:00", inttraLeg.getArrivalDate().format(scheduleFormatter));
        assertFalse(inttraLeg.getTransshipmentIndicator());
        assertNull(inttraLeg.getTransitDuration());


        inttraLeg = schedule.getLegs().get(1);
        assertEquals(2, inttraLeg.getSequence().intValue());
        assertEquals("9878503", inttraLeg.getTransportID());
        assertEquals("PS6", inttraLeg.getServiceName());
        assertEquals("YM TRAVEL", inttraLeg.getTransportName());
        assertEquals(SharedConstants.LINER, inttraLeg.getTransportType());
        assertEquals("0019E", inttraLeg.getConveyanceNumber());
        assertEquals("CNTAO", inttraLeg.getDepartureUnloc());
        assertEquals(null, inttraLeg.getDepartureTerminal());
        assertEquals("2024-10-16 16:00:00", inttraLeg.getDepartureDate().format(scheduleFormatter));
        assertEquals("USLAX", inttraLeg.getArrivalUnloc());
        assertEquals(null, inttraLeg.getArrivalTerminal());
        assertEquals("2024-11-05 08:00:00", inttraLeg.getArrivalDate().format(scheduleFormatter));
        assertTrue(inttraLeg.getTransshipmentIndicator());
        assertNull(inttraLeg.getTransitDuration());

        inttraLeg = schedule.getLegs().get(2);
        assertEquals(3, inttraLeg.getSequence().intValue());
        assertEquals(null, inttraLeg.getTransportID());
        assertEquals(null, inttraLeg.getServiceName());
        assertEquals("Rail", inttraLeg.getTransportName());
        assertEquals("Rail", inttraLeg.getTransportType());
        assertEquals(null, inttraLeg.getConveyanceNumber());
        assertEquals("USLAX", inttraLeg.getDepartureUnloc());
        assertEquals(null, inttraLeg.getDepartureTerminal());
        assertEquals("2024-11-11 07:00:00", inttraLeg.getDepartureDate().format(scheduleFormatter));
        assertEquals("USCHI", inttraLeg.getArrivalUnloc());
        assertEquals(null, inttraLeg.getArrivalTerminal());
        assertEquals("2024-11-12 07:00:00", inttraLeg.getArrivalDate().format(scheduleFormatter));
        assertTrue(inttraLeg.getTransshipmentIndicator());
        assertNull(inttraLeg.getTransitDuration());

    }

    @Test
    public void getResponseType() {
        GenericType<HmmResponse> expectedType = new GenericType<HmmResponse>() {};
        Object responseType = hmmClient.getResponseType();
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
        return inputQueryParam;
    }
}