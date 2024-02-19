package com.inttra.mercury.oceanschedules.client.external.sealead;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.client.external.sealead.SeaLeadClient;
import com.inttra.mercury.oceanschedules.client.external.sealead.model.SeaLeadResponse;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.persistence.cache.RealTimeCacheDao;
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

import static com.inttra.mercury.oceanschedules.util.SharedConstants.DESTINATION_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ORIGIN_PORT;
import static org.junit.Assert.*;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;


public class SeaLeadClientTest {

    private static final String sealeadResponseStringWithoutLegs ="{\n" +
            "    \"d\": {\n" +
            "        \"results\": [\n" +
            "            {\n" +
            "                \"__metadata\": {\n" +
            "                    \"id\": \"https://prd.fullsteam.online:443/sap/opu/odata/sap/ZTM_GWA_INTTRA_SRV/ScheduleSet(binary'')\",\n" +
            "                    \"uri\": \"https://prd.fullsteam.online:443/sap/opu/odata/sap/ZTM_GWA_INTTRA_SRV/ScheduleSet(binary'')\",\n" +
            "                    \"type\": \"ZTM_GWA_INTTRA_SRV.Schedule\"\n" +
            "                },\n" +
            "                \"ScheduleId\": \"DF57CCF4CB521EEEABBD249858D96629\",\n" +
            "                \"Bkcutoff\": \"\",\n" +
            "                \"Carriername\": \"SEALEAD SHIPPING PTE LTD\",\n" +
            "                \"Destinationarrivaldate\": \"20230917090000 \",\n" +
            "                \"Destinationcityname\": \"Ningbo\",\n" +
            "                \"Destinationcountry\": \"CN\",\n" +
            "                \"Destinationsubdivision\": \"\",\n" +
            "                \"Destinationterminal\": \"Ningbo Beilun Terminal\",\n" +
            "                \"Destinationunloc\": \"CNNBG\",\n" +
            "                \"Estimatedterminalcutoff\": \"\",\n" +
            "                \"Hazbkcutoff\": \"\",\n" +
            "                \"Imonumber\": \"9938951\",\n" +
            "                \"Origincityname\": \"JEDDAH\",\n" +
            "                \"Origincountry\": \"SA\",\n" +
            "                \"Origindeparturedate\": \"20230811164200 \",\n" +
            "                \"Originsubdivision\": \"\",\n" +
            "                \"Originterminal\": \"Red Sea Gateway Terminal (until 2020)\",\n" +
            "                \"Originunloc\": \"SAJED\",\n" +
            "                \"Reefercutoff\": \"\",\n" +
            "                \"Scac\": \"SJHH\",\n" +
            "                \"Scheduletype\": \"direct\",\n" +
            "                \"Servicename\": \"\",\n" +
            "                \"Sicutoff\": \"\",\n" +
            "                \"Terminalcutoff\": \"\",\n" +
            "                \"Totalduration\": \"\",\n" +
            "                \"Vesselname\": \"ZHONG GU XI AN\",\n" +
            "                \"Vgmcutoff\": \"\",\n" +
            "                \"Voyagenumber\": \"5CX23029\",\n" +
            "                \"ActionIndicator\": \"\",\n" +
            "                \"Zkey\": \"\",\n" +
            "                \"ScheduleToLeg\": {\n" +
            "                    \"results\": []\n" +
            "                }\n" +
            "            }\n" +
            "\t\t]\n" +
            "\t}\n" +
            "}";
    private static final String sealeadResponseStringWithLegs ="{\n" +
            "    \"d\": {\n" +
            "        \"results\": [\n" +
            "            {\n" +
            "                \"__metadata\": {\n" +
            "                    \"id\": \"https://prd.fullsteam.online:443/sap/opu/odata/sap/ZTM_GWA_INTTRA_SRV/ScheduleSet(binary'')\",\n" +
            "                    \"uri\": \"https://prd.fullsteam.online:443/sap/opu/odata/sap/ZTM_GWA_INTTRA_SRV/ScheduleSet(binary'')\",\n" +
            "                    \"type\": \"ZTM_GWA_INTTRA_SRV.Schedule\"\n" +
            "                },\n" +
            "                \"ScheduleId\": \"DF57CCF4CB521EEEABBD249858DA0629\",\n" +
            "                \"Bkcutoff\": \"\",\n" +
            "                \"Carriername\": \"SEALEAD SHIPPING PTE LTD\",\n" +
            "                \"Destinationarrivaldate\": \"20230914073600 \",\n" +
            "                \"Destinationcityname\": \"Qingdao\",\n" +
            "                \"Destinationcountry\": \"CN\",\n" +
            "                \"Destinationsubdivision\": \"\",\n" +
            "                \"Destinationterminal\": \"QQICT - Qingdao Qianwan Intelligent Cont\",\n" +
            "                \"Destinationunloc\": \"CNQDG\",\n" +
            "                \"Estimatedterminalcutoff\": \"\",\n" +
            "                \"Hazbkcutoff\": \"\",\n" +
            "                \"Imonumber\": \"9938949\",\n" +
            "                \"Origincityname\": \"JEDDAH\",\n" +
            "                \"Origincountry\": \"SA\",\n" +
            "                \"Origindeparturedate\": \"20230822175400 \",\n" +
            "                \"Originsubdivision\": \"\",\n" +
            "                \"Originterminal\": \"Red Sea Gateway Terminal (until 2020)\",\n" +
            "                \"Originunloc\": \"SAJED\",\n" +
            "                \"Reefercutoff\": \"\",\n" +
            "                \"Scac\": \"SJHH\",\n" +
            "                \"Scheduletype\": \"transshipment\",\n" +
            "                \"Servicename\": \"\",\n" +
            "                \"Sicutoff\": \"\",\n" +
            "                \"Terminalcutoff\": \"\",\n" +
            "                \"Totalduration\": \"\",\n" +
            "                \"Vesselname\": \"ZHONG GU LAN ZHOU\",\n" +
            "                \"Vgmcutoff\": \"\",\n" +
            "                \"Voyagenumber\": \"5CX23028\",\n" +
            "                \"ActionIndicator\": \"\",\n" +
            "                \"Zkey\": \"\",\n" +
            "                \"ScheduleToLeg\": {\n" +
            "                    \"results\": [\n" +
            "                        {\n" +
            "                            \"__metadata\": {\n" +
            "                                \"id\": \"https://prd.fullsteam.online:443/sap/opu/odata/sap/ZTM_GWA_INTTRA_SRV/LegsSet(binary'DF57CCF4CB521EEEABBD249858DA0629')\",\n" +
            "                                \"uri\": \"https://prd.fullsteam.online:443/sap/opu/odata/sap/ZTM_GWA_INTTRA_SRV/LegsSet(binary'DF57CCF4CB521EEEABBD249858DA0629')\",\n" +
            "                                \"type\": \"ZTM_GWA_INTTRA_SRV.Legs\"\n" +
            "                            },\n" +
            "                            \"Arrivalcityname\": \"Qingdao\",\n" +
            "                            \"Arrivalcountry\": \"CN\",\n" +
            "                            \"Arrivaldate\": \"20230914073600 \",\n" +
            "                            \"Arrivalterminal\": \"QQICT - Qingdao Qianwan Intelligent Cont\",\n" +
            "                            \"Arrivalunloc\": \"CNQDG\",\n" +
            "                            \"Departurecityname\": \"JEDDAH\",\n" +
            "                            \"Departurecountry\": \"SA\",\n" +
            "                            \"Departuredate\": \"20230822175400 \",\n" +
            "                            \"Departureterminal\": \"Red Sea Gateway Terminal (until 2020)\",\n" +
            "                            \"Departureunloc\": \"SAJED\",\n" +
            "                            \"Sequence\": 1,\n" +
            "                            \"Servicename\": \"\",\n" +
            "                            \"Voyagenumber\": \"5CX23028\",\n" +
            "                            \"Imonumber\": \"9938949\",\n" +
            "                            \"Vesselname\": \"ZHONG GU LAN ZHOU\",\n" +
            "                            \"Zkey\": \"31fM9MtSHu6rvSSYWNoGKQ==\"\n" +
            "                        },\n" +
            "                        {\n" +
            "                            \"__metadata\": {\n" +
            "                                \"id\": \"https://prd.fullsteam.online:443/sap/opu/odata/sap/ZTM_GWA_INTTRA_SRV/LegsSet(binary'DF57CCF4CB521EEEABBD249858DA0629')\",\n" +
            "                                \"uri\": \"https://prd.fullsteam.online:443/sap/opu/odata/sap/ZTM_GWA_INTTRA_SRV/LegsSet(binary'DF57CCF4CB521EEEABBD249858DA0629')\",\n" +
            "                                \"type\": \"ZTM_GWA_INTTRA_SRV.Legs\"\n" +
            "                            },\n" +
            "                            \"Arrivalcityname\": \"Ningbo\",\n" +
            "                            \"Arrivalcountry\": \"CN\",\n" +
            "                            \"Arrivaldate\": \"20230920074800 \",\n" +
            "                            \"Arrivalterminal\": \"Ningbo Beilun Terminal\",\n" +
            "                            \"Arrivalunloc\": \"CNNBG\",\n" +
            "                            \"Departurecityname\": \"Qingdao\",\n" +
            "                            \"Departurecountry\": \"CN\",\n" +
            "                            \"Departuredate\": \"20230915044800 \",\n" +
            "                            \"Departureterminal\": \"QQICT - Qingdao Qianwan Intelligent Cont\",\n" +
            "                            \"Departureunloc\": \"CNQDG\",\n" +
            "                            \"Sequence\": 2,\n" +
            "                            \"Servicename\": \"\",\n" +
            "                            \"Voyagenumber\": \"5CX23038\",\n" +
            "                            \"Imonumber\": \"9938949\",\n" +
            "                            \"Vesselname\": \"ZHONG GU LAN ZHOU\",\n" +
            "                            \"Zkey\": \"31fM9MtSHu6rvSSYWNoGKQ==\"\n" +
            "                        }\n" +
            "                    ]\n" +
            "                }\n" +
            "            }\n" +
            "\t\t]\n" +
            "\t}\n" +
            "}";

    private static final ObjectMapper mapper = new ObjectMapper();
    private static final DateTimeFormatter scheduleFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    String SJHH = "SJHH";
    String URI = "https://prd.fullsteam.online/sap/opu/odata/sap/ZTM_GWA_INTTRA_SRV/ScheduleSet";

    @Mocked
    Client client;

    @Mocked
    ElasticSearchClient elasticSearchClient;

    ExternalServiceDefinition externalServiceDefinition;
    SeaLeadClient sealeadClient;
    OceanSchedulesConfig osConfig;
    SeaLeadResponse seaLeadResponseForDirect;
    SeaLeadResponse seaLeadResponseForTransshipment;
    RealTimeCacheDao realTimeCacheDao;

    @Before
    public void setUp() throws Exception {
        externalServiceDefinition = new ExternalServiceDefinition();
        externalServiceDefinition.setMethod(HttpMethod.GET);
        externalServiceDefinition.setName("sealead");
        externalServiceDefinition.setRetry(1);
        externalServiceDefinition.setScacs(Arrays.asList(SJHH));
        externalServiceDefinition.setUri(URI);
        osConfig = new OceanSchedulesConfig();
        sealeadClient = new SeaLeadClient(externalServiceDefinition, client, elasticSearchClient,null);

        seaLeadResponseForDirect = mapper.readValue(sealeadResponseStringWithoutLegs, new TypeReference<SeaLeadResponse>(){});
        seaLeadResponseForTransshipment = mapper.readValue(sealeadResponseStringWithLegs, new TypeReference<SeaLeadResponse>(){});
    }

    @Test
    public void validMapInputQueryParamsToCarrierRequestQueryParams() {
        String filter = "Originunloc eq 'SAJED' and Destinationunloc eq 'CNNBG' and Origindeparturedate eq '2023-08-07T00:00:00'";
        String origin = "SAJED";
        String dest = "CNNBG";
        String dateType = SearchDateType.ByDepartureDate.name();
        String searchDate = "2023-08-07";
        int weeksOut = 25;
        Map<String, Object> userRequest = buildRequest(origin, dest, dateType, searchDate, weeksOut);
        MultivaluedMap<String, Object> sealeadRequest = sealeadClient.mapInputQueryParamsToCarrierRequestQueryParams(userRequest);
        assertEquals("ScheduleToLeg",sealeadRequest.getFirst(SeaLeadClient.SEALEAD_EXPAND));
        assertEquals("json", sealeadRequest.getFirst(SeaLeadClient.SEALEAD_FORMAT));
        assertEquals(filter, sealeadRequest.getFirst(SeaLeadClient.SEALEAD_FILTER).toString());
        assertEquals("500", sealeadRequest.getFirst(SeaLeadClient.SEALEAD_SAP_CLIENT).toString());
    }

    @Test
    public void getResponseType() {
        GenericType<SeaLeadResponse> expectedType = new GenericType<SeaLeadResponse>() {};
        Object responseType = sealeadClient.getResponseType();
        assertEquals(expectedType, responseType);
    }

    @Test
    public void validMapCarrierResponseToSchedulesForDirect() {
        //For direct schedules

        List<InttraSchedule> schedules = sealeadClient.mapCarrierResponseToSchedules(seaLeadResponseForDirect);

        InttraSchedule schedule = schedules.get(0);
        assertEquals(seaLeadResponseForDirect.getSchedules().getResults().size(), schedules.size());
        assertEquals(SJHH, schedule.getScac());
        assertEquals("", schedule.getServiceName());
        assertEquals("ZHONG GU XI AN", schedule.getVesselName());
        assertEquals("5CX23029", schedule.getVoyageNumber());
        assertEquals("9938951", schedule.getImoNumber());
        assertEquals("SAJED", schedule.getOriginUnloc());
        assertEquals("Red Sea Gateway Terminal (until 2020)",schedule.getOriginTerminal());
        assertEquals("CNNBG", schedule.getDestinationUnloc());
        assertEquals("Ningbo Beilun Terminal", schedule.getDestinationTerminal());
        assertEquals("2023-08-11 16:42:00", schedule.getOriginDepartureDate().format(scheduleFormatter));
        assertEquals("2023-09-17 09:00:00", schedule.getDestinationArrivalDate().format(scheduleFormatter));
        assertEquals(null, schedule.getTerminalCutoff());
        assertNull(schedule.getTotalDuration());
        assertEquals("direct", schedule.getScheduleType());
    }

    @Test
    public void validMapCarrierResponseToSchedulesForTransshipment() {
        //For transshipment schedules

        List<InttraSchedule> schedules = sealeadClient.mapCarrierResponseToSchedules(seaLeadResponseForTransshipment);

        InttraSchedule schedule = schedules.get(0);
        assertEquals(seaLeadResponseForTransshipment.getSchedules().getResults().size(), schedules.size());
        assertEquals(SJHH, schedule.getScac());
        assertEquals("", schedule.getServiceName());
        assertEquals("ZHONG GU LAN ZHOU", schedule.getVesselName());
        assertEquals("5CX23028", schedule.getVoyageNumber());
        assertEquals("9938949", schedule.getImoNumber());
        assertEquals("SAJED", schedule.getOriginUnloc());
        assertEquals("Red Sea Gateway Terminal (until 2020)",schedule.getOriginTerminal());
        assertEquals("CNNBG", schedule.getDestinationUnloc());
        assertEquals("Ningbo Beilun Terminal", schedule.getDestinationTerminal());
        assertEquals("2023-08-22 17:54:00", schedule.getOriginDepartureDate().format(scheduleFormatter));
        assertEquals("2023-09-20 07:48:00", schedule.getDestinationArrivalDate().format(scheduleFormatter));
        assertEquals(null, schedule.getTerminalCutoff());
        assertNull(schedule.getTotalDuration());
        assertEquals("transshipment", schedule.getScheduleType());
    }
    @Test
    public void validLegMapCarrierResponseToSchedulesForTransshipment() {
        List<InttraSchedule> schedules = sealeadClient.mapCarrierResponseToSchedules(seaLeadResponseForTransshipment);
        InttraSchedule schedule = schedules.get(0);
        assertEquals(2, schedule.getLegs().size());

        InttraLeg inttraLeg = schedule.getLegs().get(0);
        assertEquals(1, inttraLeg.getSequence().intValue());
        assertEquals("9938949", inttraLeg.getTransportID());
        assertEquals("", inttraLeg.getServiceName());
        assertEquals("ZHONG GU LAN ZHOU", inttraLeg.getTransportName());
        assertEquals(SharedConstants.LINER, inttraLeg.getTransportType());
        assertEquals("5CX23028", inttraLeg.getConveyanceNumber());
        assertEquals("SAJED", inttraLeg.getDepartureUnloc());
        assertEquals("Red Sea Gateway Terminal (until 2020)", inttraLeg.getDepartureTerminal());
        assertEquals("2023-08-22 17:54:00", inttraLeg.getDepartureDate().format(scheduleFormatter));
        assertEquals("CNQDG", inttraLeg.getArrivalUnloc());
        assertEquals("QQICT - Qingdao Qianwan Intelligent Cont", inttraLeg.getArrivalTerminal());
        assertEquals("2023-09-14 07:36:00", inttraLeg.getArrivalDate().format(scheduleFormatter));
        assertFalse(inttraLeg.getTransshipmentIndicator());
        assertNull(inttraLeg.getTransitDuration());


        inttraLeg = schedule.getLegs().get(1);
        assertEquals(2, inttraLeg.getSequence().intValue());
        assertEquals("9938949", inttraLeg.getTransportID());
        assertEquals("", inttraLeg.getServiceName());
        assertEquals("ZHONG GU LAN ZHOU", inttraLeg.getTransportName());
        assertEquals(SharedConstants.LINER, inttraLeg.getTransportType());
        assertEquals("5CX23038", inttraLeg.getConveyanceNumber());
        assertEquals("CNQDG", inttraLeg.getDepartureUnloc());
        assertEquals("QQICT - Qingdao Qianwan Intelligent Cont", inttraLeg.getDepartureTerminal());
        assertEquals("2023-09-15 04:48:00", inttraLeg.getDepartureDate().format(scheduleFormatter));
        assertEquals("CNNBG", inttraLeg.getArrivalUnloc());
        assertEquals("Ningbo Beilun Terminal", inttraLeg.getArrivalTerminal());
        assertEquals("2023-09-20 07:48:00", inttraLeg.getArrivalDate().format(scheduleFormatter));
        assertTrue(inttraLeg.getTransshipmentIndicator());
        assertNull(inttraLeg.getTransitDuration());
    }
    @Test
    public void validLegMapCarrierResponseToSchedulesForDirect() {
        List<InttraSchedule> schedules = sealeadClient.mapCarrierResponseToSchedules(seaLeadResponseForDirect);
        InttraSchedule schedule = schedules.get(0);
        assertNull(schedule.getLegs());
    }
    @Test
    public void invalidDepartureDate() throws IOException {
        String invalidSealeadResponseString = sealeadResponseStringWithLegs.replace("20230822175400 ", "");
        SeaLeadResponse invalidSealeadResponse = mapper.readValue(invalidSealeadResponseString, new TypeReference<SeaLeadResponse>(){});
        List<InttraSchedule> schedules = sealeadClient.mapCarrierResponseToSchedules(invalidSealeadResponse);
        assertEquals(null, schedules.get(0).getLegs().get(0).getDepartureDate());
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