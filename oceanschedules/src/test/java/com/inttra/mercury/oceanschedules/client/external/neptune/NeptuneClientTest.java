package com.inttra.mercury.oceanschedules.client.external.neptune;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.neptune.model.NeptuneRequest;
import com.inttra.mercury.oceanschedules.client.external.neptune.model.NeptuneResponse;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.junit.Assert.*;

public class NeptuneClientTest {

    private static final ObjectMapper mapper = new ObjectMapper();
    private static final DateTimeFormatter scheduleFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


    private static final String neptuneResponseString = "{\n" +
            "    \"FUNRESPONSE\": [\n" +
            "        {\n" +
            "            \"sourceCountry\": \"UNITED STATES OF AMERICA\",\n" +
            "            \"leg_type\": \"Multiple\",\n" +
            "            \"noOfTransshipMent\": 1,\n" +
            "            \"vessel_code\": \"POL\",\n" +
            "            \"delivery_name\": \"AUCKLAND\",\n" +
            "            \"sourcePortName\": \"LONG BEACH, CA\",\n" +
            "            \"origin\": \"USLGB\",\n" +
            "            \"disch_callid\": \"GrpCall-9259\",\n" +
            "            \"feederInvolved\": false,\n" +
            "            \"load_callid\": \"GrpCall-6231\",\n" +
            "            \"eta\": \"2025-03-16 20:30:00.0\",\n" +
            "            \"etd\": \"2025-02-02 21:00:00.0\",\n" +
            "            \"destinationPortName\": \"AUCKLAND\",\n" +
            "            \"service_code\": \"CPAC\",\n" +
            "            \"origin_name\": \"LONG BEACH, CA\",\n" +
            "            \"vessel_operator\": \"SWI\",\n" +
            "            \"delivery\": \"NZAKL\",\n" +
            "            \"service_name\": \"CALPAC\",\n" +
            "            \"vessel_imo\": \"9435246\",\n" +
            "            \"bound\": \"S\",\n" +
            "            \"voyage_number\": \"997\",\n" +
            "            \"vessel_owner_type\": \"Partner Vessel\",\n" +
            "            \"vessel_name\": \"POLYNESIA\",\n" +
            "            \"default_route\": \"Y\",\n" +
            "            \"portpair\": [\n" +
            "                {\n" +
            "                    \"schedule_type\": \"Mainline\",\n" +
            "                    \"pod\": \"WSAPW\",\n" +
            "                    \"vessel_code\": \"POL\",\n" +
            "                    \"service_name\": \"CALPAC\",\n" +
            "                    \"vessel_imo\": \"9435246\",\n" +
            "                    \"bound\": \"S\",\n" +
            "                    \"voyage_number\": \"997\",\n" +
            "                    \"vessel_owner_type\": \"Partner Vessel\",\n" +
            "                    \"pol\": \"USLGB\",\n" +
            "                    \"vessel_name\": \"POLYNESIA\",\n" +
            "                    \"pol_name\": \"LONG BEACH, CA\",\n" +
            "                    \"pod_name\": \"APIA\",\n" +
            "                    \"eta\": \"2025-02-24 19:00:00.0\",\n" +
            "                    \"etd\": \"2025-02-02 21:00:00.0\",\n" +
            "                    \"pol_terminal\": \"USLGBPRA\",\n" +
            "                    \"pol_terminal_name\": \"SSA TERMINALS PIER A\",\n" +
            "                    \"vessel_operator_name\": \"SWIRE SHIPPING PTE. LTD.\",\n" +
            "                    \"pod_terminal\": \"WSAPWAPI\",\n" +
            "                    \"service_code\": \"CPAC\",\n" +
            "                    \"pod_terminal_name\": \"APIA PORT TERMINAL\",\n" +
            "                    \"vessel_operator\": \"SWI\"\n" +
            "                },\n" +
            "                {\n" +
            "                    \"schedule_type\": \"Mainline\",\n" +
            "                    \"pod\": \"NZAKL\",\n" +
            "                    \"vessel_code\": \"CTU\",\n" +
            "                    \"service_name\": \"NZPAC\",\n" +
            "                    \"vessel_imo\": \"9410301\",\n" +
            "                    \"bound\": \"N\",\n" +
            "                    \"voyage_number\": \"0504\",\n" +
            "                    \"vessel_owner_type\": \"Fully Operated\",\n" +
            "                    \"pol\": \"WSAPW\",\n" +
            "                    \"vessel_name\": \"CAPITAINE TUPAIA\",\n" +
            "                    \"pol_name\": \"APIA\",\n" +
            "                    \"pod_name\": \"AUCKLAND\",\n" +
            "                    \"eta\": \"2025-03-16 20:30:00.0\",\n" +
            "                    \"etd\": \"2025-03-07 10:42:00.0\",\n" +
            "                    \"pol_terminal\": \"WSAPWAPI\",\n" +
            "                    \"pol_terminal_name\": \"APIA PORT TERMINAL\",\n" +
            "                    \"vessel_operator_name\": \"Neptune\",\n" +
            "                    \"pod_terminal\": \"NZAKLAFB\",\n" +
            "                    \"service_code\": \"NPAC\",\n" +
            "                    \"pod_terminal_name\": \"POAL FERGUSSON CONTAINER TERMINAL\",\n" +
            "                    \"vessel_operator\": \"NPD\"\n" +
            "                }\n" +
            "            ],\n" +
            "            \"destinationCountry\": \"NEW ZEALAND\",\n" +
            "            \"default_route_order\": 1,\n" +
            "            \"inland_flag\": \"N\",\n" +
            "            \"transit_time\": 42,\n" +
            "            \"secondary1\": \"N\",\n" +
            "            \"vessel_operator_name\": \"SWIRE SHIPPING PTE. LTD.\",\n" +
            "            \"secondary2\": \"N\",\n" +
            "            \"transshipment_count\": 1\n" +
            "        }\n" +
            "    ],\n" +
            "    \"status\": 200\n" +
            "}";

    String NEPTUNE_SCAC = "NPDT";
    String URI = "http://neptune/api/schedule";

    @Mocked
    Client client;

    @Mocked
    ElasticSearchClient elasticSearchClient;

    @Mocked
    RealTimeCacheDao realTimeCacheDao;

    ExternalServiceDefinition externalServiceDefinition;
    NeptuneClient neptuneClient;
    NeptuneResponse neptuneResponse;


    @Before
    public void setUp() {
        externalServiceDefinition = new ExternalServiceDefinition();
        externalServiceDefinition.setMethod(HttpMethod.POST);
        externalServiceDefinition.setName("neptune");
        externalServiceDefinition.setRetry(1);
        externalServiceDefinition.setScacs(Arrays.asList(NEPTUNE_SCAC));
        externalServiceDefinition.setUri(URI);
        // Ensure the mocked realTimeCacheDao is used
        neptuneClient = new NeptuneClient(externalServiceDefinition, client, elasticSearchClient, realTimeCacheDao);
        try {
            neptuneResponse = mapper.readValue(neptuneResponseString, NeptuneResponse.class);
        } catch (Exception e) {
            fail("Failed to deserialize NeptuneResponse: " + e.getMessage());
        }
    }

    @Test
    public void testMapInputQueryParamsToCarrierRequestQueryParams() {
        Map<String, Object> input = new HashMap<>();
        input.put(SharedConstants.ORIGIN_PORT, "CNSHA");
        input.put(SharedConstants.DESTINATION_PORT, "USLAX");
        input.put(SharedConstants.SEARCH_DATE, "2024-07-01");
        input.put(SharedConstants.WEEKS_OUT, 2);

        MultivaluedMap<String, Object> result = neptuneClient.mapInputQueryParamsToCarrierRequestQueryParams(input);
        assertTrue(result.containsKey(NEPTUNE_SCAC + NeptuneClient.PAYLOAD));
        JsonNode jsonNode = (JsonNode) result.getFirst(NEPTUNE_SCAC + NeptuneClient.PAYLOAD);
        assertNotNull(jsonNode.get("values"));
        assertEquals("CNSHA", jsonNode.get("values").get("origin").asText());
        assertEquals("USLAX", jsonNode.get("values").get("delivery").asText());
        assertEquals("2024-07-01", jsonNode.get("values").get("fromdate").asText());
        assertEquals(LocalDate.parse("2024-07-01").plusDays(14).toString(), jsonNode.get("values").get("todate").asText());
    }

    @Test
    public void testSetNeptuneRequestDate() {
        NeptuneRequest req = new NeptuneRequest();
        Map<String, Object> input = new HashMap<>();
        input.put(SharedConstants.SEARCH_DATE, "2024-07-01");
        input.put(SharedConstants.WEEKS_OUT, 3);
        neptuneClient.setNeptuneRequestDate(req, input);
        assertEquals("2024-07-01", req.getFromdate());
        assertEquals(LocalDate.parse("2024-07-01").plusDays(21).toString(), req.getTodate());
    }

    @Test
    public void testMapCarrierResponseToSchedules_FromJsonString() {
        List<InttraSchedule> schedules = neptuneClient.mapCarrierResponseToSchedules(neptuneResponse);

        assertEquals(1, schedules.size());
        InttraSchedule schedule = schedules.get(0);
        assertEquals(NEPTUNE_SCAC, schedule.getScac());
        assertEquals("CALPAC", schedule.getServiceName());
        assertEquals("POLYNESIA", schedule.getVesselName());
        assertEquals("997S", schedule.getVoyageNumber());
        assertEquals("9435246", schedule.getImoNumber());
        assertEquals("USLGB", schedule.getOriginUnloc());
        assertEquals("NZAKL", schedule.getDestinationUnloc());
        assertEquals("2025-02-02 21:00:00", schedule.getOriginDepartureDate().format(scheduleFormatter));
        assertEquals("2025-03-16 20:30:00", schedule.getDestinationArrivalDate().format(scheduleFormatter));
        assertEquals("transshipment", schedule.getScheduleType());
        assertNotNull(schedule.getLegs());
        assertEquals(2, schedule.getLegs().size());

        InttraLeg leg1 = schedule.getLegs().get(0);
        assertEquals(1, leg1.getSequence().intValue());
        assertEquals("9435246", leg1.getTransportID());
        assertEquals("CALPAC", leg1.getServiceName());
        assertEquals("Liner", leg1.getTransportType());
        assertEquals("POLYNESIA", leg1.getTransportName());
        assertEquals("997S", leg1.getConveyanceNumber());
        assertEquals("USLGB", leg1.getDepartureUnloc());
        assertEquals("SSA TERMINALS PIER A", leg1.getDepartureTerminal());
        assertEquals("2025-02-02 21:00:00", leg1.getDepartureDate().format(scheduleFormatter));
        assertEquals("WSAPW", leg1.getArrivalUnloc());
        assertEquals("APIA PORT TERMINAL", leg1.getArrivalTerminal());
        assertEquals("2025-02-24 19:00:00", leg1.getArrivalDate().format(scheduleFormatter));
        assertFalse(leg1.getTransshipmentIndicator());

        InttraLeg leg2 = schedule.getLegs().get(1);
        assertEquals(2, leg2.getSequence().intValue());
        assertEquals("9410301", leg2.getTransportID());
        assertEquals("NZPAC", leg2.getServiceName());
        assertEquals("Liner", leg2.getTransportType());
        assertEquals("CAPITAINE TUPAIA", leg2.getTransportName());
        assertEquals("0504N", leg2.getConveyanceNumber());
        assertEquals("WSAPW", leg2.getDepartureUnloc());
        assertEquals("APIA PORT TERMINAL", leg2.getDepartureTerminal());
        assertEquals("2025-03-07 10:42:00", leg2.getDepartureDate().format(scheduleFormatter));
        assertEquals("NZAKL", leg2.getArrivalUnloc());
        assertEquals("POAL FERGUSSON CONTAINER TERMINAL", leg2.getArrivalTerminal());
        assertEquals("2025-03-16 20:30:00", leg2.getArrivalDate().format(scheduleFormatter));
        assertTrue(leg2.getTransshipmentIndicator());
    }

    @Test
    public void testMapCarrierResponseToSchedules_NullResponse() {
        List<InttraSchedule> schedules = neptuneClient.mapCarrierResponseToSchedules(null);
        assertTrue(schedules.isEmpty());
    }

    @Test
    public void testMapCarrierResponseToSchedules_EmptyFunresponse() {
        NeptuneResponse response = new NeptuneResponse();
        response.setFunresponse(null);
        List<InttraSchedule> schedules = neptuneClient.mapCarrierResponseToSchedules(response);
        assertTrue(schedules.isEmpty());
    }

    @Test
    public void testGetResponseType() {
        GenericType<NeptuneResponse> expectedType = new GenericType<NeptuneResponse>() {
        };
        Object responseType = neptuneClient.getResponseType();
        assertEquals(expectedType, responseType);
    }

    @Test
    public void testMapCarrierResponseToSchedules_LinerWithBlankImoDefaultsTo9999999() {
        neptuneResponse.getFunresponse().get(0).setVesselImo("");
        neptuneResponse.getFunresponse().get(0).getNeptunePortPairs().get(0).setVesselImo("");

        List<InttraSchedule> schedules = neptuneClient.mapCarrierResponseToSchedules(neptuneResponse);

        assertEquals(1, schedules.size());
        InttraSchedule schedule = schedules.get(0);
        assertNotNull(schedule.getLegs());
        assertEquals(2, schedule.getLegs().size());

        InttraLeg leg1 = schedule.getLegs().get(0);
        // Should default to "9999999" for Mainline with blank IMO
        assertEquals("9999999", leg1.getTransportID());
        assertEquals("CALPAC", leg1.getServiceName());
        assertEquals("Liner", leg1.getTransportType());
        assertEquals("POLYNESIA", leg1.getTransportName());
        assertEquals("9999999", schedule.getImoNumber());
    }
}
