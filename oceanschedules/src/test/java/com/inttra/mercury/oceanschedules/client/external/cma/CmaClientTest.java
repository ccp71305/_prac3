package com.inttra.mercury.oceanschedules.client.external.cma;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.client.CommonClient;
import com.inttra.mercury.oceanschedules.client.external.cma.model.CmaResult;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.rto.SearchDateType;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import javax.ws.rs.HttpMethod;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedMap;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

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
    private static final String CMA_ORIGIN_KEY = "portOfLoading";
    private static final String CMA_DESTINATION_KEY = "portOfDischarge";
    private static final String CMA_SEARCH_BY_DEPARTURE = "sailingDate";
    private static final String CMA_SEARCH_BY_ARRIVAL = "arrivalDate";
    private static final String CMA_SEARCH_RANGE_IN_DAYS = "searchRange";

    String CMDU = "CMDU";
    String URI = "http;//cma.com/api";
    ExternalServiceDefinition externalServiceDefinition;

    @Mocked
    CommonClient commonClient;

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
        cmaClient = new CmaClient(externalServiceDefinition, commonClient, elasticSearchClient);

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
        List<Schedule> schedules = cmaClient.mapCarrierResponseToSchedules(cmaResponse);
        Schedule schedule = schedules.get(0);
        String s = mapper.writeValueAsString(schedule);
        System.out.println(s);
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
        assertEquals(35, schedule.getTotalDuration().intValue());
        assertEquals("transshipment", schedule.getScheduleType());
    }

    private Map<String, Object> buildRequest(String origin,
                                             String destination,
                                             String dateType,
                                             String searchDate,
                                             int weeksOut) {
        Map<String, Object> inputQueryParam = new HashMap<>();
        inputQueryParam.put(ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute(), origin);
        inputQueryParam.put(ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute(), destination);
        inputQueryParam.put(ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE.getAttribute(), dateType);
        inputQueryParam.put(ScheduleSearchRequiredCriteria.SEARCH_DATE.getAttribute(), searchDate);
        inputQueryParam.put(ScheduleSearchRequiredCriteria.WEEKS_OUT.getAttribute(), weeksOut);
        return inputQueryParam;
    }

}