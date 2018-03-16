//package com.inttra.mercury.oceanschedules.process.inbound;
//
//import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.GeographyService;
//import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
//import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
//import com.inttra.mercury.oceanschedules.process.inbound.models.PortPairSchedule;
//import mockit.integration.junit4.JMockit;
//import org.junit.Assert;
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.Mockito;
//
//import java.util.HashSet;
//import java.util.List;
//import java.util.Set;
//
//@RunWith(JMockit.class)
//public class PortPairGeneratorTest {
//
//    private PortPairGenerator portPairGenerator;
//    private Set<Set<PortPairSchedule>> portPairSchedules = new HashSet<>();
//    private String responseString;
//    private List<CanonicalSchedule> canonicalSchedules;
//    private JsonMapper jsonMapper;
//    private EdifactCanonicalScheduleResolver edifactCanonicalScheduleResolver;
//
//    @Before
//    public void setUp() {
//        edifactCanonicalScheduleResolver = new EdifactCanonicalScheduleResolver(Mockito.mock(NetworkParticipantServiceImpl.class), Mockito.mock(GeographyService.class));
//        portPairGenerator = new PortPairGenerator();
//    }
//
//    @Test
//    public void testGetPortPairsSucess() throws Exception {
//        System.out.println("testGetPortPairsSucess");
//        responseString = "{\n" +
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
//        jsonMapper = new JsonMapper(edifactCanonicalScheduleResolver);
//        canonicalSchedules = jsonMapper.getCanonicalObject(responseString);
//        for (CanonicalSchedule canonicalSchedule : canonicalSchedules) {
//            portPairSchedules.add(portPairGenerator.getPortPairs(canonicalSchedule));
//        }
//        Assert.assertEquals("Expect Port Pair Schedules size to be 1", 1, portPairSchedules.iterator().next().size());
//    }
//
//    @Test
//    public void testGetPortPairsFailure() throws Exception {
//        System.out.println("testGetPortPairsFailure");
//        responseString = "{\n" +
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
//        jsonMapper = new JsonMapper(edifactCanonicalScheduleResolver);
//        canonicalSchedules = jsonMapper.getCanonicalObject(responseString);
//        canonicalSchedules.clear();
//        for (CanonicalSchedule canonicalSchedule : canonicalSchedules) {
//            portPairSchedules.add(portPairGenerator.getPortPairs(canonicalSchedule));
//        }
//        Assert.assertEquals("Expect Port Pair Schedules size to be 0", 0, portPairSchedules.size());
//    }
//
//    @Test
//    public void testGetPortPairsMultiplePermutations() throws Exception {
//        System.out.println("testGetPortPairsMultiplePermutations");
//        responseString = "{\n" +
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
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDENA\",\n" +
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
//        jsonMapper = new JsonMapper(edifactCanonicalScheduleResolver);
//        canonicalSchedules = jsonMapper.getCanonicalObject(responseString);
//        for (CanonicalSchedule canonicalSchedule : canonicalSchedules) {
//            portPairSchedules.add(portPairGenerator.getPortPairs(canonicalSchedule));
//        }
//        Assert.assertEquals("Expect Port Pair Schedules size to be 2", 2, portPairSchedules.iterator().next().size());
//    }
//
//    @Test
//    public void testGetMultipleSchedulesPortPairs() throws Exception {
//        responseString = "{\n" +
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
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDENA\",\n" +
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
//                "},\n" +
//                "{\n" +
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
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDENB\",\n" +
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
//        jsonMapper = new JsonMapper(edifactCanonicalScheduleResolver);
//        canonicalSchedules = jsonMapper.getCanonicalObject(responseString);
//        for (CanonicalSchedule canonicalSchedule : canonicalSchedules) {
//            portPairSchedules.add(portPairGenerator.getPortPairs(canonicalSchedule));
//        }
//        int count = 0;
//        for (Set<PortPairSchedule> portPairSchedule: portPairSchedules){
//            count += portPairSchedule.size();
//        }
//        Assert.assertEquals("Expect Port Pair Schedules size to be 4", 4, count);
//    }
//
//    @Test
//    public void testGetDuplicateSchedulesPortPairs() throws Exception{
//        responseString = "{\n" +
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
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDENA\",\n" +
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
//                "},\n" +
//                "{\n" +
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
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDENA\",\n" +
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
//        jsonMapper = new JsonMapper(edifactCanonicalScheduleResolver);
//        canonicalSchedules = jsonMapper.getCanonicalObject(responseString);
//        for (CanonicalSchedule canonicalSchedule : canonicalSchedules) {
//            portPairSchedules.add(portPairGenerator.getPortPairs(canonicalSchedule));
//        }
//        int count = 0;
//        for (Set<PortPairSchedule> portPairSchedule: portPairSchedules){
//            count += portPairSchedule.size();
//        }
//        Assert.assertEquals("Expect Port Pair Schedules size to be 2", 2, count);
//    }
//}
