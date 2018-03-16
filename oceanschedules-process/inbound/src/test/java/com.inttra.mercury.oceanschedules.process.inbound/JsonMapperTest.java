//package com.inttra.mercury.oceanschedules.process.inbound;
//
//import com.fasterxml.jackson.databind.DeserializationFeature;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.GeographyService;
//import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
//import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
//import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalScheduleWrapper;
//import com.inttra.mercury.oceanschedules.process.inbound.models.Port;
//import mockit.integration.junit4.JMockit;
//import org.junit.Assert;
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.Mockito;
//
//import java.io.IOException;
//import java.util.List;
//
//@RunWith(JMockit.class)
//public class JsonMapperTest {
//
//    protected final static ObjectMapper OBJECT_MAPPER = new ObjectMapper()
//            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
//            .configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true);
//
//    private EdifactCanonicalScheduleResolver edifactCanonicalScheduleResolver;
//
//    @Before
//    public void setUp() {
//        edifactCanonicalScheduleResolver = new EdifactCanonicalScheduleResolver(Mockito.mock(NetworkParticipantServiceImpl.class), Mockito.mock(GeographyService.class));
//    }
//
//    @Test
//    public void testGetCanonicalObjectSuccess() throws IOException {
//        System.out.println("testGetCanonicalObjectSuccess");
//        String responseString = "{\n" +
//                "\"schedule\": [{\n" +
//                "\"interchangeTimestamp\": \"1801110614\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateValue\": \"201801110612\"\n" +
//                "},\n" +
//                "\"documentTimestamp\": \"\",\n" +
//                "\"scacCode\": \"SUDU\",\n" +
//                "\"networkParticipantId\": \"1\",\n" +
//                "\"carrierId\": \"1\",\n" +
//                "\"conveyanceReferenceNumber\": \"AEGIA748E\",\n" +
//                "\"vesselOwner\": \"SUDU\",\n" +
//                "\"lloydsNumber\": \"9260902\",\n" +
//                "\"vesselName\": \"AEGIALI\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"748E\"\n" +
//                "}],\n" +
//                "\"voyageNumber\": \"\",\n" +
//                "\"alternateVoyageNumber\": \"\",\n" +
//                "\"serviceName\": \"MMGX\",\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"88\",\n" +
//                "\"unLocCode\": \"USSEA\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"SEATTLE WA US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"DENVER CO US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
//
//        JsonMapper jsonMapper = new JsonMapper(edifactCanonicalScheduleResolver);
//        List<CanonicalSchedule> canonicalScheduleList = jsonMapper.getCanonicalObject(responseString);
//        Assert.assertEquals("Expected Schedule Object to be returned", 1, canonicalScheduleList.size());
//    }
//
//    @Test
//    public void testGetCanonicalObjectInterchangeDateFailure() throws IOException {
//        System.out.println("testGetCanonicalObjectInterchangeDateFailure");
//        String responseString = "{\n" +
//                "\"schedule\": [{\n" +
//                "\"interchangeTimestamp\": \"\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateValue\": \"201801110612\"\n" +
//                "},\n" +
//                "\"documentTimestamp\": \"\",\n" +
//                "\"scacCode\": \"SUDU\",\n" +
//                "\"networkParticipantId\": \"1\",\n" +
//                "\"carrierId\": \"1\",\n" +
//                "\"conveyanceReferenceNumber\": \"AEGIA748E\",\n" +
//                "\"vesselOwner\": \"SUDU\",\n" +
//                "\"lloydsNumber\": \"9260902\",\n" +
//                "\"vesselName\": \"AEGIALI\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"748E\"\n" +
//                "}],\n" +
//                "\"voyageNumber\": \"\",\n" +
//                "\"alternateVoyageNumber\": \"\",\n" +
//                "\"serviceName\": \"MMGX\",\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"88\",\n" +
//                "\"unLocCode\": \"USSEA\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"SEATTLE WA US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"DENVER CO US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
//        JsonMapper jsonMapper = new JsonMapper(edifactCanonicalScheduleResolver);
//        List<CanonicalSchedule> canonicalScheduleList = jsonMapper.getCanonicalObject(responseString);
//        Assert.assertEquals("Expected Schedule Object to be Empty", 0, canonicalScheduleList.size());
//    }
//
//    @Test
//    public void testGetCanonicalObjectActionTypeFailure() throws IOException {
//        System.out.println("testGetCanonicalObjectActionTypeFailure");
//        String responseString = "{\n" +
//                "\"schedule\": [{\n" +
//                "\"interchangeTimestamp\": \"1801110614\",\n" +
//                "\"actionType\": \"\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateValue\": \"201801110612\"\n" +
//                "},\n" +
//                "\"documentTimestamp\": \"\",\n" +
//                "\"scacCode\": \"SUDU\",\n" +
//                "\"networkParticipantId\": \"1\",\n" +
//                "\"carrierId\": \"1\",\n" +
//                "\"conveyanceReferenceNumber\": \"AEGIA748E\",\n" +
//                "\"vesselOwner\": \"SUDU\",\n" +
//                "\"lloydsNumber\": \"9260902\",\n" +
//                "\"vesselName\": \"AEGIALI\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"748E\"\n" +
//                "}],\n" +
//                "\"voyageNumber\": \"\",\n" +
//                "\"alternateVoyageNumber\": \"\",\n" +
//                "\"serviceName\": \"MMGX\",\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"88\",\n" +
//                "\"unLocCode\": \"USSEA\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"SEATTLE WA US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"DENVER CO US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
//        JsonMapper jsonMapper = new JsonMapper(edifactCanonicalScheduleResolver);
//        List<CanonicalSchedule> canonicalScheduleList = jsonMapper.getCanonicalObject(responseString);
//        Assert.assertEquals("Expected Schedule Object to be Empty", 0, canonicalScheduleList.size());
//    }
//
//    @Test
//    public void testGetCanonicalObjectScacCodeFailure() throws IOException {
//        System.out.println("testGetCanonicalObjectScacCodeFailure");
//        String responseString = "{\n" +
//                "\"schedule\": [{\n" +
//                "\"interchangeTimestamp\": \"1801110614\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateValue\": \"201801110612\"\n" +
//                "},\n" +
//                "\"documentTimestamp\": \"\",\n" +
//                "\"scacCode\": \"\",\n" +
//                "\"networkParticipantId\": \"\",\n" +
//                "\"carrierId\": \"\",\n" +
//                "\"conveyanceReferenceNumber\": \"AEGIA748E\",\n" +
//                "\"vesselOwner\": \"SUDU\",\n" +
//                "\"lloydsNumber\": \"9260902\",\n" +
//                "\"vesselName\": \"AEGIALI\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"748E\"\n" +
//                "}],\n" +
//                "\"voyageNumber\": \"\",\n" +
//                "\"alternateVoyageNumber\": \"\",\n" +
//                "\"serviceName\": \"MMGX\",\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"88\",\n" +
//                "\"unLocCode\": \"USSEA\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"SEATTLE WA US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"DENVER CO US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
//        JsonMapper jsonMapper = new JsonMapper(edifactCanonicalScheduleResolver);
//        List<CanonicalSchedule> canonicalScheduleList = jsonMapper.getCanonicalObject(responseString);
//        Assert.assertEquals("Expected Schedule Object to be Empty", 0, canonicalScheduleList.size());
//    }
//
//    @Test
//    public void testGetCanonicalObjectConveyanceReferenceNummberFailure() throws IOException {
//        System.out.println("testGetCanonicalObjectConveyanceReferenceNummberFailure");
//        String responseString = "{\n" +
//                "\"schedule\": [{\n" +
//                "\"interchangeTimestamp\": \"1801110614\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateValue\": \"201801110612\"\n" +
//                "},\n" +
//                "\"documentTimestamp\": \"\",\n" +
//                "\"scacCode\": \"SUDU\",\n" +
//                "\"networkParticipantId\": \"1\",\n" +
//                "\"carrierId\": \"1\",\n" +
//                "\"conveyanceReferenceNumber\": \"\",\n" +
//                "\"vesselOwner\": \"SUDU\",\n" +
//                "\"lloydsNumber\": \"9260902\",\n" +
//                "\"vesselName\": \"AEGIALI\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"748E\"\n" +
//                "}],\n" +
//                "\"voyageNumber\": \"\",\n" +
//                "\"alternateVoyageNumber\": \"\",\n" +
//                "\"serviceName\": \"MMGX\",\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"88\",\n" +
//                "\"unLocCode\": \"USSEA\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"SEATTLE WA US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"DENVER CO US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
//        JsonMapper jsonMapper = new JsonMapper(edifactCanonicalScheduleResolver);
//        List<CanonicalSchedule> canonicalScheduleList = jsonMapper.getCanonicalObject(responseString);
//        Assert.assertEquals("Expected Schedule Object to be Empty", 0, canonicalScheduleList.size());
//    }
//
//    @Test
//    public void testGetCanonicalObjectVoyageNumberFailure() throws IOException {
//        System.out.println("testGetCanonicalObjectVoyageNumberFailure");
//        String responseString = "{\n" +
//                "\"schedule\": [{\n" +
//                "\"interchangeTimestamp\": \"1801110614\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateValue\": \"201801110612\"\n" +
//                "},\n" +
//                "\"documentTimestamp\": \"\",\n" +
//                "\"scacCode\": \"SUDU\",\n" +
//                "\"networkParticipantId\": \"1\",\n" +
//                "\"carrierId\": \"1\",\n" +
//                "\"conveyanceReferenceNumber\": \"AEGIA748E\",\n" +
//                "\"vesselOwner\": \"SUDU\",\n" +
//                "\"lloydsNumber\": \"9260902\",\n" +
//                "\"vesselName\": \"AEGIALI\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"\"\n" +
//                "}],\n" +
//                "\"voyageNumber\": \"\",\n" +
//                "\"alternateVoyageNumber\": \"\",\n" +
//                "\"serviceName\": \"MMGX\",\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"88\",\n" +
//                "\"unLocCode\": \"USSEA\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"SEATTLE WA US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"DENVER CO US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
//        JsonMapper jsonMapper = new JsonMapper(edifactCanonicalScheduleResolver);
//        List<CanonicalSchedule> canonicalScheduleList = jsonMapper.getCanonicalObject(responseString);
//        Assert.assertEquals("Expected Schedule Object to be Empty", 0, canonicalScheduleList.size());
//    }
//
//    @Test
//    public void testGetCanonicalObjectServiceNameFailure() throws IOException {
//        System.out.println("testGetCanonicalObjectServiceNameFailure");
//        String responseString = "{\n" +
//                "\"schedule\": [{\n" +
//                "\"interchangeTimestamp\": \"1801110614\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateValue\": \"201801110612\"\n" +
//                "},\n" +
//                "\"documentTimestamp\": \"\",\n" +
//                "\"scacCode\": \"SUDU\",\n" +
//                "\"networkParticipantId\": \"1\",\n" +
//                "\"carrierId\": \"1\",\n" +
//                "\"conveyanceReferenceNumber\": \"AEGIA748E\",\n" +
//                "\"vesselOwner\": \"SUDU\",\n" +
//                "\"lloydsNumber\": \"9260902\",\n" +
//                "\"vesselName\": \"AEGIALI\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"748E\"\n" +
//                "}],\n" +
//                "\"voyageNumber\": \"\",\n" +
//                "\"alternateVoyageNumber\": \"\",\n" +
//                "\"serviceName\": \"\",\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"88\",\n" +
//                "\"unLocCode\": \"USSEA\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"SEATTLE WA US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"DENVER CO US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
//        JsonMapper jsonMapper = new JsonMapper(edifactCanonicalScheduleResolver);
//        List<CanonicalSchedule> canonicalScheduleList = jsonMapper.getCanonicalObject(responseString);
//        Assert.assertEquals("Expected Schedule Object to be Empty", 0, canonicalScheduleList.size());
//    }
//
//    @Test
//    public void testGetCanonicalObjectOriginDeparturePortFailure() throws IOException {
//        System.out.println("testGetCanonicalObjectOriginDeparturePortFailure");
//        String responseString = "{\n" +
//                "\"schedule\": [{\n" +
//                "\"interchangeTimestamp\": \"1801110614\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateValue\": \"201801110612\"\n" +
//                "},\n" +
//                "\"documentTimestamp\": \"\",\n" +
//                "\"scacCode\": \"SUDU\",\n" +
//                "\"networkParticipantId\": \"1\",\n" +
//                "\"carrierId\": \"1\",\n" +
//                "\"conveyanceReferenceNumber\": \"AEGIA748E\",\n" +
//                "\"vesselOwner\": \"SUDU\",\n" +
//                "\"lloydsNumber\": \"9260902\",\n" +
//                "\"vesselName\": \"AEGIALI\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"748E\"\n" +
//                "}],\n" +
//                "\"voyageNumber\": \"\",\n" +
//                "\"alternateVoyageNumber\": \"\",\n" +
//                "\"serviceName\": \"MMGX\",\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"88\",\n" +
//                "\"unLocCode\": \"USSEA\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"SEATTLE WA US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"88\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"DENVER CO US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
//        JsonMapper jsonMapper = new JsonMapper(edifactCanonicalScheduleResolver);
//        List<CanonicalSchedule> canonicalScheduleList = jsonMapper.getCanonicalObject(responseString);
//        Assert.assertEquals("Expected Schedule Object to be Empty", 0, canonicalScheduleList.size());
//    }
//
//    @Test
//    public void testGetPortObjectSuccess() throws IOException {
//        System.out.println("testGetPortObjectSuccess");
//        String responseString = "{\n" +
//                "\"schedule\": [{\n" +
//                "\"interchangeTimestamp\": \"1801110614\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateValue\": \"201801110612\"\n" +
//                "},\n" +
//                "\"documentTimestamp\": \"\",\n" +
//                "\"scacCode\": \"SUDU\",\n" +
//                "\"networkParticipantId\": \"1\",\n" +
//                "\"carrierId\": \"1\",\n" +
//                "\"conveyanceReferenceNumber\": \"AEGIA748E\",\n" +
//                "\"vesselOwner\": \"SUDU\",\n" +
//                "\"lloydsNumber\": \"9260902\",\n" +
//                "\"vesselName\": \"AEGIALI\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"748E\"\n" +
//                "}],\n" +
//                "\"voyageNumber\": \"\",\n" +
//                "\"alternateVoyageNumber\": \"\",\n" +
//                "\"serviceName\": \"MMGX\",\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"88\",\n" +
//                "\"unLocCode\": \"USSEA\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"SEATTLE WA US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"DENVER CO US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
//        JsonMapper jsonMapper = new JsonMapper(edifactCanonicalScheduleResolver);
//        List<CanonicalSchedule> canonicalScheduleList = jsonMapper.getCanonicalObject(responseString);
//        List<Port> ports = canonicalScheduleList.get(0).getPorts();
//        Assert.assertEquals("Expected Port Object size to be 2", 2, ports.size());
//    }
//
//    @Test
//    public void testGetPortObjectPortTypeFailure() throws IOException {
//        System.out.println("testGetPortObjectPortTypeFailure");
//        String responseString = "{\n" +
//                "\"schedule\": [{\n" +
//                "\"interchangeTimestamp\": \"1801110614\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateValue\": \"201801110612\"\n" +
//                "},\n" +
//                "\"documentTimestamp\": \"\",\n" +
//                "\"scacCode\": \"SUDU\",\n" +
//                "\"networkParticipantId\": \"1\",\n" +
//                "\"carrierId\": \"1\",\n" +
//                "\"conveyanceReferenceNumber\": \"AEGIA748E\",\n" +
//                "\"vesselOwner\": \"SUDU\",\n" +
//                "\"lloydsNumber\": \"9260902\",\n" +
//                "\"vesselName\": \"AEGIALI\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"748E\"\n" +
//                "}],\n" +
//                "\"voyageNumber\": \"\",\n" +
//                "\"alternateVoyageNumber\": \"\",\n" +
//                "\"serviceName\": \"MMGX\",\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"88\",\n" +
//                "\"unLocCode\": \"USSEA\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"SEATTLE WA US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"DENVER CO US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "}]\n" +
//                "}," +
//                "{\"portType\": \"90\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"DENVER CO US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
//        JsonMapper jsonMapper = new JsonMapper(edifactCanonicalScheduleResolver);
//        List<CanonicalSchedule> canonicalScheduleList = jsonMapper.getCanonicalObject(responseString);
//        List<Port> ports = canonicalScheduleList.get(0).getPorts();
//        Assert.assertEquals("Expected Port Object size to be 2", 2, ports.size());
//    }
//
//    @Test
//    public void testGetPortObjectUnLocCodeFailure() throws IOException {
//        System.out.println("testGetPortObjectUnLocCodeFailure");
//        String responseString = "{\n" +
//                "\"schedule\": [{\n" +
//                "\"interchangeTimestamp\": \"1801110614\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateValue\": \"201801110612\"\n" +
//                "},\n" +
//                "\"documentTimestamp\": \"\",\n" +
//                "\"scacCode\": \"SUDU\",\n" +
//                "\"networkParticipantId\": \"1\",\n" +
//                "\"carrierId\": \"1\",\n" +
//                "\"conveyanceReferenceNumber\": \"AEGIA748E\",\n" +
//                "\"vesselOwner\": \"SUDU\",\n" +
//                "\"lloydsNumber\": \"9260902\",\n" +
//                "\"vesselName\": \"AEGIALI\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"748E\"\n" +
//                "}],\n" +
//                "\"voyageNumber\": \"\",\n" +
//                "\"alternateVoyageNumber\": \"\",\n" +
//                "\"serviceName\": \"MMGX\",\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"88\",\n" +
//                "\"unLocCode\": \"USSEA\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"SEATTLE WA US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"DENVER CO US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "}]\n" +
//                "}," +
//                "{\"portType\": \"88\",\n" +
//                "\"unLocCode\": \"\",\n" +
//                "\"locationId\": \"\",\n" +
//                "\"name\": \"DENVER CO US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
//        JsonMapper jsonMapper = new JsonMapper(edifactCanonicalScheduleResolver);
//        List<CanonicalSchedule> canonicalScheduleList = jsonMapper.getCanonicalObject(responseString);
//        List<Port> ports = canonicalScheduleList.get(0).getPorts();
//        Assert.assertEquals("Expected Port Object size to be 2", 2, ports.size());
//    }
//
//    @Test
//    public void testGetPortObjectDateFailure() throws IOException {
//        System.out.println("testGetPortObjectDateFailure");
//        String responseString = "{\n" +
//                "\"schedule\": [{\n" +
//                "\"interchangeTimestamp\": \"1801110614\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateValue\": \"201801110612\"\n" +
//                "},\n" +
//                "\"documentTimestamp\": \"\",\n" +
//                "\"scacCode\": \"SUDU\",\n" +
//                "\"networkParticipantId\": \"1\",\n" +
//                "\"carrierId\": \"1\",\n" +
//                "\"conveyanceReferenceNumber\": \"AEGIA748E\",\n" +
//                "\"vesselOwner\": \"SUDU\",\n" +
//                "\"lloydsNumber\": \"9260902\",\n" +
//                "\"vesselName\": \"AEGIALI\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"748E\"\n" +
//                "}],\n" +
//                "\"voyageNumber\": \"\",\n" +
//                "\"alternateVoyageNumber\": \"\",\n" +
//                "\"serviceName\": \"MMGX\",\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"88\",\n" +
//                "\"unLocCode\": \"USSEA\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"SEATTLE WA US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"DENVER CO US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "}]\n" +
//                "}," +
//                "{\"portType\": \"88\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"DENVER CO US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
//        JsonMapper jsonMapper = new JsonMapper(edifactCanonicalScheduleResolver);
//        List<CanonicalSchedule> canonicalScheduleList = jsonMapper.getCanonicalObject(responseString);
//        List<Port> ports = canonicalScheduleList.get(0).getPorts();
//        Assert.assertEquals("Expected Port Object size to be 2", 2, ports.size());
//    }
//
//    @Test
//    public void testCanonicalObjectMappingSuccess() throws IOException {
//        System.out.println("testCanonicalObjectMappingSuccess");
//        String responseString = "{\n" +
//                "\"schedule\": [{\n" +
//                "\"interchangeTimestamp\": \"1801110614\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateValue\": \"201801110612\"\n" +
//                "},\n" +
//                "\"documentTimestamp\": \"\",\n" +
//                "\"scacCode\": \"SUDU\",\n" +
//                "\"networkParticipantId\": \"1\",\n" +
//                "\"carrierId\": \"1\",\n" +
//                "\"conveyanceReferenceNumber\": \"AEGIA748E\",\n" +
//                "\"vesselOwner\": \"SUDU\",\n" +
//                "\"lloydsNumber\": \"9260902\",\n" +
//                "\"vesselName\": \"AEGIALI\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"748E\"\n" +
//                "}],\n" +
//                "\"voyageNumber\": \"\",\n" +
//                "\"alternateVoyageNumber\": \"\",\n" +
//                "\"serviceName\": \"MMGX\",\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"88\",\n" +
//                "\"unLocCode\": \"USSEA\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"SEATTLE WA US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"DENVER CO US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
//        CanonicalScheduleWrapper canonicalScheduleWrapper = OBJECT_MAPPER.readValue(responseString, CanonicalScheduleWrapper.class);
//        List<CanonicalSchedule> canonicalSchedules = canonicalScheduleWrapper.getSchedule();
//        Assert.assertEquals("Expected Schedule Object to be returned", 1, canonicalSchedules.size());
//    }
//
//    @Test
//    public void testInterchangeTimestampMappingSuccess() throws IOException {
//        System.out.println("testInterchangeTimestampMappingSuccess");
//        String responseString = "{\n" +
//                "\"schedule\": [{\n" +
//                "\"interchangeTimestamp\": \"\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateValue\": \"201801110612\"\n" +
//                "},\n" +
//                "\"documentTimestamp\": \"\",\n" +
//                "\"scacCode\": \"SUDU\",\n" +
//                "\"networkParticipantId\": \"1\",\n" +
//                "\"carrierId\": \"1\",\n" +
//                "\"conveyanceReferenceNumber\": \"AEGIA748E\",\n" +
//                "\"vesselOwner\": \"SUDU\",\n" +
//                "\"lloydsNumber\": \"9260902\",\n" +
//                "\"vesselName\": \"AEGIALI\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"748E\"\n" +
//                "}],\n" +
//                "\"voyageNumber\": \"\",\n" +
//                "\"alternateVoyageNumber\": \"\",\n" +
//                "\"serviceName\": \"MMGX\",\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"88\",\n" +
//                "\"unLocCode\": \"USSEA\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"SEATTLE WA US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"DENVER CO US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
//        CanonicalScheduleWrapper canonicalScheduleWrapper = OBJECT_MAPPER.readValue(responseString, CanonicalScheduleWrapper.class);
//        List<CanonicalSchedule> canonicalSchedules = canonicalScheduleWrapper.getSchedule();
//        Assert.assertNull("Expected Interchange Timestamp to be null", canonicalSchedules.get(0).getInterchangeTimestamp());
//    }
//
//    @Test
//    public void testInterchangeTimestampValueSuccess() throws IOException {
//        System.out.println("testInterchangeTimestampValueSuccess");
//        String responseString = "{\n" +
//                "\"schedule\": [{\n" +
//                "\"interchangeTimestamp\": \"1801110614\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateValue\": \"201801110612\"\n" +
//                "},\n" +
//                "\"documentTimestamp\": \"\",\n" +
//                "\"scacCode\": \"SUDU\",\n" +
//                "\"networkParticipantId\": \"1\",\n" +
//                "\"carrierId\": \"1\",\n" +
//                "\"conveyanceReferenceNumber\": \"AEGIA748E\",\n" +
//                "\"vesselOwner\": \"SUDU\",\n" +
//                "\"lloydsNumber\": \"9260902\",\n" +
//                "\"vesselName\": \"AEGIALI\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"748E\"\n" +
//                "}],\n" +
//                "\"voyageNumber\": \"\",\n" +
//                "\"alternateVoyageNumber\": \"\",\n" +
//                "\"serviceName\": \"MMGX\",\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"88\",\n" +
//                "\"unLocCode\": \"USSEA\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"SEATTLE WA US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"DENVER CO US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
//        CanonicalScheduleWrapper canonicalScheduleWrapper = OBJECT_MAPPER.readValue(responseString, CanonicalScheduleWrapper.class);
//        List<CanonicalSchedule> canonicalSchedules = canonicalScheduleWrapper.getSchedule();
//        Assert.assertEquals("Expected Interchange Timestamp to be 2018-01-11T06:14", "2018-01-11T06:14", canonicalSchedules.get(0).getInterchangeTimestamp().toString());
//    }
//
//    @Test
//    public void testDocumentTimestampMappingSuccess() throws IOException {
//        System.out.println("testDocumentTimestampMappingSuccess");
//        String responseString = "{\n" +
//                "\"schedule\": [{\n" +
//                "\"interchangeTimestamp\": \"1801110614\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateValue\": \"201801110612\"\n" +
//                "},\n" +
//                "\"documentTimestamp\": \"\",\n" +
//                "\"scacCode\": \"SUDU\",\n" +
//                "\"networkParticipantId\": \"1\",\n" +
//                "\"carrierId\": \"1\",\n" +
//                "\"conveyanceReferenceNumber\": \"AEGIA748E\",\n" +
//                "\"vesselOwner\": \"SUDU\",\n" +
//                "\"lloydsNumber\": \"9260902\",\n" +
//                "\"vesselName\": \"AEGIALI\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"748E\"\n" +
//                "}],\n" +
//                "\"voyageNumber\": \"\",\n" +
//                "\"alternateVoyageNumber\": \"\",\n" +
//                "\"serviceName\": \"MMGX\",\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"88\",\n" +
//                "\"unLocCode\": \"USSEA\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"SEATTLE WA US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"DENVER CO US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
//        CanonicalScheduleWrapper canonicalScheduleWrapper = OBJECT_MAPPER.readValue(responseString, CanonicalScheduleWrapper.class);
//        List<CanonicalSchedule> canonicalSchedules = canonicalScheduleWrapper.getSchedule();
//        Assert.assertNull("Expected Document Timestamp to be null", canonicalSchedules.get(0).getDocumentTimestamp());
//    }
//
//    @Test
//    public void testArrivalDateMappingSuccess() throws IOException {
//        System.out.println("testArrivalDateMappingSuccess");
//        String responseString = "{\n" +
//                "\"schedule\": [{\n" +
//                "\"interchangeTimestamp\": \"1801110614\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateValue\": \"201801110612\"\n" +
//                "},\n" +
//                "\"documentTimestamp\": \"\",\n" +
//                "\"scacCode\": \"SUDU\",\n" +
//                "\"networkParticipantId\": \"1\",\n" +
//                "\"carrierId\": \"1\",\n" +
//                "\"conveyanceReferenceNumber\": \"AEGIA748E\",\n" +
//                "\"vesselOwner\": \"SUDU\",\n" +
//                "\"lloydsNumber\": \"9260902\",\n" +
//                "\"vesselName\": \"AEGIALI\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"748E\"\n" +
//                "}],\n" +
//                "\"voyageNumber\": \"\",\n" +
//                "\"alternateVoyageNumber\": \"\",\n" +
//                "\"serviceName\": \"MMGX\",\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"88\",\n" +
//                "\"unLocCode\": \"USSEA\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"SEATTLE WA US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"DENVER CO US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
//        CanonicalScheduleWrapper canonicalScheduleWrapper = OBJECT_MAPPER.readValue(responseString, CanonicalScheduleWrapper.class);
//        List<CanonicalSchedule> canonicalSchedules = canonicalScheduleWrapper.getSchedule();
//        List<Port> ports = canonicalSchedules.get(0).getPorts();
//        Assert.assertNull("Expected Arrival Date to be null", ports.get(0).getArrivalDate());
//    }
//
//    @Test
//    public void testDepartureDateMappingSuccess() throws IOException {
//        System.out.println("testDepartureDateMappingSuccess");
//        String responseString = "{\n" +
//                "\"schedule\": [{\n" +
//                "\"interchangeTimestamp\": \"1801110614\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateValue\": \"201801110612\"\n" +
//                "},\n" +
//                "\"documentTimestamp\": \"\",\n" +
//                "\"scacCode\": \"SUDU\",\n" +
//                "\"networkParticipantId\": \"1\",\n" +
//                "\"carrierId\": \"1\",\n" +
//                "\"conveyanceReferenceNumber\": \"AEGIA748E\",\n" +
//                "\"vesselOwner\": \"SUDU\",\n" +
//                "\"lloydsNumber\": \"9260902\",\n" +
//                "\"vesselName\": \"AEGIALI\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"748E\"\n" +
//                "}],\n" +
//                "\"voyageNumber\": \"\",\n" +
//                "\"alternateVoyageNumber\": \"\",\n" +
//                "\"serviceName\": \"MMGX\",\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"88\",\n" +
//                "\"unLocCode\": \"USSEA\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"SEATTLE WA US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"DENVER CO US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
//        CanonicalScheduleWrapper canonicalScheduleWrapper = OBJECT_MAPPER.readValue(responseString, CanonicalScheduleWrapper.class);
//        List<CanonicalSchedule> canonicalSchedules = canonicalScheduleWrapper.getSchedule();
//        List<Port> ports = canonicalSchedules.get(0).getPorts();
//        Assert.assertNull("Expected Departure Date to be null", ports.get(0).getDepartureDate());
//    }
//
//    @Test
//    public void testActualArrivalIndicatorMappingSuccess() throws IOException {
//        System.out.println("testActualArrivalIndicatorMappingSuccess");
//        String responseString = "{\n" +
//                "\"schedule\": [{\n" +
//                "\"interchangeTimestamp\": \"1801110614\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateValue\": \"201801110612\"\n" +
//                "},\n" +
//                "\"documentTimestamp\": \"\",\n" +
//                "\"scacCode\": \"SUDU\",\n" +
//                "\"networkParticipantId\": \"1\",\n" +
//                "\"carrierId\": \"1\",\n" +
//                "\"conveyanceReferenceNumber\": \"AEGIA748E\",\n" +
//                "\"vesselOwner\": \"SUDU\",\n" +
//                "\"lloydsNumber\": \"9260902\",\n" +
//                "\"vesselName\": \"AEGIALI\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"748E\"\n" +
//                "}],\n" +
//                "\"voyageNumber\": \"\",\n" +
//                "\"alternateVoyageNumber\": \"\",\n" +
//                "\"serviceName\": \"MMGX\",\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"88\",\n" +
//                "\"unLocCode\": \"USSEA\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"SEATTLE WA US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"DENVER CO US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
//        CanonicalScheduleWrapper canonicalScheduleWrapper = OBJECT_MAPPER.readValue(responseString, CanonicalScheduleWrapper.class);
//        List<CanonicalSchedule> canonicalSchedules = canonicalScheduleWrapper.getSchedule();
//        List<Port> ports = canonicalSchedules.get(0).getPorts();
//        Assert.assertNull("Expected Actual Arrival Indicator to be null", ports.get(0).getActualArrivalIndicator());
//    }
//
//    @Test
//    public void testActualDepartureIndicatorMappingSuccess() throws IOException {
//        System.out.println("testActualDepartureIndicatorMappingSuccess");
//        String responseString = "{\n" +
//                "\"schedule\": [{\n" +
//                "\"interchangeTimestamp\": \"1801110614\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateValue\": \"201801110612\"\n" +
//                "},\n" +
//                "\"documentTimestamp\": \"\",\n" +
//                "\"scacCode\": \"SUDU\",\n" +
//                "\"networkParticipantId\": \"1\",\n" +
//                "\"carrierId\": \"1\",\n" +
//                "\"conveyanceReferenceNumber\": \"AEGIA748E\",\n" +
//                "\"vesselOwner\": \"SUDU\",\n" +
//                "\"lloydsNumber\": \"9260902\",\n" +
//                "\"vesselName\": \"AEGIALI\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"748E\"\n" +
//                "}],\n" +
//                "\"voyageNumber\": \"\",\n" +
//                "\"alternateVoyageNumber\": \"\",\n" +
//                "\"serviceName\": \"MMGX\",\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"88\",\n" +
//                "\"unLocCode\": \"USSEA\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"SEATTLE WA US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"1\",\n" +
//                "\"name\": \"DENVER CO US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712150000\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
//        CanonicalScheduleWrapper canonicalScheduleWrapper = OBJECT_MAPPER.readValue(responseString, CanonicalScheduleWrapper.class);
//        List<CanonicalSchedule> canonicalSchedules = canonicalScheduleWrapper.getSchedule();
//        List<Port> ports = canonicalSchedules.get(0).getPorts();
//        Assert.assertNull("Expected Actual Departure Indicator to be null", ports.get(0).getActualDepartureIndicator());
//    }
//}
