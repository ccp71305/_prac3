package com.inttra.mercury.oceanschedules.client.external.hapagLloyd;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.hapagLloyd.auth.HapagLloydAuthClient;
import com.inttra.mercury.oceanschedules.client.external.hapagLloyd.model.HapagLloydResponse;
import com.inttra.mercury.oceanschedules.client.timezone.TimezoneServiceClient;
import com.inttra.mercury.oceanschedules.client.timezone.auth.TimezoneAuthClient;
import com.inttra.mercury.oceanschedules.client.timezone.model.Result;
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
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.Spy;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.mockito.Mockito.*;

public class HapagLloydClientTest {

    private static final String hlResponseString = "[\n" +
            "  {\n" +
            "    \"placeOfReceipt\": {\n" +
            "      \"facilityTypeCode\": \"POTE\",\n" +
            "      \"location\": {\n" +
            "        \"locationName\": \"HAMBURG\",\n" +
            "        \"locationType\": \"FACS\",\n" +
            "        \"UNLocationCode\": \"DEHAM\",\n" +
            "        \"facilitySMDGCode\": \"UCT\"\n" +
            "      },\n" +
            "      \"dateTime\": \"2024-07-08T23:00:00+02:00\"\n" +
            "    },\n" +
            "    \"placeOfDelivery\": {\n" +
            "      \"facilityTypeCode\": \"INTE\",\n" +
            "      \"location\": {\n" +
            "        \"locationName\": \"BALTIMORE, MD\",\n" +
            "        \"locationType\": \"UNLO\",\n" +
            "        \"UNLocationCode\": \"USBAL\"\n" +
            "      },\n" +
            "      \"dateTime\": \"2024-08-09T00:00:00-04:00\"\n" +
            "    },\n" +
            "    \"transitTime\": 32,\n" +
            "    \"cutOffTimes\": [\n" +
            "      {\n" +
            "        \"cutOffDateTimeCode\": \"FCO\",\n" +
            "        \"cutOffDateTime\": \"2024-10-24T22:00:00+11:00\"\n" +
            "      },\n" +
            "      {\n" +
            "        \"cutOffDateTimeCode\": \"DGC\",\n" +
            "        \"cutOffDateTime\": \"2024-10-24T22:00:00+11:00\"\n" +
            "      },\n" +
            "      {\n" +
            "        \"cutOffDateTimeCode\": \"LCO\",\n" +
            "        \"cutOffDateTime\": \"2024-10-24T22:00:00+11:00\"\n" +
            "      },\n" +
            "      {\n" +
            "        \"cutOffDateTimeCode\": \"OBC\",\n" +
            "        \"cutOffDateTime\": \"2024-10-24T22:00:00+11:00\"\n" +
            "      },\n" +
            "      {\n" +
            "        \"cutOffDateTimeCode\": \"RCO\",\n" +
            "        \"cutOffDateTime\": \"2024-10-24T22:00:00+11:00\"\n" +
            "      },\n" +
            "      {\n" +
            "        \"cutOffDateTimeCode\": \"TCO\",\n" +
            "        \"cutOffDateTime\": \"2024-10-24T22:00:00+11:00\"\n" +
            "      },\n" +
            "      {\n" +
            "        \"cutOffDateTimeCode\": \"VCO\",\n" +
            "        \"cutOffDateTime\": \"2024-10-24T22:00:00+11:00\"\n" +
            "      },\n" +
            "      {\n" +
            "        \"cutOffDateTimeCode\": \"DCO\",\n" +
            "        \"cutOffDateTime\": \"2024-10-24T12:00:00+11:00\"\n" +
            "      }\n" +
            "    ],\n" +
            "    \"legs\": [\n" +
            "      {\n" +
            "        \"sequenceNumber\": 0,\n" +
            "        \"modeOfTransport\": \"VESSEL\",\n" +
            "        \"vesselIMONumber\": \"\",\n" +
            "        \"vesselName\": \"CSAV SHANGHAI\",\n" +
            "        \"carrierServiceName\": \"ACL SERVICE\",\n" +
            "        \"carrierServiceCode\": \"ATA\",\n" +
            "        \"universalImportVoyageReference\": \"QBEATAW80\",\n" +
            "        \"universalExportVoyageReference\": \"QBEATAW80\",\n" +
            "        \"carrierImportVoyageNumber\": \"602357\",\n" +
            "        \"carrierExportVoyageNumber\": \"602357\",\n" +
            "        \"departure\": {\n" +
            "          \"facilityTypeCode\": \"POTE\",\n" +
            "          \"location\": {\n" +
            "            \"locationName\": \"HAMBURG\",\n" +
            "            \"locationType\": \"FACS\",\n" +
            "            \"UNLocationCode\": \"DEHAM\",\n" +
            "            \"facilitySMDGCode\": \"UCT\"\n" +
            "          },\n" +
            "          \"dateTime\": \"2024-07-08T23:00:00+02:00\"\n" +
            "        },\n" +
            "        \"arrival\": {\n" +
            "          \"facilityTypeCode\": \"POTE\",\n" +
            "          \"location\": {\n" +
            "            \"locationName\": \"NORFOLK, VA\",\n" +
            "            \"locationType\": \"FACS\",\n" +
            "            \"UNLocationCode\": \"USORF\",\n" +
            "            \"facilitySMDGCode\": \"NIT\"\n" +
            "          },\n" +
            "          \"dateTime\": \"2024-07-29T08:00:00-04:00\"\n" +
            "        }\n" +
            "      },\n" +
            "      {\n" +
            "        \"sequenceNumber\": 1,\n" +
            "        \"modeOfTransport\": \"BARGE\",\n" +
            "        \"departure\": {\n" +
            "          \"facilityTypeCode\": \"POTE\",\n" +
            "          \"location\": {\n" +
            "            \"locationName\": \"NORFOLK, VA\",\n" +
            "            \"locationType\": \"FACS\",\n" +
            "            \"UNLocationCode\": \"USORF\",\n" +
            "            \"facilitySMDGCode\": \"NIT\"\n" +
            "          },\n" +
            "          \"dateTime\": \"2024-08-06T00:00:00-04:00\"\n" +
            "        },\n" +
            "        \"arrival\": {\n" +
            "          \"facilityTypeCode\": \"INTE\",\n" +
            "          \"location\": {\n" +
            "            \"locationName\": \"BALTIMORE, MD\",\n" +
            "            \"locationType\": \"UNLO\",\n" +
            "            \"UNLocationCode\": \"USBAL\"\n" +
            "          },\n" +
            "          \"dateTime\": \"2024-08-09T00:00:00-04:00\"\n" +
            "        }\n" +
            "      }\n" +
            "    ]\n" +
            "  }\n" +
            "]";
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final DateTimeFormatter scheduleFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    String HLCU = "HLCU";
    String URI = "https://api.hlag.com/v0/point-to-point-routes";

    @Mocked
    Client client;

    @Mocked
    ElasticSearchClient elasticSearchClient;

    ExternalServiceDefinition externalServiceDefinition;
    HapagLloydClient hapagLloydClient;
    HapagLloydAuthClient hapagLloydAuthClient;
    OceanSchedulesConfig osConfig;
    List<HapagLloydResponse> hapagLloydResponse;
    RealTimeCacheDao realTimeCacheDao;
    TimezoneServiceClient timezoneServiceClient;

    @Before
    public void setUp() throws Exception {
        externalServiceDefinition = new ExternalServiceDefinition();
        externalServiceDefinition.setMethod(HttpMethod.GET);
        externalServiceDefinition.setName("HapagLloyd");
        externalServiceDefinition.setRetry(1);
        externalServiceDefinition.setScacs(Arrays.asList(HLCU));
        externalServiceDefinition.setUri(URI);
        osConfig = new OceanSchedulesConfig();
        hapagLloydAuthClient = new HapagLloydAuthClient(client, osConfig);
        hapagLloydClient = new HapagLloydClient(externalServiceDefinition, client, elasticSearchClient,realTimeCacheDao, hapagLloydAuthClient, timezoneServiceClient);
        hapagLloydResponse = mapper.readValue(hlResponseString, new TypeReference<List<HapagLloydResponse>>(){});
    }

    @Test
    public void validMapInputQueryParamsToCarrierRequestQueryParams() {
        String origin = "ORIGIN";
        String dest = "DESTINATION";
        String searchDate = "2021-07-01";
        int weeksOut = 1;
        Map<String, Object> userRequest = buildRequest(origin, dest, searchDate, weeksOut);
        MultivaluedMap<String, Object> hapagLloydRequest = hapagLloydClient.mapInputQueryParamsToCarrierRequestQueryParams(userRequest);
        assertEquals(origin,hapagLloydRequest.getFirst(hapagLloydClient.PLACEOFRECEIPT));
        assertEquals(dest, hapagLloydRequest.getFirst(hapagLloydClient.PLACEOFDELIVERY));
        assertEquals("2021-07-08T00:00:00Z", hapagLloydRequest.getFirst(hapagLloydClient.SEARCHBYARRIVALDATE).toString());
    }

    @Test
    public void getResponseType() {
        GenericType<List<HapagLloydResponse>> expectedType = new GenericType<List<HapagLloydResponse>>() {};
        Object responseType = hapagLloydClient.getResponseType();
        assertEquals(expectedType, responseType);
    }

    @Test
    public void validMapCarrierResponseToSchedules() {
        List<InttraSchedule> schedules = hapagLloydClient.mapCarrierResponseToSchedules(hapagLloydResponse);

        InttraSchedule schedule = schedules.get(0);
        assertEquals(hapagLloydResponse.size(), schedules.size());
        assertEquals(HLCU, schedule.getScac());
        assertEquals("ATA", schedule.getServiceName());
        assertEquals("CSAV SHANGHAI", schedule.getVesselName());
        assertEquals("QBEATAW80", schedule.getVoyageNumber());
        assertEquals(null, schedule.getImoNumber());
        assertEquals("DEHAM", schedule.getOriginUnloc());
        assertNull(schedule.getOriginTerminal());
        assertEquals("USBAL", schedule.getDestinationUnloc());
        assertNull(schedule.getDestinationTerminal());
        assertEquals("2024-07-08 23:00:00", schedule.getOriginDepartureDate().format(scheduleFormatter));
        assertEquals("2024-08-09 00:00:00", schedule.getDestinationArrivalDate().format(scheduleFormatter));
        assertEquals("2024-10-24 22:00:00", schedule.getTerminalCutoff().format(scheduleFormatter));
        assertEquals("2024-10-24 22:00:00", schedule.getHazBkCutoff().format(scheduleFormatter));
        assertEquals("2024-10-24 22:00:00", schedule.getReeferCutoff().format(scheduleFormatter));
        assertEquals("2024-10-24 22:00:00", schedule.getVgmCutoff().format(scheduleFormatter));
        assertEquals("2024-10-24 12:00:00", schedule.getSiCutoff().format(scheduleFormatter));
        assertNull(schedule.getTotalDuration());
        assertEquals("transshipment", schedule.getScheduleType());
    }

    @Test
    public void validLegMapCarrierResponseToSchedules() {
        List<InttraSchedule> schedules = hapagLloydClient.mapCarrierResponseToSchedules(hapagLloydResponse);
        InttraSchedule schedule = schedules.get(0);
        assertEquals(hapagLloydResponse.get(0).getLegs().size(), schedule.getLegs().size());

        InttraLeg inttraLeg = schedule.getLegs().get(0);
        assertEquals(1, inttraLeg.getSequence().intValue());
        assertEquals(null, inttraLeg.getTransportID());
        assertEquals("ATA", inttraLeg.getServiceName());
        assertEquals("CSAV SHANGHAI", inttraLeg.getTransportName());
        assertEquals("Liner", inttraLeg.getTransportType());
        assertEquals("QBEATAW80", inttraLeg.getConveyanceNumber());
        assertEquals("DEHAM", inttraLeg.getDepartureUnloc());
        assertEquals(null, inttraLeg.getDepartureTerminal());
        assertEquals("2024-07-08 23:00:00", inttraLeg.getDepartureDate().format(scheduleFormatter));
        assertEquals("USORF", inttraLeg.getArrivalUnloc());
        assertEquals(null, inttraLeg.getArrivalTerminal());
        assertEquals("2024-07-29 08:00:00", inttraLeg.getArrivalDate().format(scheduleFormatter));
        assertFalse(inttraLeg.getTransshipmentIndicator());
        assertNull(inttraLeg.getTransitDuration());

        inttraLeg = schedule.getLegs().get(1);
        assertEquals(2, inttraLeg.getSequence().intValue());
        assertEquals(null, inttraLeg.getTransportID());
        assertEquals(null, inttraLeg.getServiceName());
        assertEquals("BARGE", inttraLeg.getTransportName());
        assertEquals("BARGE", inttraLeg.getTransportType());
        assertEquals(null, inttraLeg.getConveyanceNumber());
        assertEquals("USORF", inttraLeg.getDepartureUnloc());
        assertEquals(null, inttraLeg.getDepartureTerminal());
        assertEquals("2024-08-06 00:00:00", inttraLeg.getDepartureDate().format(scheduleFormatter));
        assertEquals("USBAL", inttraLeg.getArrivalUnloc());
        assertEquals(null, inttraLeg.getArrivalTerminal());
        assertEquals("2024-08-09 00:00:00", inttraLeg.getArrivalDate().format(scheduleFormatter));
        assertTrue(inttraLeg.getTransshipmentIndicator());
        assertNull(inttraLeg.getTransitDuration());

    }

    @Test
    public void invalidDepartureDate() throws IOException, JsonProcessingException {
        String invalidhapagLloydResponseString = hlResponseString.replace("2024-07-08T23:00:00+02:00", "");
        List<HapagLloydResponse> invalidhapagLloydResponse = mapper.readValue(invalidhapagLloydResponseString, new TypeReference<List<HapagLloydResponse>>(){});
        List<InttraSchedule> schedules = hapagLloydClient.mapCarrierResponseToSchedules(invalidhapagLloydResponse);
        assertEquals(0, schedules.size());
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