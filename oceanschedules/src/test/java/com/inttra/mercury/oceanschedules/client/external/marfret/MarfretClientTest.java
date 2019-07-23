package com.inttra.mercury.oceanschedules.client.external.marfret;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.TestHelper;
import com.inttra.mercury.oceanschedules.client.CommonClient;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.marfret.model.MarfretResponse;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.util.SharedConstants;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import javax.ws.rs.HttpMethod;
import javax.ws.rs.client.Client;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedMap;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static com.inttra.mercury.TestHelper.MFUS;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.DESTINATION_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.LINER;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ORIGIN_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SCACS;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SEARCH_DATE;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SEARCH_DATE_TYPE;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.WEEKS_OUT;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class MarfretClientTest {
    private static final String mfResponseString = "{\n" +
            "    \"direct\": [],\n" +
            "    \"transshipment\": [\n" +
            "        {\n" +
            "            \"carrierName\": \"MARFRET\",\n" +
            "            \"scac\": \"MFUS\",\n" +
            "            \"originUnloc\": \"ITLIV\",\n" +
            "            \"originCityName\": \"LIVORNO\",\n" +
            "            \"originCountry\": \"IT\",\n" +
            "            \"originDepartureDate\": \"2018-12-11 00:00:00\",\n" +
            "            \"originSubdivision\": \"\",\n" +
            "            \"originTerminal\": \"\",\n" +
            "            \"destinationUnloc\": \"PFPPT\",\n" +
            "            \"destinationCityName\": \"PAPEETE\",\n" +
            "            \"destinationCountry\": \"PAPEETE\",\n" +
            "            \"destinationArrivalDate\": \"2019-01-23 00:00:00\",\n" +
            "            \"destinationSubdivision\": \"\",\n" +
            "            \"destinationTerminal\": \"TER PFPPT\",\n" +
            "            \"bkCutoff\": \"\",\n" +
            "            \"hazBkCutoff\": \"\",\n" +
            "            \"imoNumber\": \"9504607\",\n" +
            "            \"reeferCutoff\": \"\",\n" +
            "            \"serviceName\": \"Marfret Med-Caribbean Service\",\n" +
            "            \"siCutoff\": \"\",\n" +
            "            \"terminalCutoff\": \"\",\n" +
            "            \"totalDuration\": 13,\n" +
            "            \"vesselName\": \"BANAK\",\n" +
            "            \"vgmCutoff\": \"\",\n" +
            "            \"voyageNumber\": \"19050003\",\n" +
            "            \"legs\": [\n" +
            "                {\n" +
            "                    \"arrivalCityName\": \"CARTAGENA\",\n" +
            "                    \"arrivalCountry\": \"CO\",\n" +
            "                    \"arrivalDate\": \"2018-12-30 00:00:00\",\n" +
            "                    \"arrivalSubdivision\": \"\",\n" +
            "                    \"arrivalTerminal\": \"TER COCTG\",\n" +
            "                    \"arrivalUnloc\": \"COCTG\",\n" +
            "                    \"departureCityName\": \"LIVORNO\",\n" +
            "                    \"departureCountry\": \"IT\",\n" +
            "                    \"departureDate\": \"2018-12-12 00:00:00\",\n" +
            "                    \"departureSubdivision\": \"\",\n" +
            "                    \"departureTerminal\": \"TDT\",\n" +
            "                    \"departureUnloc\": \"ITLIV\",\n" +
            "                    \"conveyanceNumber\": \"19050003\",\n" +
            "                    \"sequence\": 1,\n" +
            "                    \"serviceName\": \"Marfret Med-Caribbean Service\",\n" +
            "                    \"transitDuration\": \"18\",\n" +
            "                    \"transportID\": \"\",\n" +
            "                    \"transportName\": \"BANAK\",\n" +
            "                    \"transportType\": \"Ocean Vessel\",\n" +
            "                    \"transshipmentIndicator\": false\n" +
            "                },\n" +
            "                {\n" +
            "                    \"arrivalCityName\": \"PAPEETE\",\n" +
            "                    \"arrivalCountry\": \"PF\",\n" +
            "                    \"arrivalDate\": \"2019-01-23 00:00:00\",\n" +
            "                    \"arrivalSubdivision\": \"\",\n" +
            "                    \"arrivalTerminal\": \"TER PFPPT\",\n" +
            "                    \"arrivalUnloc\": \"PFPPT\",\n" +
            "                    \"departureCityName\": \"CARTAGENA\",\n" +
            "                    \"departureCountry\": \"CO\",\n" +
            "                    \"departureDate\": \"2019-01-10 00:00:00\",\n" +
            "                    \"departureSubdivision\": \"\",\n" +
            "                    \"departureTerminal\": \"TER COCTG\",\n" +
            "                    \"departureUnloc\": \"COCTG\",\n" +
            "                    \"conveyanceNumber\": \"19190009\",\n" +
            "                    \"sequence\": 2,\n" +
            "                    \"serviceName\": \"NASP\",\n" +
            "                    \"transitDuration\": \"13\",\n" +
            "                    \"transportID\": \"\",\n" +
            "                    \"transportName\": \"SEATRADE WHITE\",\n" +
            "                    \"transportType\": \"Ocean Vessel\",\n" +
            "                    \"transshipmentIndicator\": true\n" +
            "                }\n" +
            "            ]\n" +
            "        }\n" +
            "    ]\n" +
            "}";

    private static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final TestHelper helper = new TestHelper();
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final String MF_URI = "http://mf.com";
    private static final String KEY_NAME = "marfret";

    @Mocked
    Client client;

    @Mocked
    ElasticSearchClient elasticSearchClient;

    MarfretClient mfClient;

    @Before
    public void setUp() throws Exception {
        ExternalServiceDefinition externalServiceDefinition = new ExternalServiceDefinition();
        externalServiceDefinition.setMethod(HttpMethod.GET);
        externalServiceDefinition.setName(KEY_NAME);
        externalServiceDefinition.setRetry(1);
        externalServiceDefinition.setScacs(Arrays.asList(MFUS));
        externalServiceDefinition.setUri(MF_URI);
        mfClient = new MarfretClient(externalServiceDefinition, client, elasticSearchClient);
    }

    @Test
    public void getCarrierResponse(@Mocked CommonClient commonClient) throws IOException {
        Map<String, Object> userRequest = helper.buildSingleDefaultRequest();
        userRequest.put(SharedConstants.SCACS, MFUS);
        MarfretResponse expectedMfResponse = mapper.readValue(mfResponseString, new TypeReference<MarfretResponse>(){});

        new Expectations() {{
            commonClient.postWithQueryParam(
                    anyString,
                    (MultivaluedMap<String, Object>) any,
                    null,
                    anyInt,
                    (MultivaluedMap<String, Object>) any,
                    (GenericType<MarfretResponse>) any); result = expectedMfResponse;
        }};
        MarfretResponse mfResponse = mfClient.getCarrierResponse(userRequest, mfClient.getResponseType());
        assertEquals(expectedMfResponse, mfResponse);
    }

    @Test
    public void mapInputQueryParamsToCarrierRequestQueryParams() {
        Map<String, Object> userRequest = helper.buildSingleDefaultRequest();
        userRequest.put(SharedConstants.SCACS, MFUS);
        MultivaluedMap<String, Object> mfRequest = mfClient.mapInputQueryParamsToCarrierRequestQueryParams(userRequest);

        assertEquals(TestHelper.DEFAULT_ORIGIN, mfRequest.getFirst(ORIGIN_PORT));
        assertEquals(TestHelper.DEFAULT_DESTINATION, mfRequest.getFirst(DESTINATION_PORT));
        assertEquals(MFUS, mfRequest.getFirst(SCACS));
        assertEquals(TestHelper.DEFAULT_SEARCH_DATE, mfRequest.getFirst(SEARCH_DATE));
        assertEquals(TestHelper.DEFAULT_SEARCH_DATE_TYPE, mfRequest.getFirst(SEARCH_DATE_TYPE));
        assertEquals(TestHelper.DEFAULT_WEEKS_OUT, mfRequest.getFirst(WEEKS_OUT));
    }


    @Test
    public void mapValidCarrierResponseToSchedules() throws IOException {
        MarfretResponse mfResponse = mapper.readValue(mfResponseString, new TypeReference<MarfretResponse>(){});
        List<InttraSchedule> schedules = mfClient.mapCarrierResponseToSchedules(mfResponse);

        InttraSchedule schedule = schedules.get(0);
        assertEquals(MFUS, schedule.getScac());
        assertEquals("Marfret Med-Caribbean Service", schedule.getServiceName());
        assertEquals("ITLIV", schedule.getOriginUnloc());
        assertEquals("", schedule.getOriginTerminal());
        assertEquals("2018-12-11 00:00:00", schedule.getOriginDepartureDate().format(dateTimeFormatter));
        assertEquals("PFPPT", schedule.getDestinationUnloc());
        assertEquals("TER PFPPT", schedule.getDestinationTerminal());
        assertEquals("2019-01-23 00:00:00", schedule.getDestinationArrivalDate().format(dateTimeFormatter));
        assertEquals("BANAK", schedule.getVesselName());
        assertEquals("9504607", schedule.getImoNumber());
        assertEquals("19050003", schedule.getVoyageNumber());
        assertEquals(13, schedule.getTotalDuration().intValue());
        assertEquals("transshipment", schedule.getScheduleType());

        InttraLeg leg1 = schedule.getLegs().get(0);
        assertEquals(Integer.valueOf(1), leg1.getSequence());
        assertEquals("Marfret Med-Caribbean Service", leg1.getServiceName());
        assertEquals(LINER, leg1.getTransportType());
        assertEquals("BANAK", leg1.getTransportName());
        assertEquals("19050003", leg1.getConveyanceNumber());
        assertEquals("", leg1.getTransportID());
        assertEquals("ITLIV", leg1.getDepartureUnloc());
        assertEquals("TDT", leg1.getDepartureTerminal());
        assertEquals("2018-12-12 00:00:00", leg1.getDepartureDate().format(dateTimeFormatter));
        assertEquals("COCTG", leg1.getArrivalUnloc());
        assertEquals("TER COCTG", leg1.getArrivalTerminal());
        assertEquals("2018-12-30 00:00:00", leg1.getArrivalDate().format(dateTimeFormatter));
        assertEquals(Integer.valueOf(18), leg1.getTransitDuration());
        assertFalse(leg1.getTransshipmentIndicator());

        InttraLeg leg2 = schedule.getLegs().get(1);
        assertEquals(Integer.valueOf(2), leg2.getSequence());
        assertEquals("NASP", leg2.getServiceName());
        assertEquals(LINER, leg2.getTransportType());
        assertEquals("SEATRADE WHITE", leg2.getTransportName());
        assertEquals("19190009", leg2.getConveyanceNumber());
        assertEquals("", leg2.getTransportID());
        assertEquals("COCTG", leg2.getDepartureUnloc());
        assertEquals("TER COCTG", leg2.getDepartureTerminal());
        assertEquals("2019-01-10 00:00:00", leg2.getDepartureDate().format(dateTimeFormatter));
        assertEquals("PFPPT", leg2.getArrivalUnloc());
        assertEquals("TER PFPPT", leg2.getArrivalTerminal());
        assertEquals("2019-01-23 00:00:00", leg2.getArrivalDate().format(dateTimeFormatter));
        assertEquals(Integer.valueOf(13), leg2.getTransitDuration());
        assertTrue(leg2.getTransshipmentIndicator());
    }

    @Test
    public void mapNullSchedulesCarrierResponseToSchedules() throws IOException {
        MarfretResponse mfResponse = mapper.readValue(mfResponseString, new TypeReference<MarfretResponse>(){});
        mfResponse.setDirect(null);
        mfResponse.setTransshipment(null);
        List<InttraSchedule> schedules = mfClient.mapCarrierResponseToSchedules(mfResponse);
        assertEquals(0L, schedules.size());
    }

    @Test
    public void mapEmptySchedulesCarrierResponseToSchedules() throws IOException {
        MarfretResponse mfResponse = mapper.readValue(mfResponseString, new TypeReference<MarfretResponse>(){});
        mfResponse.setDirect(new ArrayList<>());
        mfResponse.setTransshipment(new ArrayList<>());
        List<InttraSchedule> schedules = mfClient.mapCarrierResponseToSchedules(mfResponse);
        assertEquals(0L, schedules.size());
    }
}