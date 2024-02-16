package com.inttra.mercury.oceanschedules.client.external.marfret;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.TestHelper;
import com.inttra.mercury.oceanschedules.client.external.elasticsearch.ElasticSearchClient;
import com.inttra.mercury.oceanschedules.client.external.marfret.model.MarfretSchedule;
import com.inttra.mercury.oceanschedules.config.ExternalServiceDefinition;
import com.inttra.mercury.oceanschedules.model.InttraLeg;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.util.SharedConstants;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import jakarta.ws.rs.HttpMethod;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.core.MultivaluedMap;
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
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SEARCH_DATE;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.SEARCH_DATE_TYPE;
import static com.inttra.mercury.oceanschedules.util.SharedConstants.WEEKS_OUT;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class MarfretClientTest {
    private static final String mfResponseString = "[{\"scac\":\"MFUS\",\"carrierName\":\"Compagnie Maritime Marfret\",\"serviceName\":\"FFA 03\",\"vesselName\":\"MAGISTER\",\"voyageNumber\":\"2396106G\",\"imoNumber\":\"0\",\"originUnloc\":\"FRURO\",\"originTerminal\":\"SOMAP - HANGAR 158\",\"originDepartureDate\":\"2023-02-07 21:00:00\",\"destinationUnloc\":\"PFPPT\",\"destinationTerminal\":\"MOTU UTA\",\"destinationArrivalDate\":\"2023-03-17 06:30:00\",\"transitDuration\":37,\"legs\":[{\"sequence\":1,\"serviceName\":\"FFA 03\",\"transportType\":\"Ocean Vessel\",\"transportName\":\"MAGISTER\",\"conveyanceNumber\":\"2396106G\",\"transportID\":\"0\",\"departureUnloc\":\"FRURO\",\"departureTerminal\":\"SOMAP - HANGAR 158\",\"departureDate\":\"2023-02-07 21:00:00\",\"arrivalUnloc\":\"FRLEH\",\"arrivalTerminal\":\"Quai des Amériques\",\"arrivalDate\":\"2023-02-08 01:00:00\",\"transitDuration\":0,\"transshipmentIndicator\":true},{\"sequence\":2,\"serviceName\":\"NASP SB W\",\"transportType\":\"Ocean Vessel\",\"transportName\":\"SEATRADE GREEN\",\"conveyanceNumber\":\"2319119S\",\"transportID\":\"9810915\",\"departureUnloc\":\"FRLEH\",\"departureTerminal\":\"Terminal de France\",\"departureDate\":\"2023-02-13 00:10:00\",\"arrivalUnloc\":\"PFPPT\",\"arrivalTerminal\":\"MOTU UTA\",\"arrivalDate\":\"2023-03-17 06:30:00\",\"transitDuration\":32,\"transshipmentIndicator\":false}]},{\"scac\":\"MFUS\",\"carrierName\":\"Compagnie Maritime Marfret\",\"serviceName\":\"FFA 03\",\"vesselName\":\"MAGISTER\",\"voyageNumber\":\"2396107G\",\"imoNumber\":\"0\",\"originUnloc\":\"FRURO\",\"originTerminal\":\"SOMAP - HANGAR 158\",\"originDepartureDate\":\"2023-02-14 21:01:00\",\"destinationUnloc\":\"PFPPT\",\"destinationTerminal\":\"MOTU UTA\",\"destinationArrivalDate\":\"2023-03-30 06:30:00\",\"transitDuration\":43,\"legs\":[{\"sequence\":1,\"serviceName\":\"FFA 03\",\"transportType\":\"Ocean Vessel\",\"transportName\":\"MAGISTER\",\"conveyanceNumber\":\"2396107G\",\"transportID\":\"0\",\"departureUnloc\":\"FRURO\",\"departureTerminal\":\"SOMAP - HANGAR 158\",\"departureDate\":\"2023-02-14 21:01:00\",\"arrivalUnloc\":\"FRLEH\",\"arrivalTerminal\":\"Quai des Amériques\",\"arrivalDate\":\"2023-02-15 01:02:00\",\"transitDuration\":0,\"transshipmentIndicator\":true},{\"sequence\":2,\"serviceName\":\"NASP SB W\",\"transportType\":\"Ocean Vessel\",\"transportName\":\"MATHILDE SCHULTE\",\"conveyanceNumber\":\"2319120S\",\"transportID\":\"9676709\",\"departureUnloc\":\"FRLEH\",\"departureTerminal\":\"Terminal de France\",\"departureDate\":\"2023-02-24 21:18:00\",\"arrivalUnloc\":\"PFPPT\",\"arrivalTerminal\":\"MOTU UTA\",\"arrivalDate\":\"2023-03-30 06:30:00\",\"transitDuration\":33,\"transshipmentIndicator\":false}]},{\"scac\":\"MFUS\",\"carrierName\":\"Compagnie Maritime Marfret\",\"serviceName\":\"FFA 03\",\"vesselName\":\"LYDIA\",\"voyageNumber\":\"2396108G\",\"imoNumber\":\"9125657\",\"originUnloc\":\"FRURO\",\"originTerminal\":\"SOMAP - HANGAR 158\",\"originDepartureDate\":\"2023-02-21 21:00:00\",\"destinationUnloc\":\"PFPPT\",\"destinationTerminal\":\"MOTU UTA\",\"destinationArrivalDate\":\"2023-03-30 06:30:00\",\"transitDuration\":36,\"legs\":[{\"sequence\":1,\"serviceName\":\"FFA 03\",\"transportType\":\"Ocean Vessel\",\"transportName\":\"LYDIA\",\"conveyanceNumber\":\"2396108G\",\"transportID\":\"9125657\",\"departureUnloc\":\"FRURO\",\"departureTerminal\":\"SOMAP - HANGAR 158\",\"departureDate\":\"2023-02-21 21:00:00\",\"arrivalUnloc\":\"FRLEH\",\"arrivalTerminal\":\"Quai des Amériques\",\"arrivalDate\":\"2023-02-22 01:00:00\",\"transitDuration\":0,\"transshipmentIndicator\":true},{\"sequence\":2,\"serviceName\":\"NASP SB W\",\"transportType\":\"Ocean Vessel\",\"transportName\":\"MATHILDE SCHULTE\",\"conveyanceNumber\":\"2319120S\",\"transportID\":\"9676709\",\"departureUnloc\":\"FRLEH\",\"departureTerminal\":\"Terminal de France\",\"departureDate\":\"2023-02-24 21:18:00\",\"arrivalUnloc\":\"PFPPT\",\"arrivalTerminal\":\"MOTU UTA\",\"arrivalDate\":\"2023-03-30 06:30:00\",\"transitDuration\":33,\"transshipmentIndicator\":false}]},{\"scac\":\"MFUS\",\"carrierName\":\"Compagnie Maritime Marfret\",\"serviceName\":\"FFA 03\",\"vesselName\":\"LYDIA\",\"voyageNumber\":\"2396109G\",\"imoNumber\":\"9125657\",\"originUnloc\":\"FRURO\",\"originTerminal\":\"SOMAP - HANGAR 158\",\"originDepartureDate\":\"2023-02-28 21:00:00\",\"destinationUnloc\":\"PFPPT\",\"destinationTerminal\":\"MOTU UTA\",\"destinationArrivalDate\":\"2023-04-10 06:38:00\",\"transitDuration\":40,\"legs\":[{\"sequence\":1,\"serviceName\":\"FFA 03\",\"transportType\":\"Ocean Vessel\",\"transportName\":\"LYDIA\",\"conveyanceNumber\":\"2396109G\",\"transportID\":\"9125657\",\"departureUnloc\":\"FRURO\",\"departureTerminal\":\"SOMAP - HANGAR 158\",\"departureDate\":\"2023-02-28 21:00:00\",\"arrivalUnloc\":\"FRLEH\",\"arrivalTerminal\":\"Quai des Amériques\",\"arrivalDate\":\"2023-03-01 01:00:00\",\"transitDuration\":0,\"transshipmentIndicator\":true},{\"sequence\":2,\"serviceName\":\"NASP SB W\",\"transportType\":\"Ocean Vessel\",\"transportName\":\"SEATRADE BLUE\",\"conveyanceNumber\":\"2319122S\",\"transportID\":\"9756107\",\"departureUnloc\":\"FRLEH\",\"departureTerminal\":\"Terminal de France\",\"departureDate\":\"2023-03-04 22:06:00\",\"arrivalUnloc\":\"PFPPT\",\"arrivalTerminal\":\"MOTU UTA\",\"arrivalDate\":\"2023-04-10 06:38:00\",\"transitDuration\":36,\"transshipmentIndicator\":false}]},{\"scac\":\"MFUS\",\"carrierName\":\"Compagnie Maritime Marfret\",\"serviceName\":\"FFA 02\",\"vesselName\":\"MAGISTER\",\"voyageNumber\":\"2396106A\",\"imoNumber\":\"0\",\"originUnloc\":\"FRURO\",\"originTerminal\":\"SOMAP - HANGAR 158\",\"originDepartureDate\":\"2023-02-08 00:00:00\",\"destinationUnloc\":\"PFPPT\",\"destinationTerminal\":\"MOTU UTA\",\"destinationArrivalDate\":\"2023-03-17 06:30:00\",\"transitDuration\":37,\"legs\":[{\"sequence\":1,\"serviceName\":\"FFA 02\",\"transportType\":\"Ocean Vessel\",\"transportName\":\"MAGISTER\",\"conveyanceNumber\":\"2396106A\",\"transportID\":\"0\",\"departureUnloc\":\"FRURO\",\"departureTerminal\":\"SOMAP - HANGAR 158\",\"departureDate\":\"2023-02-08 00:00:00\",\"arrivalUnloc\":\"FRLEH\",\"arrivalTerminal\":\"Quai des Amériques\",\"arrivalDate\":\"2023-02-08 06:00:00\",\"transitDuration\":0,\"transshipmentIndicator\":true},{\"sequence\":2,\"serviceName\":\"NASP SB W\",\"transportType\":\"Ocean Vessel\",\"transportName\":\"SEATRADE GREEN\",\"conveyanceNumber\":\"2319119S\",\"transportID\":\"9810915\",\"departureUnloc\":\"FRLEH\",\"departureTerminal\":\"Terminal de France\",\"departureDate\":\"2023-02-13 00:10:00\",\"arrivalUnloc\":\"PFPPT\",\"arrivalTerminal\":\"MOTU UTA\",\"arrivalDate\":\"2023-03-17 06:30:00\",\"transitDuration\":32,\"transshipmentIndicator\":false}]},{\"scac\":\"MFUS\",\"carrierName\":\"Compagnie Maritime Marfret\",\"serviceName\":\"FFA 02\",\"vesselName\":\"MAGISTER\",\"voyageNumber\":\"2396107A\",\"imoNumber\":\"0\",\"originUnloc\":\"FRURO\",\"originTerminal\":\"SOMAP - HANGAR 158\",\"originDepartureDate\":\"2023-02-15 00:00:00\",\"destinationUnloc\":\"PFPPT\",\"destinationTerminal\":\"MOTU UTA\",\"destinationArrivalDate\":\"2023-03-30 06:30:00\",\"transitDuration\":43,\"legs\":[{\"sequence\":1,\"serviceName\":\"FFA 02\",\"transportType\":\"Ocean Vessel\",\"transportName\":\"MAGISTER\",\"conveyanceNumber\":\"2396107A\",\"transportID\":\"0\",\"departureUnloc\":\"FRURO\",\"departureTerminal\":\"SOMAP - HANGAR 158\",\"departureDate\":\"2023-02-15 00:00:00\",\"arrivalUnloc\":\"FRLEH\",\"arrivalTerminal\":\"Quai des Amériques\",\"arrivalDate\":\"2023-02-15 06:00:00\",\"transitDuration\":0,\"transshipmentIndicator\":true},{\"sequence\":2,\"serviceName\":\"NASP SB W\",\"transportType\":\"Ocean Vessel\",\"transportName\":\"MATHILDE SCHULTE\",\"conveyanceNumber\":\"2319120S\",\"transportID\":\"9676709\",\"departureUnloc\":\"FRLEH\",\"departureTerminal\":\"Terminal de France\",\"departureDate\":\"2023-02-24 21:18:00\",\"arrivalUnloc\":\"PFPPT\",\"arrivalTerminal\":\"MOTU UTA\",\"arrivalDate\":\"2023-03-30 06:30:00\",\"transitDuration\":33,\"transshipmentIndicator\":false}]},{\"scac\":\"MFUS\",\"carrierName\":\"Compagnie Maritime Marfret\",\"serviceName\":\"FFA 02\",\"vesselName\":\"LYDIA\",\"voyageNumber\":\"2396108A\",\"imoNumber\":\"9125657\",\"originUnloc\":\"FRURO\",\"originTerminal\":\"SOMAP - HANGAR 158\",\"originDepartureDate\":\"2023-02-22 00:00:00\",\"destinationUnloc\":\"PFPPT\",\"destinationTerminal\":\"MOTU UTA\",\"destinationArrivalDate\":\"2023-03-30 06:30:00\",\"transitDuration\":36,\"legs\":[{\"sequence\":1,\"serviceName\":\"FFA 02\",\"transportType\":\"Ocean Vessel\",\"transportName\":\"LYDIA\",\"conveyanceNumber\":\"2396108A\",\"transportID\":\"9125657\",\"departureUnloc\":\"FRURO\",\"departureTerminal\":\"SOMAP - HANGAR 158\",\"departureDate\":\"2023-02-22 00:00:00\",\"arrivalUnloc\":\"FRLEH\",\"arrivalTerminal\":\"Quai des Amériques\",\"arrivalDate\":\"2023-02-22 06:00:00\",\"transitDuration\":0,\"transshipmentIndicator\":true},{\"sequence\":2,\"serviceName\":\"NASP SB W\",\"transportType\":\"Ocean Vessel\",\"transportName\":\"MATHILDE SCHULTE\",\"conveyanceNumber\":\"2319120S\",\"transportID\":\"9676709\",\"departureUnloc\":\"FRLEH\",\"departureTerminal\":\"Terminal de France\",\"departureDate\":\"2023-02-24 21:18:00\",\"arrivalUnloc\":\"PFPPT\",\"arrivalTerminal\":\"MOTU UTA\",\"arrivalDate\":\"2023-03-30 06:30:00\",\"transitDuration\":33,\"transshipmentIndicator\":false}]},{\"scac\":\"MFUS\",\"carrierName\":\"Compagnie Maritime Marfret\",\"serviceName\":\"FFA 02\",\"vesselName\":\"LYDIA\",\"voyageNumber\":\"2396109A\",\"imoNumber\":\"9125657\",\"originUnloc\":\"FRURO\",\"originTerminal\":\"SOMAP - HANGAR 158\",\"originDepartureDate\":\"2023-03-01 00:00:00\",\"destinationUnloc\":\"PFPPT\",\"destinationTerminal\":\"MOTU UTA\",\"destinationArrivalDate\":\"2023-04-10 06:38:00\",\"transitDuration\":40,\"legs\":[{\"sequence\":1,\"serviceName\":\"FFA 02\",\"transportType\":\"Ocean Vessel\",\"transportName\":\"LYDIA\",\"conveyanceNumber\":\"2396109A\",\"transportID\":\"9125657\",\"departureUnloc\":\"FRURO\",\"departureTerminal\":\"SOMAP - HANGAR 158\",\"departureDate\":\"2023-03-01 00:00:00\",\"arrivalUnloc\":\"FRLEH\",\"arrivalTerminal\":\"Quai des Amériques\",\"arrivalDate\":\"2023-03-01 06:00:00\",\"transitDuration\":0,\"transshipmentIndicator\":true},{\"sequence\":2,\"serviceName\":\"NASP SB W\",\"transportType\":\"Ocean Vessel\",\"transportName\":\"SEATRADE BLUE\",\"conveyanceNumber\":\"2319122S\",\"transportID\":\"9756107\",\"departureUnloc\":\"FRLEH\",\"departureTerminal\":\"Terminal de France\",\"departureDate\":\"2023-03-04 22:06:00\",\"arrivalUnloc\":\"PFPPT\",\"arrivalTerminal\":\"MOTU UTA\",\"arrivalDate\":\"2023-04-10 06:38:00\",\"transitDuration\":36,\"transshipmentIndicator\":false}]}]";

    private static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final TestHelper helper = new TestHelper();
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final String MF_URI = "http://mf.com";
    private static final String KEY_NAME = "marfret";
    private static final String MFUS_SCAC_KEY = "scac";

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
        mfClient = new MarfretClient(externalServiceDefinition, client, elasticSearchClient,null);
    }

    @Test
    public void mapInputQueryParamsToCarrierRequestQueryParams() {
        Map<String, Object> userRequest = helper.buildSingleDefaultRequest();
        userRequest.put(SharedConstants.SCACS, MFUS);
        MultivaluedMap<String, Object> mfRequest = mfClient.mapInputQueryParamsToCarrierRequestQueryParams(userRequest);

        assertEquals(TestHelper.DEFAULT_ORIGIN, mfRequest.getFirst(ORIGIN_PORT));
        assertEquals(TestHelper.DEFAULT_DESTINATION, mfRequest.getFirst(DESTINATION_PORT));
        assertEquals(MFUS, mfRequest.getFirst(MFUS_SCAC_KEY));
        assertEquals(TestHelper.DEFAULT_SEARCH_DATE, mfRequest.getFirst(SEARCH_DATE));
        //assertEquals(TestHelper.DEFAULT_SEARCH_DATE_TYPE, mfRequest.getFirst(SEARCH_DATE_TYPE));
        assertEquals(TestHelper.DEFAULT_WEEKS_OUT.toString(), mfRequest.getFirst(WEEKS_OUT));
    }


    @Test
    public void mapValidCarrierResponseToSchedules() throws IOException {
        List<MarfretSchedule> mfResponse = mapper.readValue(mfResponseString, new TypeReference<List<MarfretSchedule>>(){});
        List<InttraSchedule> schedules = mfClient.mapCarrierResponseToSchedules(mfResponse);

        InttraSchedule schedule = schedules.get(0);
        assertEquals(MFUS, schedule.getScac());
        assertEquals("FFA 03", schedule.getServiceName());
        assertEquals("FRURO", schedule.getOriginUnloc());
        assertEquals("SOMAP - HANGAR 158", schedule.getOriginTerminal());
        assertEquals("2023-02-07 21:00:00", schedule.getOriginDepartureDate().format(dateTimeFormatter));
        assertEquals("PFPPT", schedule.getDestinationUnloc());
        assertEquals("MOTU UTA", schedule.getDestinationTerminal());
        assertEquals("2023-03-17 06:30:00", schedule.getDestinationArrivalDate().format(dateTimeFormatter));
        assertEquals("MAGISTER", schedule.getVesselName());
        assertEquals("0", schedule.getImoNumber());
        assertEquals("2396106G", schedule.getVoyageNumber());
        // Ignore carrier value. Duration will be calculated during Enrichment
        assertNull(schedule.getTotalDuration());
        assertEquals("transshipment", schedule.getScheduleType());

        InttraLeg leg1 = schedule.getLegs().get(0);
        assertEquals(Integer.valueOf(1), leg1.getSequence());
        assertEquals("FFA 03", leg1.getServiceName());
        assertEquals(LINER, leg1.getTransportType());
        assertEquals("MAGISTER", leg1.getTransportName());
        assertEquals("2396106G", leg1.getConveyanceNumber());
        assertEquals("0", leg1.getTransportID());
        assertEquals("FRURO", leg1.getDepartureUnloc());
        assertEquals("SOMAP - HANGAR 158", leg1.getDepartureTerminal());
        assertEquals("2023-02-07 21:00:00", leg1.getDepartureDate().format(dateTimeFormatter));
        assertEquals("FRLEH", leg1.getArrivalUnloc());
        assertEquals("Quai des Amériques", leg1.getArrivalTerminal());
        assertEquals("2023-02-08 01:00:00", leg1.getArrivalDate().format(dateTimeFormatter));
        // Ignore carrier value. Duration will be calculated during Enrichment
        assertNull(leg1.getTransitDuration());
        assertFalse(leg1.getTransshipmentIndicator());

        InttraLeg leg2 = schedule.getLegs().get(1);
        assertEquals(Integer.valueOf(2), leg2.getSequence());
        assertEquals("NASP SB W", leg2.getServiceName());
        assertEquals(LINER, leg2.getTransportType());
        assertEquals("SEATRADE GREEN", leg2.getTransportName());
        assertEquals("2319119S", leg2.getConveyanceNumber());
        assertEquals("9810915", leg2.getTransportID());
        assertEquals("FRLEH", leg2.getDepartureUnloc());
        assertEquals("Terminal de France", leg2.getDepartureTerminal());
        assertEquals("2023-02-13 00:10:00", leg2.getDepartureDate().format(dateTimeFormatter));
        assertEquals("PFPPT", leg2.getArrivalUnloc());
        assertEquals("MOTU UTA", leg2.getArrivalTerminal());
        assertEquals("2023-03-17 06:30:00", leg2.getArrivalDate().format(dateTimeFormatter));
        // Ignore carrier value. Duration will be calculated during Enrichment
        assertNull(leg2.getTransitDuration());
        assertTrue(leg2.getTransshipmentIndicator());
    }

    @Test
    public void mapNullSchedulesCarrierResponseToSchedules() throws IOException {
        List<MarfretSchedule> mfResponse = mapper.readValue(mfResponseString, new TypeReference<List<MarfretSchedule>>(){});
        List<InttraSchedule> schedules = mfClient.mapCarrierResponseToSchedules(mfResponse);
        assertEquals(8L, schedules.size());
    }

    @Test
    public void mapEmptySchedulesCarrierResponseToSchedules() throws IOException {
        List<MarfretSchedule> mfResponse = mapper.readValue(mfResponseString, new TypeReference<List<MarfretSchedule>>(){});
        List<InttraSchedule> schedules = mfClient.mapCarrierResponseToSchedules(mfResponse);
        assertEquals(8L, schedules.size());
    }
}