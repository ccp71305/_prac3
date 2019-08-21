package com.inttra.mercury.oceanschedules.client.external.elasticsearch;

import com.inttra.mercury.TestHelper;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.model.ElasticSearchLeg;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.model.ElasticSearchSchedule;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierData;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.service.CarrierService;
import io.searchbox.client.JestClient;
import io.searchbox.core.Search;
import io.searchbox.core.SearchResult;
import mockit.Expectations;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static com.inttra.mercury.TestHelper.CMDU;
import static com.inttra.mercury.TestHelper.CMDU_ID;
import static com.inttra.mercury.TestHelper.DEFAULT_DESTINATION;
import static com.inttra.mercury.TestHelper.DEFAULT_ORIGIN;
import static com.inttra.mercury.TestHelper.DEHAM;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.TRANSSHIPMENT;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.UNSPECIFIED;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(JMockit.class)
public class ElasticSearchClientTest {
    private DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private ElasticSearchClient elasticSearchClient;
    private String LLOYDS1 = "9123456";
    private String SERVICE1 = "Srv-1";
    private String VESSEL1 = "Vsl-1";
    private String VOYAGE1 = "Voy-1";
    private String DATE1 = "2019-07-01 00:00:00.0";
    private String DATE2 = "2019-07-15 00:00:00.0";
    private String DATE3 = "2019-08-01 00:00:00.0";
    private String SERVICE2 = "Srv-2";
    private String VESSEL2 = "Vsl-2";
    private String VOYAGE2 = "Voy-2";

    private String LLOYDS2 = "9098764";

    @Mocked
    JestClient jestClient;

    @Mocked
    CarrierService carrierService;

    TestHelper helper = new TestHelper();
    OceanSchedulesConfig config = helper.createConfig();

    @Before
    public void setUp() throws Exception {
        elasticSearchClient = new ElasticSearchClient(jestClient, config, carrierService);
    }

    @Test
    public void getSchedules(@Mocked SearchResult searchResult) {
        CarrierData cmduCarrier = helper.createCarrierData(CMDU_ID, CMDU);
        List<ElasticSearchSchedule> esSchedules = createEsSchedules(false);
        new Expectations() {{
            carrierService.getCarrierByScacCode(anyString); result = cmduCarrier;
            searchResult.isSucceeded(); result = true;
            searchResult.getSourceAsObjectList(ElasticSearchSchedule.class, false); result = esSchedules;
            carrierService.getCarrierByCarrierId(CMDU_ID); result = cmduCarrier;
        }};

        Map<String, Object> request = helper.buildMultiDefaultRequest();
        List<InttraSchedule> schedules = elasticSearchClient.getSchedules(request);
        assertEquals(1, schedules.size());
        assertEquals(CMDU, schedules.get(0).getScac());
        assertEquals(CMDU, schedules.get(0).getCarrierName());
        assertEquals(SERVICE1, schedules.get(0).getServiceName());
        assertEquals(VESSEL1, schedules.get(0).getVesselName());
        assertEquals(VOYAGE1, schedules.get(0).getVoyageNumber());
        assertEquals(LLOYDS1, schedules.get(0).getImoNumber());
        assertEquals(LLOYDS1, schedules.get(0).getImoNumber());
        assertEquals(DEFAULT_ORIGIN, schedules.get(0).getOriginUnloc());
        assertEquals(DEFAULT_DESTINATION, schedules.get(0).getDestinationUnloc());
        assertEquals(DATE1.substring(0,10), schedules.get(0).getOriginDepartureDate().format(df));
        assertEquals(DATE3.substring(0,10), schedules.get(0).getDestinationArrivalDate().format(df));
        assertNull(schedules.get(0).getTotalDuration());
        assertEquals(UNSPECIFIED, schedules.get(0).getScheduleType());
    }

    @Test
    public void getSchedulesForExternalApiFailure(@Mocked SearchResult searchResult) {
        CarrierData cmduCarrier = helper.createCarrierData(CMDU_ID, CMDU);
        List<ElasticSearchSchedule> esSchedules = createEsSchedules(true);
        new Expectations() {{
            carrierService.getCarrierByScacCode(anyString); result = cmduCarrier;
            searchResult.isSucceeded(); result = true;
            searchResult.getSourceAsObjectList(ElasticSearchSchedule.class, false); result = esSchedules;
            carrierService.getCarrierByCarrierId(CMDU_ID); result = cmduCarrier;
        }};

        Map<String, Object> request = helper.buildSingleDefaultRequest();
        List<InttraSchedule> schedules = elasticSearchClient.getSchedulesForExternalApiFailure(request);
        assertEquals(1, schedules.size());
        assertEquals(CMDU, schedules.get(0).getScac());
        assertEquals(CMDU, schedules.get(0).getCarrierName());
        assertEquals(SERVICE1, schedules.get(0).getServiceName());
        assertEquals(VESSEL1, schedules.get(0).getVesselName());
        assertEquals(VOYAGE1, schedules.get(0).getVoyageNumber());
        assertEquals(LLOYDS1, schedules.get(0).getImoNumber());
        assertEquals(LLOYDS1, schedules.get(0).getImoNumber());
        assertEquals(DEFAULT_ORIGIN, schedules.get(0).getOriginUnloc());
        assertEquals(DEFAULT_DESTINATION, schedules.get(0).getDestinationUnloc());
        assertEquals(DATE1.substring(0,10), schedules.get(0).getOriginDepartureDate().format(df));
        assertEquals(DATE3.substring(0,10), schedules.get(0).getDestinationArrivalDate().format(df));
        assertEquals(2, schedules.get(0).getLegs().size());
        // Ignore carrier value. Duration will be calculated during Enrichment
        assertNull(schedules.get(0).getTotalDuration());
        assertEquals(TRANSSHIPMENT, schedules.get(0).getScheduleType());

        assertEquals(1L, (long)schedules.get(0).getLegs().get(0).getSequence());
        assertEquals(LLOYDS1, schedules.get(0).getLegs().get(0).getTransportID());
        assertEquals(SERVICE1, schedules.get(0).getLegs().get(0).getServiceName());
        assertNull(schedules.get(0).getLegs().get(0).getTransportType());
        assertEquals(VOYAGE1, schedules.get(0).getLegs().get(0).getConveyanceNumber());
        assertEquals(DEFAULT_ORIGIN, schedules.get(0).getLegs().get(0).getDepartureUnloc());
        assertEquals(DATE1.substring(0,10), schedules.get(0).getLegs().get(0).getDepartureDate().format(df));
        assertEquals(DEHAM, schedules.get(0).getLegs().get(0).getArrivalUnloc());
        assertEquals(DATE2.substring(0,10), schedules.get(0).getLegs().get(0).getArrivalDate().format(df));
        assertFalse(schedules.get(0).getLegs().get(0).getTransshipmentIndicator());
        // Ignore carrier value. Duration will be calculated during Enrichment
        assertNull(schedules.get(0).getLegs().get(0).getTransitDuration());

        assertEquals(2L, (long)schedules.get(0).getLegs().get(1).getSequence());
        assertEquals(LLOYDS2, schedules.get(0).getLegs().get(1).getTransportID());
        assertEquals(SERVICE2, schedules.get(0).getLegs().get(1).getServiceName());
        assertNull(schedules.get(0).getLegs().get(1).getTransportType());
        assertEquals(VOYAGE2, schedules.get(0).getLegs().get(1).getConveyanceNumber());
        assertEquals(DEHAM, schedules.get(0).getLegs().get(1).getDepartureUnloc());
        assertEquals(DATE2.substring(0,10), schedules.get(0).getLegs().get(1).getDepartureDate().format(df));
        assertEquals(DEFAULT_DESTINATION, schedules.get(0).getLegs().get(1).getArrivalUnloc());
        assertEquals(DATE3.substring(0,10), schedules.get(0).getLegs().get(1).getArrivalDate().format(df));
        assertTrue(schedules.get(0).getLegs().get(1).getTransshipmentIndicator());
        // Ignore carrier value. Duration will be calculated during Enrichment
        assertNull(schedules.get(0).getLegs().get(1).getTransitDuration());
    }

    @Test
    public void exceptionESRequest(@Mocked SearchResult searchResult) throws IOException {
        CarrierData cmduCarrier = helper.createCarrierData(CMDU_ID, CMDU);
        new Expectations() {{
            carrierService.getCarrierByScacCode(anyString); result = cmduCarrier;
            jestClient.execute((Search)any); result = new IOException("Mocked failure");
        }};

        Map<String, Object> request = helper.buildMultiDefaultRequest();
        List<InttraSchedule> schedules = elasticSearchClient.getSchedules(request);
        assertEquals(0, schedules.size());
    }

    @Test
    public void failedESRequest(@Mocked SearchResult searchResult) throws IOException {
        CarrierData cmduCarrier = helper.createCarrierData(CMDU_ID, CMDU);
        new Expectations() {{
            carrierService.getCarrierByScacCode(anyString); result = cmduCarrier;
            searchResult.isSucceeded(); result = false;
        }};

        Map<String, Object> request = helper.buildMultiDefaultRequest();
        List<InttraSchedule> schedules = elasticSearchClient.getSchedules(request);
        assertEquals(0, schedules.size());
    }

    private List<ElasticSearchSchedule> createEsSchedules(boolean includeLegs) {
        ElasticSearchSchedule elasticSearchSchedule = new ElasticSearchSchedule();
        elasticSearchSchedule.setCarrierId(CMDU_ID);
        elasticSearchSchedule.setDestinationArrivalDate(DATE3);
        elasticSearchSchedule.setDestinationArrivalDateActualFlag(false);
        elasticSearchSchedule.setDestinationUncode(DEFAULT_DESTINATION);
        elasticSearchSchedule.setLloydsNumber(LLOYDS1);
        elasticSearchSchedule.setLoadDepartureDate(DATE1);
        elasticSearchSchedule.setLoadDepartureDateActualFlag(false);
        elasticSearchSchedule.setLoadUncode(DEFAULT_ORIGIN);
        elasticSearchSchedule.setScheduleId("1");
        elasticSearchSchedule.setServiceName(SERVICE1);
        elasticSearchSchedule.setVesselName(VESSEL1);
        elasticSearchSchedule.setVoyageNumber(VOYAGE1);
        if (includeLegs) {
            elasticSearchSchedule.setLegs(createlegs());
        }
        return Arrays.asList(elasticSearchSchedule);
    }

    private List<ElasticSearchLeg> createlegs() {
        ElasticSearchLeg leg1 = new ElasticSearchLeg();
        leg1.setCarrierId(CMDU_ID);
        leg1.setDestinationArrivalDate(DATE2);
        leg1.setDestinationUncode(DEHAM);
        leg1.setLloydsNumber(LLOYDS1);
        leg1.setLoadDepartureDate(DATE1);
        leg1.setLoadUncode(DEFAULT_ORIGIN);
        leg1.setScheduleId("1");
        leg1.setSequence(1);
        leg1.setServiceName(SERVICE1);
        leg1.setVesselName(VESSEL1);
        leg1.setVoyageNumber(VOYAGE1);

        ElasticSearchLeg leg2 = new ElasticSearchLeg();
        leg2.setCarrierId(CMDU_ID);
        leg2.setDestinationArrivalDate(DATE3);
        leg2.setDestinationUncode(DEFAULT_DESTINATION);
        leg2.setLloydsNumber(LLOYDS2);
        leg2.setLoadDepartureDate(DATE2);
        leg2.setLoadUncode(DEHAM);
        leg2.setScheduleId("1");
        leg2.setSequence(2);
        leg2.setServiceName(SERVICE2);
        leg2.setVesselName(VESSEL2);
        leg2.setVoyageNumber(VOYAGE2);

        return Arrays.asList(leg1, leg2);
    }

}