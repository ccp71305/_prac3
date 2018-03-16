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
//import java.util.stream.Collectors;
//
//import static com.inttra.mercury.oceanschedules.process.inbound.PortPairValidation.validatePortPair;
//
//@RunWith(JMockit.class)
//public class PortPairValidationTest {
//    private PortPairGenerator portPairGenerator;
//    private Set<Set<PortPairSchedule>> portPairSchedules = new HashSet<>();
//    List<PortPairSchedule> portPairScheduleList;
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
//    public void testGetPortPairsValidationSucess() throws Exception {
//        System.out.println("testGetPortPairsValidationSucess");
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
//                "\"locationId\": \"2\",\n" +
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
//        portPairScheduleList = portPairSchedules.stream().flatMap(x -> x.stream()).collect(Collectors.toList());
//        portPairScheduleList = validatePortPair(portPairScheduleList);
//        Assert.assertEquals("Expect Port Pair Schedules List size to be 1", 1, portPairScheduleList.size());
//    }
//
//    @Test
//    public void testGetPortPairsValidationLocationIdFailure() throws Exception {
//        System.out.println("testGetPortPairsValidationLocationIdFailure");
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
//        portPairScheduleList = portPairSchedules.stream().flatMap(x -> x.stream()).collect(Collectors.toList());
//        portPairScheduleList = validatePortPair(portPairScheduleList);
//        Assert.assertEquals("Expect Port Pair Schedules List size to be 0", 0, portPairScheduleList.size());
//    }
//
//    @Test
//    public void testGetPortPairsValidationOriginDestinationTransitDurationLengthFailure() throws Exception {
//        System.out.println("testGetPortPairsValidationOriginDestinationTransitDurationLengthFailure");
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
//                "\"dateValue\": \"201612140000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"2\",\n" +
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
//        portPairScheduleList = portPairSchedules.stream().flatMap(x -> x.stream()).collect(Collectors.toList());
//        portPairScheduleList = validatePortPair(portPairScheduleList);
//        Assert.assertEquals("Expect Port Pair Schedules List size to be 0", 0, portPairScheduleList.size());
//    }
//
//    @Test
//    public void testGetPortPairsValidationOriginDateAfterDestinationDateFailure() throws Exception {
//        System.out.println("testGetPortPairsValidationOriginDateAfterDestinationDateFailure");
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
//                "\"dateValue\": \"201712160000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"2\",\n" +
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
//        portPairScheduleList = portPairSchedules.stream().flatMap(x -> x.stream()).collect(Collectors.toList());
//        portPairScheduleList = validatePortPair(portPairScheduleList);
//        Assert.assertEquals("Expect Port Pair Schedules List size to be 0", 0, portPairScheduleList.size());
//    }
//
//    @Test
//    public void testGetPortPairsValidationOriginDateDestinationDateHoursFailure() throws Exception {
//        System.out.println("testGetPortPairsValidationOriginDateDestinationDateHoursFailure");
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
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"2\",\n" +
//                "\"name\": \"DENVER CO US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712150500\"\n" +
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
//        portPairScheduleList = portPairSchedules.stream().flatMap(x -> x.stream()).collect(Collectors.toList());
//        portPairScheduleList = validatePortPair(portPairScheduleList);
//        Assert.assertEquals("Expect Port Pair Schedules List size to be 0", 0, portPairScheduleList.size());
//    }
//
//    @Test
//    public void testGetPortPairsValidationOriginDateDestinationDateHoursSuccess() throws Exception {
//        System.out.println("testGetPortPairsValidationOriginDateDestinationDateHoursSuccess");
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
//                "\"dateValue\": \"201712150000\"\n" +
//                "},\n" +
//                "{\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"180\",\n" +
//                "\"dateValue\": \"201712140000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"USDEN\",\n" +
//                "\"locationId\": \"2\",\n" +
//                "\"name\": \"DENVER CO US\",\n" +
//                "\"departureDate\": \"\",\n" +
//                "\"actualDepartureIndicator\": \"\",\n" +
//                "\"arrivalDate\": \"\",\n" +
//                "\"actualArrivalIndicator\": \"\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"201712150601\"\n" +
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
//        portPairScheduleList = portPairSchedules.stream().flatMap(x -> x.stream()).collect(Collectors.toList());
//        portPairScheduleList = validatePortPair(portPairScheduleList);
//        Assert.assertEquals("Expect Port Pair Schedules List size to be 1", 1, portPairScheduleList.size());
//    }
//}
