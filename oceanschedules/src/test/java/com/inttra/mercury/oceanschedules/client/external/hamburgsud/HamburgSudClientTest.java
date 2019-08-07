package com.inttra.mercury.oceanschedules.client.external.hamburgsud;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.TestHelper;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.hamburgsud.model.HsSchedule;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.util.SharedConstants;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import javax.ws.rs.HttpMethod;
import javax.ws.rs.client.Client;
import javax.ws.rs.core.MultivaluedMap;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static com.inttra.mercury.TestHelper.SUDU;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

@RunWith(JMockit.class)
public class HamburgSudClientTest {
    
    private final static String hsResponseStr = "[\n" +
            "    {\n" +
            "        \"routing\": {\n" +
            "            \"commercialTransitTime\": 27,\n" +
            "            \"totalTransitTime\": 28,\n" +
            "            \"idleTime\": 0\n" +
            "        },\n" +
            "        \"leg\": [\n" +
            "            {\n" +
            "                \"from\": {\n" +
            "                    \"unlocode\": \"CNSHA\",\n" +
            "                    \"facilityCode\": \"CNSHASGCT\",\n" +
            "                    \"facilityName\": \"SHANGHAI GUANDONG INT'L CONTAINER TERMINAL\"\n" +
            "                },\n" +
            "                \"to\": {\n" +
            "                    \"unlocode\": \"USLGB\",\n" +
            "                    \"facilityCode\": \"USLGBTTIT\",\n" +
            "                    \"facilityName\": \"TOTAL TERMINALS - PIER T\"\n" +
            "                },\n" +
            "                \"transportMode\": \"Liner\",\n" +
            "                \"isTransshipment\": false,\n" +
            "                \"cargoCutOffLT\": \"2019-07-13T14:00:00Z\",\n" +
            "                \"cargoCutOffUTC\": \"2019-07-13T14:00:00Z\",\n" +
            "                \"expectedDepartureLT\": \"2019-07-15T16:10:00Z\",\n" +
            "                \"expectedDepartureUTC\": \"2019-07-15T16:10:00Z\",\n" +
            "                \"expectedArrivalLT\": \"2019-08-07T15:00:00Z\",\n" +
            "                \"expectedArrivalUTC\": \"2019-08-07T15:00:00Z\",\n" +
            "                \"cargoAvailabilityLT\": \"2019-08-10T03:00:00Z\",\n" +
            "                \"vessel\": {\n" +
            "                    \"name\": \"MAERSK ALFIRK\",\n" +
            "                    \"imo\": 9342516,\n" +
            "                    \"voyage\": \"928N\"\n" +
            "                }\n" +
            "            },\n" +
            "            {\n" +
            "                \"from\": {\n" +
            "                    \"unlocode\": \"USLGB\",\n" +
            "                    \"facilityCode\": \"USLGBTTIT\",\n" +
            "                    \"facilityName\": \"TOTAL TERMINALS - PIER T\"\n" +
            "                },\n" +
            "                \"to\": {\n" +
            "                    \"unlocode\": \"USSPQ\"\n" +
            "                },\n" +
            "                \"transportMode\": \"Truck\",\n" +
            "                \"cargoCutOffLT\": \"2019-08-10T03:00:00Z\",\n" +
            "                \"cargoCutOffUTC\": \"2019-08-10T03:00:00Z\",\n" +
            "                \"expectedDepartureLT\": \"2019-08-10T03:00:00Z\",\n" +
            "                \"expectedDepartureUTC\": \"2019-08-10T03:00:00Z\",\n" +
            "                \"expectedArrivalLT\": \"2019-08-10T04:00:00Z\",\n" +
            "                \"expectedArrivalUTC\": \"2019-08-10T04:00:00Z\",\n" +
            "                \"cargoAvailabilityLT\": \"2019-08-10T04:00:00Z\"\n" +
            "            }\n" +
            "        ],\n" +
            "        \"products\": {\n" +
            "            \"equipmentSize\": [\n" +
            "                40,\n" +
            "                20\n" +
            "            ],\n" +
            "            \"equipmentType\": [\n" +
            "                \"GeneralPurposeHighCube\",\n" +
            "                \"GeneralPurpose\"\n" +
            "            ],\n" +
            "            \"scac\": [\n" +
            "                \"SUDU\"\n" +
            "            ]\n" +
            "        }\n" +
            "    }]\n";

    private static final ObjectMapper mapper = new ObjectMapper();
    private static final TestHelper helper = new TestHelper();
    private static final String uri = "http://uri.com";
    private static final String keyName = "hs";

    private static final String HS_REQUEST_FROM = "from";
    private static final String HS_REQUEST_TO = "to";
    private static final String HS_REQUEST_SEARCH_DATE = "searchDate";
    private static final String HS_REQUEST_DATE_QUALIFIER = "dateQualifier";
    private static final String HS_REQUEST_DIRECT_ONLY = "directOnly";
    private static final String HS_REQUEST_SCAC = "scac";
    private static final DateTimeFormatter scheduleFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Mocked
    Client client;

    @Mocked
    ElasticSearchClient elasticSearchClient;

    HamburgSudClient hsClient;

    @Before
    public void setUp() throws Exception {
        ExternalServiceDefinition externalServiceDefinition = new ExternalServiceDefinition();
        externalServiceDefinition.setMethod(HttpMethod.GET);
        externalServiceDefinition.setName(keyName);
        externalServiceDefinition.setRetry(1);
        externalServiceDefinition.setScacs(Arrays.asList(SUDU));
        externalServiceDefinition.setUri(uri);
        hsClient = new HamburgSudClient(externalServiceDefinition, client, elasticSearchClient);
    }

    @Test
    public void mapInputQueryParamsToCarrierRequestQueryParams() {
        Map<String, Object> userRequest = helper.buildSingleDefaultRequest();
        userRequest.put(SharedConstants.SCACS, SUDU);
        MultivaluedMap<String, Object> hsRequest = hsClient.mapInputQueryParamsToCarrierRequestQueryParams(userRequest);

        assertEquals(TestHelper.DEFAULT_ORIGIN, hsRequest.getFirst(HS_REQUEST_FROM));
        assertEquals(TestHelper.DEFAULT_DESTINATION, hsRequest.getFirst(HS_REQUEST_TO));
        assertEquals(SUDU, hsRequest.getFirst(HS_REQUEST_SCAC));
        assertEquals(TestHelper.DEFAULT_SEARCH_DATE + "T00:00:00Z", hsRequest.getFirst(HS_REQUEST_SEARCH_DATE));
        assertEquals("earliestDeparture", hsRequest.getFirst(HS_REQUEST_DATE_QUALIFIER));
        assertFalse((Boolean)hsRequest.getFirst(HS_REQUEST_DIRECT_ONLY));
    }

    @Test
    public void mapValidCarrierResponseToSchedules() throws IOException {
        List<HsSchedule> hsResponse = mapper.readValue(hsResponseStr, new TypeReference<List<HsSchedule>>(){});
        //List<InttraSchedule> schedules = hsClient.mapCarrierResponseToSchedules(hsResponse);
        List<InttraSchedule> schedules = hsClient.mapCarrierResponseToSchedules(hsResponseStr);
        InttraSchedule schedule = schedules.get(0);
        assertEquals(SUDU, schedule.getScac());
        assertNull(schedule.getServiceName());
        assertEquals("MAERSK ALFIRK", schedule.getVesselName());
        assertEquals("928N", schedule.getVoyageNumber());
        assertEquals("9342516", schedule.getImoNumber());
        assertEquals("CNSHA", schedule.getOriginUnloc());
        assertEquals("SHANGHAI GUANDONG INT'L CONTAINER TERMINAL", schedule.getOriginTerminal());
        assertEquals("2019-07-15 16:10:00", schedule.getOriginDepartureDate().format(scheduleFormatter));
        assertEquals("USSPQ", schedule.getDestinationUnloc());
        assertNull(schedule.getDestinationTerminal());
        assertEquals("2019-08-10 04:00:00", schedule.getDestinationArrivalDate().format(scheduleFormatter));
        assertEquals("2019-07-13 14:00:00", schedule.getTerminalCutoff().format(scheduleFormatter));
        assertEquals(27, schedule.getTotalDuration().intValue());
        assertEquals("direct", schedule.getScheduleType());

        InttraLeg leg1 = schedule.getLegs().get(0);
        assertEquals(Integer.valueOf(1), leg1.getSequence());
        assertEquals("9342516", leg1.getTransportID());
        assertNull(leg1.getServiceName());
        assertEquals("Liner", leg1.getTransportType());
        assertEquals("MAERSK ALFIRK", leg1.getTransportName());
        assertEquals("928N", leg1.getConveyanceNumber());
        assertEquals("CNSHA", leg1.getDepartureUnloc());
        assertEquals("SHANGHAI GUANDONG INT'L CONTAINER TERMINAL", leg1.getDepartureTerminal());
        assertEquals("USLGB", leg1.getArrivalUnloc());
        assertEquals("TOTAL TERMINALS - PIER T", leg1.getArrivalTerminal());
        assertEquals("2019-07-15 16:10:00", leg1.getDepartureDate().format(scheduleFormatter));
        assertEquals("2019-08-07 15:00:00", leg1.getArrivalDate().format(scheduleFormatter));
        assertFalse(leg1.getTransshipmentIndicator());
        assertNull(leg1.getTransitDuration());

        InttraLeg leg2 = schedule.getLegs().get(1);
        assertEquals(Integer.valueOf(2), leg2.getSequence());
        assertNull(leg2.getTransportID());
        assertNull(leg2.getServiceName());
        assertEquals("Truck", leg2.getTransportType());
        assertEquals("Truck", leg2.getTransportName());
        assertNull(leg2.getConveyanceNumber());
        assertEquals("USLGB", leg2.getDepartureUnloc());
        assertEquals("TOTAL TERMINALS - PIER T", leg2.getDepartureTerminal());
        assertEquals("USSPQ", leg2.getArrivalUnloc());
        assertNull(leg2.getArrivalTerminal());
        assertEquals("2019-08-10 03:00:00", leg2.getDepartureDate().format(scheduleFormatter));
        assertEquals("2019-08-10 04:00:00", leg2.getArrivalDate().format(scheduleFormatter));
        assertFalse(leg2.getTransshipmentIndicator());
        assertNull(leg2.getTransitDuration());

    }

    @Test
    public void mapMissingRoutnigCarrierResponseToSchedules() throws IOException {
        List<HsSchedule> hsResponse = mapper.readValue(hsResponseStr.replace("routing", "badData"), new TypeReference<List<HsSchedule>>(){});

        //List<InttraSchedule> schedules = hsClient.mapCarrierResponseToSchedules(hsResponse);
        List<InttraSchedule> schedules = hsClient.mapCarrierResponseToSchedules(hsResponseStr);
        InttraSchedule schedule = schedules.get(0);
        assertEquals(SUDU, schedule.getScac());
        assertNull(schedule.getServiceName());
        assertEquals("MAERSK ALFIRK", schedule.getVesselName());
        assertEquals("928N", schedule.getVoyageNumber());
        assertEquals("9342516", schedule.getImoNumber());
        assertEquals("CNSHA", schedule.getOriginUnloc());
        assertEquals("SHANGHAI GUANDONG INT'L CONTAINER TERMINAL", schedule.getOriginTerminal());
        assertEquals("2019-07-15 16:10:00", schedule.getOriginDepartureDate().format(scheduleFormatter));
        assertEquals("USSPQ", schedule.getDestinationUnloc());
        assertNull(schedule.getDestinationTerminal());
        assertEquals("2019-08-10 04:00:00", schedule.getDestinationArrivalDate().format(scheduleFormatter));
        assertEquals("2019-07-13 14:00:00", schedule.getTerminalCutoff().format(scheduleFormatter));
        assertEquals("direct", schedule.getScheduleType());
        assertNull(schedule.getTotalDuration());
    }

    @Test
    public void mapMissingFirstFromCarrierResponseToSchedules() throws IOException {
        List<HsSchedule> hsResponse = mapper.readValue(hsResponseStr.replaceFirst("\"from\"", "\"badData\""), new TypeReference<List<HsSchedule>>(){});

        //List<InttraSchedule> schedules = hsClient.mapCarrierResponseToSchedules(hsResponse);
        List<InttraSchedule> schedules = hsClient.mapCarrierResponseToSchedules(hsResponseStr);
        InttraSchedule schedule = schedules.get(0);
        assertEquals(SUDU, schedule.getScac());
        assertNull(schedule.getServiceName());
        assertEquals("MAERSK ALFIRK", schedule.getVesselName());
        assertEquals("928N", schedule.getVoyageNumber());
        assertEquals("9342516", schedule.getImoNumber());
        assertEquals("2019-07-15 16:10:00", schedule.getOriginDepartureDate().format(scheduleFormatter));
        assertEquals("USSPQ", schedule.getDestinationUnloc());
        assertNull(schedule.getDestinationTerminal());
        assertEquals("2019-08-10 04:00:00", schedule.getDestinationArrivalDate().format(scheduleFormatter));
        assertEquals("2019-07-13 14:00:00", schedule.getTerminalCutoff().format(scheduleFormatter));
        assertEquals(27, schedule.getTotalDuration().intValue());
        assertEquals("direct", schedule.getScheduleType());

        assertNull(schedule.getOriginUnloc());
        assertNull(schedule.getOriginTerminal());
        InttraLeg leg1 = schedule.getLegs().get(0);
        assertNull(leg1.getDepartureUnloc());
    }

    @Test
    public void mapMissingFirstToCarrierResponseToSchedules() throws IOException {
        List<HsSchedule> hsResponse = mapper.readValue(hsResponseStr.replaceFirst("\"to\"", "\"badData\""), new TypeReference<List<HsSchedule>>(){});

        //List<InttraSchedule> schedules = hsClient.mapCarrierResponseToSchedules(hsResponse);
        List<InttraSchedule> schedules = hsClient.mapCarrierResponseToSchedules(hsResponseStr);
        InttraSchedule schedule = schedules.get(0);
        assertEquals(SUDU, schedule.getScac());
        assertNull(schedule.getServiceName());
        assertEquals("MAERSK ALFIRK", schedule.getVesselName());
        assertEquals("928N", schedule.getVoyageNumber());
        assertEquals("9342516", schedule.getImoNumber());
        assertEquals("CNSHA", schedule.getOriginUnloc());
        assertEquals("SHANGHAI GUANDONG INT'L CONTAINER TERMINAL", schedule.getOriginTerminal());
        assertEquals("2019-07-15 16:10:00", schedule.getOriginDepartureDate().format(scheduleFormatter));
        assertEquals("USSPQ", schedule.getDestinationUnloc());
        assertNull(schedule.getDestinationTerminal());
        assertEquals("2019-08-10 04:00:00", schedule.getDestinationArrivalDate().format(scheduleFormatter));
        assertEquals("2019-07-13 14:00:00", schedule.getTerminalCutoff().format(scheduleFormatter));
        assertEquals(27, schedule.getTotalDuration().intValue());
        assertEquals("direct", schedule.getScheduleType());

        InttraLeg leg1 = schedule.getLegs().get(0);
        assertNull(leg1.getArrivalUnloc());
    }
}