package com.inttra.mercury.oceanschedules.client.external.wecclines;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.TestHelper;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.wecclines.model.WeccSchedule;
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

import static com.inttra.mercury.TestHelper.WECC;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.DESTINATION_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.LINER;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.ORIGIN_PORT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SEARCH_DATE;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SEARCH_DATE_TYPE;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(JMockit.class)
public class WeccClientTest {
    private static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final TestHelper helper = new TestHelper();
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final String weccResponseString = "[\n" +
            "    {\n" +
            "        \"scac\": null,\n" +
            "        \"carrierName\": \"W.E.C. Lines B.V.\",\n" +
            "        \"serviceName\": \"NWC to KAP service SB\",\n" +
            "        \"terminalCutoff\": \"2019-07-24 00:00:00\",\n" +
            "        \"bkCutoff\": null,\n" +
            "        \"siCutoff\": null,\n" +
            "        \"hazBkCutoff\": null,\n" +
            "        \"vgmCutoff\": null,\n" +
            "        \"reeferCutoff\": null,\n" +
            "        \"vesselName\": \"MSC Emma\",\n" +
            "        \"voyageNumber\": \"IS929\",\n" +
            "        \"imoNumber\": \"9463047\",\n" +
            "        \"originUnloc\": \"NLRTM\",\n" +
            "        \"originTerminal\": \"ECT-DDN\",\n" +
            "        \"originDepartureDate\": \"2019-07-27 00:00:00\",\n" +
            "        \"destinationUnloc\": \"KEMBA\",\n" +
            "        \"destinationTerminal\": \"Kenya Ports Authority\",\n" +
            "        \"destinationArrivalDate\": \"2019-08-30 06:30:00\",\n" +
            "        \"transitDuration\": 34,\n" +
            "        \"legs\": [\n" +
            "            {\n" +
            "                \"sequence\": 1,\n" +
            "                \"serviceName\": \"NWC to KAP service SB\",\n" +
            "                \"transportType\": \"Ocean Vessel\",\n" +
            "                \"transportName\": \"MSC Emma\",\n" +
            "                \"conveyanceNumber\": \"IS929\",\n" +
            "                \"transportID\": \"9463047\",\n" +
            "                \"departureUnloc\": \"NLRTM\",\n" +
            "                \"departureTerminal\": \"ECT-DDN\",\n" +
            "                \"departureDate\": \"2019-07-27 00:00:00\",\n" +
            "                \"arrivalUnloc\": \"SAKAC\",\n" +
            "                \"arrivalTerminal\": \"King Abdullah Port\",\n" +
            "                \"arrivalDate\": \"2019-08-07 12:00:00\",\n" +
            "                \"transitDuration\": 11,\n" +
            "                \"transshipmentIndicator\": false\n" +
            "            },\n" +
            "            {\n" +
            "                \"sequence\": 2,\n" +
            "                \"serviceName\": \"Barcelona to Middle East service\",\n" +
            "                \"transportType\": \"Ocean Vessel\",\n" +
            "                \"transportName\": \"MSC Esthi\",\n" +
            "                \"conveyanceNumber\": \"IU927R\",\n" +
            "                \"transportID\": \"9304411\",\n" +
            "                \"departureUnloc\": \"SAKAC\",\n" +
            "                \"departureTerminal\": \"King Abdullah Port\",\n" +
            "                \"departureDate\": \"2019-08-09 22:00:00\",\n" +
            "                \"arrivalUnloc\": \"AEJEA\",\n" +
            "                \"arrivalTerminal\": \"Jebel Ali CT\",\n" +
            "                \"arrivalDate\": \"2019-08-16 20:30:00\",\n" +
            "                \"transitDuration\": 6,\n" +
            "                \"transshipmentIndicator\": false\n" +
            "            },\n" +
            "            {\n" +
            "                \"sequence\": 3,\n" +
            "                \"serviceName\": \"Gulf to East Africa\",\n" +
            "                \"transportType\": \"Ocean Vessel\",\n" +
            "                \"transportName\": \"MSC Cheryl 3\",\n" +
            "                \"conveyanceNumber\": \"OM933A\",\n" +
            "                \"transportID\": \"9194866\",\n" +
            "                \"departureUnloc\": \"AEJEA\",\n" +
            "                \"departureTerminal\": \"Jebel Ali CT\",\n" +
            "                \"departureDate\": \"2019-08-23 11:00:00\",\n" +
            "                \"arrivalUnloc\": \"KEMBA\",\n" +
            "                \"arrivalTerminal\": \"Kenya Ports Authority\",\n" +
            "                \"arrivalDate\": \"2019-08-30 06:30:00\",\n" +
            "                \"transitDuration\": 6,\n" +
            "                \"transshipmentIndicator\": true\n" +
            "            }\n" +
            "        ]\n" +
            "    }\n" +
            "]";

    private static final String WECC_URI = "http://wecc.com";
    private static final String KEY_NAME = "wecc";
    private static final String WECC_REQUEST_DURATION_KEY = "duration";
    private static final String WECC_REQUEST_SCAC_KEY = "scac";
    @Mocked
    Client client;

    @Mocked
    ElasticSearchClient elasticSearchClient;

    WeccClient weccClient;

    @Before
    public void setUp() throws Exception {
        ExternalServiceDefinition externalServiceDefinition = new ExternalServiceDefinition();
        externalServiceDefinition.setMethod(HttpMethod.GET);
        externalServiceDefinition.setName(KEY_NAME);
        externalServiceDefinition.setRetry(1);
        externalServiceDefinition.setScacs(Arrays.asList(WECC));
        externalServiceDefinition.setUri(WECC_URI);
        weccClient = new WeccClient(externalServiceDefinition, client, elasticSearchClient);
    }

    @Test
    public void mapInputQueryParamsToCarrierRequestQueryParams() {
        Map<String, Object> userRequest = helper.buildSingleDefaultRequest();
        userRequest.put(SharedConstants.SCACS, WECC);
        MultivaluedMap<String, Object> weccRequest = weccClient.mapInputQueryParamsToCarrierRequestQueryParams(userRequest);

        assertEquals(TestHelper.DEFAULT_ORIGIN, weccRequest.getFirst(ORIGIN_PORT));
        assertEquals(TestHelper.DEFAULT_DESTINATION, weccRequest.getFirst(DESTINATION_PORT));
        assertEquals(WECC, weccRequest.getFirst(WECC_REQUEST_SCAC_KEY));
        assertEquals(TestHelper.DEFAULT_SEARCH_DATE, weccRequest.getFirst(SEARCH_DATE));
        assertEquals(TestHelper.DEFAULT_SEARCH_DATE_TYPE, weccRequest.getFirst(SEARCH_DATE_TYPE));
        assertEquals(TestHelper.DEFAULT_WEEKS_OUT, weccRequest.getFirst(WECC_REQUEST_DURATION_KEY));
    }

    @Test
    public void mapValidCarrierResponseToSchedules() throws IOException {
        List<WeccSchedule> weccResponse = mapper.readValue(weccResponseString, new TypeReference<List<WeccSchedule>>(){});

        List<InttraSchedule> schedules = weccClient.mapCarrierResponseToSchedules(weccResponse);
        InttraSchedule schedule = schedules.get(0);
        assertEquals(WECC, schedule.getScac());
        assertEquals("NWC to KAP service SB", schedule.getServiceName());
        assertEquals("MSC Emma", schedule.getVesselName());
        assertEquals("IS929", schedule.getVoyageNumber());
        assertEquals("9463047", schedule.getImoNumber());
        assertEquals("NLRTM", schedule.getOriginUnloc());
        assertEquals("ECT-DDN", schedule.getOriginTerminal());
        assertEquals("2019-07-27 00:00:00", schedule.getOriginDepartureDate().format(dateTimeFormatter));
        assertEquals("KEMBA", schedule.getDestinationUnloc());
        assertEquals("Kenya Ports Authority", schedule.getDestinationTerminal());
        assertEquals("2019-08-30 06:30:00", schedule.getDestinationArrivalDate().format(dateTimeFormatter));
        assertEquals("2019-07-24 00:00:00", schedule.getTerminalCutoff().format(dateTimeFormatter));
        // Ignore carrier value. Duration will be calculated during Enrichment
        assertNull(schedule.getTotalDuration());
        assertEquals("transshipment", schedule.getScheduleType());

        InttraLeg leg1 = schedule.getLegs().get(0);
        assertEquals(Integer.valueOf(1), leg1.getSequence());
        assertEquals("NWC to KAP service SB", leg1.getServiceName());
        assertEquals(LINER, leg1.getTransportType());
        assertEquals("MSC Emma", leg1.getTransportName());
        assertEquals("IS929", leg1.getConveyanceNumber());
        assertEquals("9463047", leg1.getTransportID());
        assertEquals("NLRTM", leg1.getDepartureUnloc());
        assertEquals("ECT-DDN", leg1.getDepartureTerminal());
        assertEquals("2019-07-27 00:00:00", leg1.getDepartureDate().format(dateTimeFormatter));
        assertEquals("SAKAC", leg1.getArrivalUnloc());
        assertEquals("King Abdullah Port", leg1.getArrivalTerminal());
        assertEquals("2019-08-07 12:00:00", leg1.getArrivalDate().format(dateTimeFormatter));
        // Ignore carrier value. Duration will be calculated during Enrichment
        assertNull(leg1.getTransitDuration());
        assertFalse(leg1.getTransshipmentIndicator());

        InttraLeg leg2 = schedule.getLegs().get(1);
        assertEquals(Integer.valueOf(2), leg2.getSequence());
        assertEquals("Barcelona to Middle East service", leg2.getServiceName());
        assertEquals(LINER, leg2.getTransportType());
        assertEquals("MSC Esthi", leg2.getTransportName());
        assertEquals("IU927R", leg2.getConveyanceNumber());
        assertEquals("9304411", leg2.getTransportID());
        assertEquals("SAKAC", leg2.getDepartureUnloc());
        assertEquals("King Abdullah Port", leg2.getDepartureTerminal());
        assertEquals("2019-08-09 22:00:00", leg2.getDepartureDate().format(dateTimeFormatter));
        assertEquals("AEJEA", leg2.getArrivalUnloc());
        assertEquals("Jebel Ali CT", leg2.getArrivalTerminal());
        assertEquals("2019-08-16 20:30:00", leg2.getArrivalDate().format(dateTimeFormatter));
        // Ignore carrier value. Duration will be calculated during Enrichment
        assertNull(leg2.getTransitDuration());
        assertTrue(leg2.getTransshipmentIndicator());

        InttraLeg leg3 = schedule.getLegs().get(2);
        assertEquals(Integer.valueOf(3), leg3.getSequence());
        assertEquals("Gulf to East Africa", leg3.getServiceName());
        assertEquals(LINER, leg3.getTransportType());
        assertEquals("MSC Cheryl 3", leg3.getTransportName());
        assertEquals("OM933A", leg3.getConveyanceNumber());
        assertEquals("9194866", leg3.getTransportID());
        assertEquals("AEJEA", leg3.getDepartureUnloc());
        assertEquals("Jebel Ali CT", leg3.getDepartureTerminal());
        assertEquals("2019-08-23 11:00:00", leg3.getDepartureDate().format(dateTimeFormatter));
        assertEquals("KEMBA", leg3.getArrivalUnloc());
        assertEquals("Kenya Ports Authority", leg3.getArrivalTerminal());
        assertEquals("2019-08-30 06:30:00", leg3.getArrivalDate().format(dateTimeFormatter));
        // Ignore carrier value. Duration will be calculated during Enrichment
        assertNull(leg3.getTransitDuration());
        assertTrue(leg3.getTransshipmentIndicator());
    }

    @Test
    public void mapNoLegsCarrierResponseToSchedules() throws IOException {
        List<WeccSchedule> weccResponse = mapper.readValue(weccResponseString, new TypeReference<List<WeccSchedule>>(){});
        weccResponse.get(0).setLegs(null);

        List<InttraSchedule> schedules = weccClient.mapCarrierResponseToSchedules(weccResponse);
        InttraSchedule schedule = schedules.get(0);
        assertEquals(WECC, schedule.getScac());
        assertEquals("NWC to KAP service SB", schedule.getServiceName());
        assertEquals("MSC Emma", schedule.getVesselName());
        assertEquals("IS929", schedule.getVoyageNumber());
        assertEquals("9463047", schedule.getImoNumber());
        assertEquals("NLRTM", schedule.getOriginUnloc());
        assertEquals("ECT-DDN", schedule.getOriginTerminal());
        assertEquals("2019-07-27 00:00:00", schedule.getOriginDepartureDate().format(dateTimeFormatter));
        assertEquals("KEMBA", schedule.getDestinationUnloc());
        assertEquals("Kenya Ports Authority", schedule.getDestinationTerminal());
        assertEquals("2019-08-30 06:30:00", schedule.getDestinationArrivalDate().format(dateTimeFormatter));
        assertEquals("2019-07-24 00:00:00", schedule.getTerminalCutoff().format(dateTimeFormatter));
        // Ignore carrier value. Duration will be calculated during Enrichment
        assertNull(schedule.getTotalDuration());
        assertEquals("direct", schedule.getScheduleType());
        assertNull(schedule.getLegs());

    }
}