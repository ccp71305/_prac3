package com.inttra.mercury.oceanschedules.client.external.spil;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.TestHelper;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.spil.model.SpilRequest;
import com.inttra.mercury.oceanschedules.client.external.spil.model.SpilResponse;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import javax.ws.rs.HttpMethod;
import javax.ws.rs.client.Client;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedMap;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.inttra.mercury.oceanschedules.util.SharedConstants.SCACS;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

@RunWith(JMockit.class)
public class SpilClientTest {
    private static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final TestHelper helper = new TestHelper();
    private static final String spilResponseString = "{\n" +
            "    \"data\": [\n" +
            "        {\n" +
            "            \"services\": [\n" +
            "                {\n" +
            "                    \"bkCutoff\": \"12\\/07\\/2019 23:59\",\n" +
            "                    \"vgmCutoff\": null,\n" +
            "                    \"originTerminal\": null,\n" +
            "                    \"vesselName\": \"Muli Anim\",\n" +
            "                    \"terminalCutoff\": null,\n" +
            "                    \"siCutoff\": \"16\\/07\\/2019 11:40\",\n" +
            "                    \"voyageNumber\": \"25\\/2019\",\n" +
            "                    \"destinationTerminal\": \"Jakarta Port\",\n" +
            "                    \"serviceName\": \"Ternate - Jakarta\",\n" +
            "                    \"reeferCutoff\": null,\n" +
            "                    \"imoNumber\": \"9310501\",\n" +
            "                    \"hazBkCutoff\": null,\n" +
            "                    \"scac\": \"SPNU\",\n" +
            "                    \"originUnloc\": \"IDTTE\",\n" +
            "                    \"transitDuration\": null,\n" +
            "                    \"carrierName\": \"SPIL\",\n" +
            "                    \"legs\": null,\n" +
            "                    \"destinationArrivalDate\": \"22\\/09\\/2019 12:40\",\n" +
            "                    \"originDepartureDate\": \"16\\/07\\/2019 11:40\",\n" +
            "                    \"destinationUnloc\": \"IDJKT\"\n" +
            "                }\n" +
            "            ]\n" +
            "        }\n" +
            "    ],\n" +
            "    \"isSuccess\": \"yes\",\n" +
            "    \"msg\": \"success\"\n" +
            "}";

    private static final ObjectMapper mapper = new ObjectMapper();

    ExternalServiceDefinition externalServiceDefinition;

    @Mocked
    Client client;

    @Mocked
    ElasticSearchClient elasticSearchClient;

    SpilClient spilClient;
    SpilResponse spilResponse;

    @Before
    public void setUp() throws Exception {
        externalServiceDefinition = new ExternalServiceDefinition();
        externalServiceDefinition.setMethod(HttpMethod.POST);
        externalServiceDefinition.setName(TestHelper.SPNU);
        externalServiceDefinition.setRetry(1);
        externalServiceDefinition.setScacs(Arrays.asList("SPNU"));
        externalServiceDefinition.setUri("http://api.spil.co.id:6492/spilapi/api/services.json");

        spilClient = new SpilClient(externalServiceDefinition, client, elasticSearchClient);
        spilResponse = mapper.readValue(spilResponseString, SpilResponse.class);
    }

    @Test
    public void mapInputQueryParamsToCarrierRequestPayload() {
        Map<String, Object> userRequest = helper.buildSingleDefaultRequest();
        userRequest.put(SCACS, TestHelper.SPNU);
        MultivaluedMap<String, Object> requestMap = spilClient.mapInputQueryParamsToCarrierRequestQueryParams(userRequest);
        Map<String, Object> carrierRequestMap = new HashMap<>();
        for (String key: requestMap.keySet()) {
            carrierRequestMap.put(key, requestMap.getFirst(key));
        }

        SpilRequest request = mapper.convertValue(carrierRequestMap, new TypeReference<SpilRequest>() {});
        assertEquals(TestHelper.DEFAULT_ORIGIN, request.getOriginPort());
        assertEquals(TestHelper.DEFAULT_DESTINATION, request.getDestinationPort());
        assertEquals(TestHelper.DEFAULT_SEARCH_DATE.replaceAll("-","") , request.getStartDate());
        assertEquals(TestHelper.DEFAULT_END_DATE.replaceAll("-","") , request.getEndDate());
    }

    @Test
    public void getResponseType() {
        GenericType<SpilResponse> expectedType = new GenericType<SpilResponse>() {};
        Object responseType = spilClient.getResponseType();
        assertEquals(expectedType, responseType);
    }

    @Test
    public void mapCarrierResponseToSchedules() {
        List<InttraSchedule> schedules = spilClient.mapCarrierResponseToSchedules(spilResponse);
        InttraSchedule schedule = schedules.get(0);
        assertEquals(TestHelper.SPNU, schedule.getScac());
        assertEquals("Ternate - Jakarta", schedule.getServiceName());
        assertEquals("Muli Anim", schedule.getVesselName());
        assertEquals("25/2019", schedule.getVoyageNumber());
        assertEquals("9310501", schedule.getImoNumber());
        assertEquals("IDTTE", schedule.getOriginUnloc());
        assertNull(schedule.getOriginTerminal());
        assertEquals("IDJKT", schedule.getDestinationUnloc());
        assertEquals("Jakarta Port", schedule.getDestinationTerminal());
        assertEquals("2019-07-16 11:40:00", schedule.getOriginDepartureDate().format(dateTimeFormatter));
        assertEquals("2019-09-22 12:40:00", schedule.getDestinationArrivalDate().format(dateTimeFormatter));
        assertEquals("2019-07-12 23:59:00", schedule.getBkCutoff().format(dateTimeFormatter));
        assertEquals("2019-07-16 11:40:00", schedule.getSiCutoff().format(dateTimeFormatter));
        assertEquals("2019-07-12 23:59:00", schedule.getTerminalCutoff().format(dateTimeFormatter));
        assertNull(schedule.getTotalDuration());
        assertEquals("direct", schedule.getScheduleType());
    }

    @Test
    public void noResponse() {
        List<InttraSchedule> schedules = spilClient.mapCarrierResponseToSchedules(null);
        assertEquals(0, schedules.size());
    }

    public void nullServices() {
        List<InttraSchedule> schedules = spilClient.mapCarrierResponseToSchedules(new SpilResponse());
        assertEquals(0, schedules.size());
    }

    public void emptyServices() {
        SpilResponse spilResponse = new SpilResponse();
        spilResponse.setData(new ArrayList<>());
        List<InttraSchedule> schedules = spilClient.mapCarrierResponseToSchedules(spilResponse);
        assertEquals(0, schedules.size());
    }
}