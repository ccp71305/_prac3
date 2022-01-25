package com.inttra.mercury.oceanschedules.client.external.one;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.one.auth.OneAuthClient;
import com.inttra.mercury.oceanschedules.client.external.one.model.VslSkd;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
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
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(JMockit.class)
public class OneClientTest {
  private static final String oneResponseString =
      "{\n"
          + "    \"Transshipment\": [\n"
          + "        {\n"
          + "            \"scac\": \"ONEY\",\n"
          + "            \"carrierName\": \"OCEAN NETWORK EXPRESS\",\n"
          + "            \"serviceCode\": \"SX2\",\n"
          + "            \"serviceName\": \"EAST ASIA TRADE\",\n"
          + "            \"terminalCutoff\": \"2022-02-15 12:00:00\",\n"
          + "            \"terminalCutoffDay\": \"Tuesday\",\n"
          + "            \"docCutoff\": \"2022-02-14 12:00:00\",\n"
          + "            \"docCutoffDay\": \"Monday\",\n"
          + "            \"vgmCutoff\": \"2022-02-15 02:00:00\",\n"
          + "            \"vgmCutoffDay\": \"Tuesday\",\n"
          + "            \"vesselName\": \"ATACAMA\",\n"
          + "            \"voyageNumber\": \"202E\",\n"
          + "            \"imoNumber\": \"9718947\",\n"
          + "            \"originUnloc\": \"SGSIN\",\n"
          + "            \"originGeo\": [\n"
          + "                1.352079,\n"
          + "                103.819841\n"
          + "            ],\n"
          + "            \"originTerminal\": \"PSA (PORT OF SINGAPORE AUTHORITY)\",\n"
          + "            \"originDepartureDateEstimated\": \"2022-02-17 14:00:00\",\n"
          + "            \"originDepartureDateActual\": \"\",\n"
          + "            \"destinationUnloc\": \"USHNL\",\n"
          + "            \"destinationGeo\": [\n"
          + "                21.306939999999997,\n"
          + "                -157.85833\n"
          + "            ],\n"
          + "            \"destinationTerminal\": \"PIER 1 - PORT OF HONOLULU\",\n"
          + "            \"destinationArrivalDateEstimated\": \"2022-03-24 05:00:00\",\n"
          + "            \"destinationArrivalDateActual\": \"\",\n"
          + "            \"transitDurationHrsUtc\": 813,\n"
          + "            \"legs\": [\n"
          + "                {\n"
          + "                    \"sequence\": 1,\n"
          + "                    \"serviceCode\": \"SX2\",\n"
          + "                    \"serviceName\": \"EAST COAST SOUTH AMERICA EXPRESS 2\",\n"
          + "                    \"transportType\": \"Ocean Vessel\",\n"
          + "                    \"transportName\": \"ATACAMA\",\n"
          + "                    \"conveyanceNumber\": \"202E\",\n"
          + "                    \"transportID\": \"9718947\",\n"
          + "                    \"departureUnloc\": \"SGSIN\",\n"
          + "                    \"departureGeo\": [\n"
          + "                        1.352079,\n"
          + "                        103.819841\n"
          + "                    ],\n"
          + "                    \"departureTerminal\": \"PSA (PORT OF SINGAPORE AUTHORITY)\",\n"
          + "                    \"departureDateEstimated\": \"2022-02-17 14:00:00\",\n"
          + "                    \"departueDateActual\": \"\",\n"
          + "                    \"arrivalUnloc\": \"KRPUS\",\n"
          + "                    \"arrivalGeo\": [\n"
          + "                        35.07846,\n"
          + "                        128.83302\n"
          + "                    ],\n"
          + "                    \"arrivalTerminal\": \"PNC (PUSAN NEWPORT COMPANY)\",\n"
          + "                    \"arrivalDateEstimated\": \"2022-02-25 11:00:00\",\n"
          + "                    \"arrivalDateActual\": \"\",\n"
          + "                    \"transitDurationHrsUtc\": 190,\n"
          + "                    \"transshipmentIndicator\": false\n"
          + "                },\n"
          + "                {\n"
          + "                    \"sequence\": 2,\n"
          + "                    \"serviceCode\": \"AHX\",\n"
          + "                    \"serviceName\": \"ASIA HAWAII EXPRESS\",\n"
          + "                    \"transportType\": \"Ocean Vessel\",\n"
          + "                    \"transportName\": \"KALAMAZOO\",\n"
          + "                    \"conveyanceNumber\": \"023E\",\n"
          + "                    \"transportID\": \"9611058\",\n"
          + "                    \"departureUnloc\": \"KRPUS\",\n"
          + "                    \"departureGeo\": [\n"
          + "                        35.0806,\n"
          + "                        128.78973\n"
          + "                    ],\n"
          + "                    \"departureTerminal\": \"HANJIN BUSAN NEW PORT COMPANY(HJNC)\",\n"
          + "                    \"departureDateEstimated\": \"2022-03-08 15:00:00\",\n"
          + "                    \"departueDateActual\": \"\",\n"
          + "                    \"arrivalUnloc\": \"USHNL\",\n"
          + "                    \"arrivalGeo\": [\n"
          + "                        21.306939999999997,\n"
          + "                        -157.85833\n"
          + "                    ],\n"
          + "                    \"arrivalTerminal\": \"PIER 1 - PORT OF HONOLULU\",\n"
          + "                    \"arrivalDateEstimated\": \"2022-03-24 05:00:00\",\n"
          + "                    \"arrivalDateActual\": \"\",\n"
          + "                    \"transitDurationHrsUtc\": 355,\n"
          + "                    \"transshipmentIndicator\": true\n"
          + "                }\n"
          + "            ]\n"
          + "        }\n"
          + "    ]\n"
          + " }";

    private static final ObjectMapper mapper = new ObjectMapper();
    private static final DateTimeFormatter scheduleFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String ONEY = "ONEY";
    String URI = "https://apis-test.one-line.com";

    @Mocked
    Client client;

    @Mocked
    ElasticSearchClient elasticSearchClient;

    ExternalServiceDefinition externalServiceDefinition;
    OneClient oneClient;
    OneAuthClient oneAuthClient;
    OceanSchedulesConfig osConfig;
    VslSkd oneResponse;

    @Before
    public void setUp() throws Exception {
        externalServiceDefinition = new ExternalServiceDefinition();
        externalServiceDefinition.setMethod(HttpMethod.GET);
        externalServiceDefinition.setName("one");
        externalServiceDefinition.setRetry(1);
        externalServiceDefinition.setScacs(Arrays.asList(ONEY));
        externalServiceDefinition.setUri(URI);
        osConfig = new OceanSchedulesConfig();
        oneAuthClient = new OneAuthClient(client, osConfig);
        oneClient = new OneClient(externalServiceDefinition, client, elasticSearchClient, oneAuthClient);

        oneResponse = mapper.readValue(oneResponseString, new TypeReference<VslSkd>(){});
    }

    @Test
    public void validMapInputQueryParamsToCarrierRequestQueryParams() {
        String origin = "SGSIN";
        String dest = "USHNL";
        String dateType = SearchDateType.ByDepartureDate.name();
        String searchDate = "2022-01-15";
        String directOnly = "false";
        int weeksOut = 2;
        Map<String, Object> userRequest = buildRequest(origin, dest, dateType, searchDate, weeksOut, directOnly);
        MultivaluedMap<String, Object> oneRequest = oneClient.mapInputQueryParamsToCarrierRequestQueryParams(userRequest);
        assertEquals(origin,oneRequest.getFirst(OneClient.ONE_ORIGIN_PORT));
        assertEquals(dest, oneRequest.getFirst(OneClient.ONE_DESTINATION_PORT));
        assertEquals(searchDate, oneRequest.getFirst(SharedConstants.SEARCH_DATE));
        assertEquals(weeksOut, oneRequest.getFirst(SharedConstants.WEEKS_OUT));
    }

    @Test
    public void getResponseType() {
        GenericType<VslSkd> expectedType = new GenericType<VslSkd>() {};
        Object responseType = oneClient.getResponseType();
        assertEquals(expectedType, responseType);
    }

    @Test
    public void validMapCarrierResponseToSchedules() {
        List<InttraSchedule> schedules = oneClient.mapCarrierResponseToSchedules(oneResponse);

        InttraSchedule schedule = schedules.get(0);
        assertEquals(oneResponse.getTranshipmentScheduleList().size(), schedules.size());
        assertEquals(ONEY, schedule.getScac());
        assertEquals("EAST ASIA TRADE", schedule.getServiceName());
        assertEquals("ATACAMA", schedule.getVesselName());
        assertEquals("202E", schedule.getVoyageNumber());
        assertEquals("9718947", schedule.getImoNumber());
        assertEquals("SGSIN", schedule.getOriginUnloc());
        assertEquals("PSA (PORT OF SINGAPORE AUTHORITY)", schedule.getOriginTerminal());
        assertEquals("USHNL", schedule.getDestinationUnloc());
        assertEquals("PIER 1 - PORT OF HONOLULU", schedule.getDestinationTerminal());
        assertEquals("2022-02-17 14:00:00", schedule.getOriginDepartureDate().format(scheduleFormatter));
        assertEquals("2022-03-24 05:00:00", schedule.getDestinationArrivalDate().format(scheduleFormatter));
        assertEquals("2022-02-15 12:00:00", schedule.getTerminalCutoff().format(scheduleFormatter));
        assertNotNull(schedule.getTotalDuration());
        assertEquals("transshipment", schedule.getScheduleType());
    }

    @Test
    public void validLegMapCarrierResponseToSchedules() {
        List<InttraSchedule> schedules = oneClient.mapCarrierResponseToSchedules(oneResponse);
        InttraSchedule schedule = schedules.get(0);
        assertEquals(oneResponse.getTranshipmentScheduleList().get(0).getLegs().size(), schedule.getLegs().size());

        InttraLeg inttraLeg = schedule.getLegs().get(0);
        assertEquals(1, inttraLeg.getSequence().intValue());
        assertEquals("9718947", inttraLeg.getTransportID());
        assertEquals("EAST COAST SOUTH AMERICA EXPRESS 2", inttraLeg.getServiceName());
        assertEquals("ATACAMA", inttraLeg.getTransportName());
        assertEquals("202E", inttraLeg.getConveyanceNumber());
        assertEquals("SGSIN", inttraLeg.getDepartureUnloc());
        assertEquals("PSA (PORT OF SINGAPORE AUTHORITY)", inttraLeg.getDepartureTerminal());
        assertEquals("2022-02-17 14:00:00", inttraLeg.getDepartureDate().format(scheduleFormatter));
        assertEquals("KRPUS", inttraLeg.getArrivalUnloc());
        assertEquals("PNC (PUSAN NEWPORT COMPANY)", inttraLeg.getArrivalTerminal());
        assertEquals("2022-02-25 11:00:00", inttraLeg.getArrivalDate().format(scheduleFormatter));
        assertFalse(inttraLeg.getTransshipmentIndicator());
        assertNotNull(inttraLeg.getTransitDuration());

        inttraLeg = schedule.getLegs().get(1);
        assertEquals(2, inttraLeg.getSequence().intValue());
        assertEquals("9611058", inttraLeg.getTransportID());
        assertEquals("ASIA HAWAII EXPRESS", inttraLeg.getServiceName());
        assertEquals("KALAMAZOO", inttraLeg.getTransportName());
        assertEquals("023E", inttraLeg.getConveyanceNumber());
        assertEquals("KRPUS", inttraLeg.getDepartureUnloc());
        assertEquals("HANJIN BUSAN NEW PORT COMPANY(HJNC)", inttraLeg.getDepartureTerminal());
        assertEquals("2022-03-08 15:00:00", inttraLeg.getDepartureDate().format(scheduleFormatter));
        assertEquals("USHNL", inttraLeg.getArrivalUnloc());
        assertEquals("PIER 1 - PORT OF HONOLULU", inttraLeg.getArrivalTerminal());
        assertEquals("2022-03-24 05:00:00", inttraLeg.getArrivalDate().format(scheduleFormatter));
        assertTrue(inttraLeg.getTransshipmentIndicator());
        assertNotNull(inttraLeg.getTransitDuration());
    }

    @Test
    public void invalidDepartureDate() throws IOException {
        String invalidOneResponseString = oneResponseString.replace("2022-02-17 14:00:00", "2019");
        VslSkd invalidOneResponse = mapper.readValue(invalidOneResponseString, new TypeReference<VslSkd>(){});
        List<InttraSchedule> schedules = oneClient.mapCarrierResponseToSchedules(invalidOneResponse);
        assertNull(schedules.get(0).getLegs().get(0).getDepartureDate());
    }

    private Map<String, Object> buildRequest(String origin,
                                             String destination,
                                             String dateType,
                                             String searchDate,
                                             int weeksOut,
                                             String directOnly) {
        Map<String, Object> inputQueryParam = new HashMap<>();
        inputQueryParam.put(SharedConstants.ORIGIN_PORT, origin);
        inputQueryParam.put(SharedConstants.DESTINATION_PORT, destination);
        inputQueryParam.put(SharedConstants.SEARCH_DATE_TYPE, dateType);
        inputQueryParam.put(SharedConstants.SEARCH_DATE, searchDate);
        inputQueryParam.put(SharedConstants.WEEKS_OUT, weeksOut);
        inputQueryParam.put(SharedConstants.DIRECT_ONLY, directOnly);
        return inputQueryParam;
    }
}
