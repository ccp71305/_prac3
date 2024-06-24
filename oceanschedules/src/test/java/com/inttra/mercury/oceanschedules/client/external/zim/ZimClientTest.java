package com.inttra.mercury.oceanschedules.client.external.zim;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.client.external.zim.ZimClient;
import com.inttra.mercury.oceanschedules.client.external.zim.auth.ZimAuthClient;
import com.inttra.mercury.oceanschedules.client.external.zim.model.ZimResponse;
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


public class ZimClientTest {

    private static final String zimResponseString ="{\n" +
            "    \"response\": {\n" +
            "        \"routes\": [\n" +
            "            {\n" +
            "                \"routeSequence\": 1,\n" +
            "                \"departurePort\": \"USUYU\",\n" +
            "                \"departurePortName\": \"STATEN ISLAND (NY)\",\n" +
            "                \"departureDate\": \"2023-11-22T20:00:00.000+02:00\",\n" +
            "                \"arrivalPort\": \"AUMEL\",\n" +
            "                \"arrivalPortName\": \"MELBOURNE (VI)\",\n" +
            "                \"arrivalDate\": \"2024-01-16T18:30:00.000+02:00\",\n" +
            "                \"transitTime\": 55,\n" +
            "                \"routeLegCount\": 2,\n" +
            "                \"routeLegs\": [\n" +
            "                    {\n" +
            "                        \"legOrder\": 0,\n" +
            "                        \"departurePortName\": \"STATEN ISLAND (NY)\",\n" +
            "                        \"departurePort\": \"USUYU\",\n" +
            "                        \"departureDate\": \"2023-11-22T20:00:00.000+02:00\",\n" +
            "                        \"arrivalPortName\": \"LOS ANGELES (CA)\",\n" +
            "                        \"arrivalPort\": \"USLAX\",\n" +
            "                        \"arrivalDate\": \"2023-12-05T20:00:00.000+02:00\",\n" +
            "                        \"line\": null,\n" +
            "                        \"vesselName\": \"Land Trans\",\n" +
            "                        \"vesselCode\": null,\n" +
            "                        \"lloydsCode\": null,\n" +
            "                        \"callSign\": null,\n" +
            "                        \"voyage\": null,\n" +
            "                        \"leg\": null,\n" +
            "                        \"consortSailingNumber\": null,\n" +
            "                        \"depotFrom\": null,\n" +
            "                        \"depotTo\": null,\n" +
            "                        \"docClosingDate\": null,\n" +
            "                        \"vgmClosingDate\": null,\n" +
            "                        \"firstGateInDate\": null,\n" +
            "                        \"containerClosingDate\": null,\n" +
            "                        \"hazardousDocsCutOff\": null,\n" +
            "                        \"amsClosingDate\": null,\n" +
            "                        \"reeferEntryPortCutOffDate\": null,\n" +
            "                        \"usDocClosingDate\": null\n" +
            "                    },\n" +
            "                    {\n" +
            "                        \"legOrder\": 1,\n" +
            "                        \"departurePortName\": \"LOS ANGELES (CA)\",\n" +
            "                        \"departurePort\": \"USLAX\",\n" +
            "                        \"departureDate\": \"2023-12-06T20:00:00.000+02:00\",\n" +
            "                        \"arrivalPortName\": \"YANTIAN (GD)\",\n" +
            "                        \"arrivalPort\": \"CNYTN\",\n" +
            "                        \"arrivalDate\": \"2023-12-25T18:00:00.000+02:00\",\n" +
            "                        \"line\": \"ZEX\",\n" +
            "                        \"vesselName\": \"FELIXSTOWE\",\n" +
            "                        \"vesselCode\": \"FT6   \",\n" +
            "                        \"lloydsCode\": \"9227039\",\n" +
            "                        \"callSign\": \"C6GT4\",\n" +
            "                        \"voyage\": \"41\",\n" +
            "                        \"leg\": \"W\",\n" +
            "                        \"consortSailingNumber\": null,\n" +
            "                        \"depotFrom\": \"TYM\",\n" +
            "                        \"depotTo\": \"TYI\",\n" +
            "                        \"docClosingDate\": \"2023-11-29T16:00:00.000+02:00\",\n" +
            "                        \"vgmClosingDate\": \"2023-11-30T16:00:00.000+02:00\",\n" +
            "                        \"firstGateInDate\": \"2023-11-27T00:00:00.000+02:00\",\n" +
            "                        \"containerClosingDate\": \"2023-11-30T16:00:00.000+02:00\",\n" +
            "                        \"hazardousDocsCutOff\": \"2023-11-29T12:00:00.000+02:00\",\n" +
            "                        \"amsClosingDate\": null,\n" +
            "                        \"reeferEntryPortCutOffDate\": \"2023-11-29T00:00:00.000+02:00\",\n" +
            "                        \"usDocClosingDate\": null\n" +
            "                    },\n" +
            "                    {\n" +
            "                        \"legOrder\": 2,\n" +
            "                        \"departurePortName\": \"YANTIAN (GD)\",\n" +
            "                        \"departurePort\": \"CNYTN\",\n" +
            "                        \"departureDate\": \"2024-01-02T08:30:00.000+02:00\",\n" +
            "                        \"arrivalPortName\": \"MELBOURNE (VI)\",\n" +
            "                        \"arrivalPort\": \"AUMEL\",\n" +
            "                        \"arrivalDate\": \"2024-01-16T18:30:00.000+02:00\",\n" +
            "                        \"line\": \"ZAX\",\n" +
            "                        \"vesselName\": \"ZIM GANGES\",\n" +
            "                        \"vesselCode\": \"ZB5   \",\n" +
            "                        \"lloydsCode\": \"9954163\",\n" +
            "                        \"callSign\": null,\n" +
            "                        \"voyage\": \"1\",\n" +
            "                        \"leg\": \"S\",\n" +
            "                        \"consortSailingNumber\": null,\n" +
            "                        \"depotFrom\": \"TYI\",\n" +
            "                        \"depotTo\": \"TPA\",\n" +
            "                        \"docClosingDate\": null,\n" +
            "                        \"vgmClosingDate\": null,\n" +
            "                        \"firstGateInDate\": null,\n" +
            "                        \"containerClosingDate\": null,\n" +
            "                        \"hazardousDocsCutOff\": null,\n" +
            "                        \"amsClosingDate\": null,\n" +
            "                        \"reeferEntryPortCutOffDate\": null,\n" +
            "                        \"usDocClosingDate\": null\n" +
            "                    }\n" +
            "                ]\n" +
            "            }\n" +
            "        ]\n" +
            "    }\n" +
            "}";
    private static final String zimResponseStringForLloydsCodeNull = "{\n" +
            "    \"response\": {\n" +
            "        \"routes\": [\t\t\t\n" +
            "            {\n" +
            "                \"routeSequence\": 8,\n" +
            "                \"departurePort\": \"CNSHA\",\n" +
            "                \"departurePortName\": \"SHANGHAI (SH)\",\n" +
            "                \"departureDate\": \"2024-03-09T02:00:00.000+02:00\",\n" +
            "                \"arrivalPort\": \"USLAX\",\n" +
            "                \"arrivalPortName\": \"LOS ANGELES (CA)\",\n" +
            "                \"arrivalDate\": \"2024-04-22T02:00:00.000+03:00\",\n" +
            "                \"transitTime\": 44,\n" +
            "                \"routeLegCount\": 1,\n" +
            "                \"routeLegs\": [\n" +
            "                    {\n" +
            "                        \"legOrder\": 1,\n" +
            "                        \"departurePortName\": \"SHANGHAI (SH)\",\n" +
            "                        \"departurePort\": \"CNSHA\",\n" +
            "                        \"departureDate\": \"2024-03-09T02:00:00.000+02:00\",\n" +
            "                        \"arrivalPortName\": \"NEW YORK (NY)\",\n" +
            "                        \"arrivalPort\": \"USNYC\",\n" +
            "                        \"arrivalDate\": \"2024-04-10T02:00:00.000+03:00\",\n" +
            "                        \"line\": \"ZXB\",\n" +
            "                        \"vesselName\": \"ZIM SAVANNAH\",\n" +
            "                        \"vesselCode\": \"UWK   \",\n" +
            "                        \"lloydsCode\": null,\n" +
            "                        \"callSign\": null,\n" +
            "                        \"voyage\": \"21\",\n" +
            "                        \"leg\": \"E\",\n" +
            "                        \"consortSailingNumber\": null,\n" +
            "                        \"depotFrom\": \"TGD\",\n" +
            "                        \"depotTo\": \"TMT\",\n" +
            "                        \"docClosingDate\": null,\n" +
            "                        \"vgmClosingDate\": null,\n" +
            "                        \"firstGateInDate\": null,\n" +
            "                        \"containerClosingDate\": null,\n" +
            "                        \"hazardousDocsCutOff\": null,\n" +
            "                        \"amsClosingDate\": null,\n" +
            "                        \"reeferEntryPortCutOffDate\": null,\n" +
            "                        \"usDocClosingDate\": null\n" +
            "                    },\n" +
            "                    {\n" +
            "                        \"legOrder\": 2,\n" +
            "                        \"departurePortName\": \"NEW YORK (NY)\",\n" +
            "                        \"departurePort\": \"USNYC\",\n" +
            "                        \"departureDate\": \"2024-04-11T02:00:00.000+03:00\",\n" +
            "                        \"arrivalPortName\": \"LOS ANGELES (CA)\",\n" +
            "                        \"arrivalPort\": \"USLAX\",\n" +
            "                        \"arrivalDate\": \"2024-04-22T02:00:00.000+03:00\",\n" +
            "                        \"line\": null,\n" +
            "                        \"vesselName\": \"Land Trans\",\n" +
            "                        \"vesselCode\": null,\n" +
            "                        \"lloydsCode\": null,\n" +
            "                        \"callSign\": null,\n" +
            "                        \"voyage\": null,\n" +
            "                        \"leg\": null,\n" +
            "                        \"consortSailingNumber\": null,\n" +
            "                        \"depotFrom\": null,\n" +
            "                        \"depotTo\": null,\n" +
            "                        \"docClosingDate\": null,\n" +
            "                        \"vgmClosingDate\": null,\n" +
            "                        \"firstGateInDate\": null,\n" +
            "                        \"containerClosingDate\": null,\n" +
            "                        \"hazardousDocsCutOff\": null,\n" +
            "                        \"amsClosingDate\": null,\n" +
            "                        \"reeferEntryPortCutOffDate\": null,\n" +
            "                        \"usDocClosingDate\": null\n" +
            "                    }\n" +
            "                ]\n" +
            "            }\n" +
            "        ]\n" +
            "    }\n" +
            "}";
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final DateTimeFormatter scheduleFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    String ZIMU = "ZIMU";
    String URI = "https://apigw.zim.com/vesselSchedule/v2/pointToPoint";

    @Mocked
    Client client;

    @Mocked
    ElasticSearchClient elasticSearchClient;

    ExternalServiceDefinition externalServiceDefinition;
    ZimClient zimClient;
    ZimAuthClient zimAuthClient;
    OceanSchedulesConfig osConfig;
    ZimResponse zimResponse;
    ZimResponse zimResponseForNoLloydsCode;
    RealTimeCacheDao realTimeCacheDao;

    @Before
    public void setUp() throws Exception {
        externalServiceDefinition = new ExternalServiceDefinition();
        externalServiceDefinition.setMethod(HttpMethod.GET);
        externalServiceDefinition.setName("zim");
        externalServiceDefinition.setRetry(1);
        externalServiceDefinition.setScacs(Arrays.asList(ZIMU));
        externalServiceDefinition.setUri(URI);
        osConfig = new OceanSchedulesConfig();
        zimAuthClient = new ZimAuthClient(client, osConfig);
        zimClient = new ZimClient(externalServiceDefinition, client, elasticSearchClient, zimAuthClient,realTimeCacheDao,null, osConfig);

        zimResponse = mapper.readValue(zimResponseString, new TypeReference<ZimResponse>(){});
        zimResponseForNoLloydsCode = mapper.readValue(zimResponseStringForLloydsCodeNull, new TypeReference<ZimResponse>() {});
    }

    @Test
    public void validSummaryMappingForNoLloydsCode(){
        List<InttraSchedule> schedules = zimClient.mapCarrierResponseToSchedules(zimResponseForNoLloydsCode);
        InttraSchedule schedule = schedules.get(0);

        assertEquals(zimResponseForNoLloydsCode.getResponse().getRoutes().size(), schedules.size());
        assertEquals(ZIMU, schedule.getScac());
        assertEquals("ZXB", schedule.getServiceName());
        assertEquals("ZIM SAVANNAH", schedule.getVesselName());
        assertEquals("21E", schedule.getVoyageNumber());
        assertEquals(null, schedule.getImoNumber());
        assertEquals("CNSHA", schedule.getOriginUnloc());
        assertNull(schedule.getOriginTerminal());
        assertEquals("USLAX", schedule.getDestinationUnloc());
        assertNull(schedule.getDestinationTerminal());
        assertEquals("2024-03-09 02:00:00", schedule.getOriginDepartureDate().format(scheduleFormatter));
        assertEquals("2024-04-22 02:00:00", schedule.getDestinationArrivalDate().format(scheduleFormatter));
        assertEquals(null, schedule.getTerminalCutoff());
        assertNull(schedule.getTotalDuration());
        assertEquals("transshipment", schedule.getScheduleType());

    }

    @Test
    public void validMapInputQueryParamsToCarrierRequestQueryParams() {
        String origin = "ORIGIN";
        String dest = "DESTINATION";
        String searchDate = "2021-07-01";
        String toDate = "2021-07-08";
        int weeksOut = 1;
        Map<String, Object> userRequest = buildRequest(origin, dest, searchDate, weeksOut);
        MultivaluedMap<String, Object> zimRequest = zimClient.mapInputQueryParamsToCarrierRequestQueryParams(userRequest);
        assertEquals(origin,zimRequest.getFirst(ZimClient.ZIM_ORIGIN_PORT));
        assertEquals(dest, zimRequest.getFirst(ZimClient.ZIM_DESTINATION_PORT));
        assertEquals(searchDate, zimRequest.getFirst(ZimClient.ZIM_SEARCH_FROM_DATE).toString());
        assertEquals(toDate, zimRequest.getFirst(ZimClient.ZIM_SEARCH_TO_DATE).toString());
    }

    @Test
    public void getResponseType() {
        GenericType<ZimResponse> expectedType = new GenericType<ZimResponse>() {};
        Object responseType = zimClient.getResponseType();
        assertEquals(expectedType, responseType);
    }

    @Test
    public void validMapCarrierResponseToSchedules() {
        List<InttraSchedule> schedules = zimClient.mapCarrierResponseToSchedules(zimResponse);

        InttraSchedule schedule = schedules.get(0);
        assertEquals(zimResponse.getResponse().getRoutes().size(), schedules.size());
        assertEquals(ZIMU, schedule.getScac());
        assertEquals("ZEX", schedule.getServiceName());
        assertEquals("FELIXSTOWE", schedule.getVesselName());
        assertEquals("41W", schedule.getVoyageNumber());
        assertEquals("9227039", schedule.getImoNumber());
        assertEquals("USUYU", schedule.getOriginUnloc());
        assertNull(schedule.getOriginTerminal());
        assertEquals("AUMEL", schedule.getDestinationUnloc());
        assertNull(schedule.getDestinationTerminal());
        assertEquals("2023-11-22 20:00:00", schedule.getOriginDepartureDate().format(scheduleFormatter));
        assertEquals("2024-01-16 18:30:00", schedule.getDestinationArrivalDate().format(scheduleFormatter));
        assertEquals(null, schedule.getTerminalCutoff());
        assertNull(schedule.getTotalDuration());
        assertEquals("transshipment", schedule.getScheduleType());
    }

    @Test
    public void validLegMapCarrierResponseToSchedules() {
        List<InttraSchedule> schedules = zimClient.mapCarrierResponseToSchedules(zimResponse);
        InttraSchedule schedule = schedules.get(0);
        assertEquals(zimResponse.getResponse().getRoutes().get(0).getRouteLegs().size(), schedule.getLegs().size());

        InttraLeg inttraLeg = schedule.getLegs().get(0);
        assertEquals(1, inttraLeg.getSequence().intValue());
        assertEquals(null, inttraLeg.getTransportID());
        assertEquals(null, inttraLeg.getServiceName());
        assertEquals("Land Trans", inttraLeg.getTransportName());
        assertEquals("Land Trans", inttraLeg.getTransportType());
        assertEquals(null, inttraLeg.getConveyanceNumber());
        assertEquals("USUYU", inttraLeg.getDepartureUnloc());
        assertEquals(null, inttraLeg.getDepartureTerminal());
        assertEquals("2023-11-22 20:00:00", inttraLeg.getDepartureDate().format(scheduleFormatter));
        assertEquals("USLAX", inttraLeg.getArrivalUnloc());
        assertEquals(null, inttraLeg.getArrivalTerminal());
        assertEquals("2023-12-05 20:00:00", inttraLeg.getArrivalDate().format(scheduleFormatter));
        assertFalse(inttraLeg.getTransshipmentIndicator());
        assertNull(inttraLeg.getTransitDuration());

        inttraLeg = schedule.getLegs().get(1);
        assertEquals(2, inttraLeg.getSequence().intValue());
        assertEquals("9227039", inttraLeg.getTransportID());
        assertEquals("ZEX", inttraLeg.getServiceName());
        assertEquals("FELIXSTOWE", inttraLeg.getTransportName());
        assertEquals(SharedConstants.LINER, inttraLeg.getTransportType());
        assertEquals("41W", inttraLeg.getConveyanceNumber());
        assertEquals("USLAX", inttraLeg.getDepartureUnloc());
        assertEquals(null, inttraLeg.getDepartureTerminal());
        assertEquals("2023-12-06 20:00:00", inttraLeg.getDepartureDate().format(scheduleFormatter));
        assertEquals("CNYTN", inttraLeg.getArrivalUnloc());
        assertEquals(null, inttraLeg.getArrivalTerminal());
        assertEquals("2023-12-25 18:00:00", inttraLeg.getArrivalDate().format(scheduleFormatter));
        assertTrue(inttraLeg.getTransshipmentIndicator());
        assertNull(inttraLeg.getTransitDuration());

        inttraLeg = schedule.getLegs().get(2);
        assertEquals(3, inttraLeg.getSequence().intValue());
        assertEquals("9954163", inttraLeg.getTransportID());
        assertEquals("ZAX", inttraLeg.getServiceName());
        assertEquals("ZIM GANGES", inttraLeg.getTransportName());
        assertEquals(SharedConstants.LINER, inttraLeg.getTransportType());
        assertEquals("1S", inttraLeg.getConveyanceNumber());
        assertEquals("CNYTN", inttraLeg.getDepartureUnloc());
        assertEquals(null, inttraLeg.getDepartureTerminal());
        assertEquals("2024-01-02 08:30:00", inttraLeg.getDepartureDate().format(scheduleFormatter));
        assertEquals("AUMEL", inttraLeg.getArrivalUnloc());
        assertEquals(null, inttraLeg.getArrivalTerminal());
        assertEquals("2024-01-16 18:30:00", inttraLeg.getArrivalDate().format(scheduleFormatter));
        assertTrue(inttraLeg.getTransshipmentIndicator());
        assertNull(inttraLeg.getTransitDuration());
    }

    @Test
    public void invalidDepartureDate() throws IOException {
        String invalidZimResponseString = zimResponseString.replace("2023-11-22T20:00:00.000+02:00", "");
        ZimResponse invalidZimResponse = mapper.readValue(invalidZimResponseString, new TypeReference<ZimResponse>(){});
        List<InttraSchedule> schedules = zimClient.mapCarrierResponseToSchedules(invalidZimResponse);
        assertNull(schedules.get(0).getLegs().get(0).getDepartureDate());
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