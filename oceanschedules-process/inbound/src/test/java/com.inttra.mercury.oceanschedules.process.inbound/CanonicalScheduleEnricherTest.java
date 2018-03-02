//package com.inttra.mercury.oceanschedules.process.inbound;
//
//import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
//import mockit.integration.junit4.JMockit;
//import org.junit.Assert;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//
//import java.io.IOException;
//import java.util.List;
//
//@RunWith(JMockit.class)
//public class CanonicalScheduleEnricherTest {
//
//    @Test
//    public void testServiceNameEnricherSuccess() throws IOException{
//        System.out.println("testServiceNameEnricherSuccess");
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
//                "\"serviceName\": \"MMGXMMGXMMGXMMGXMMGXMMGXMMGXMMGXMMGXMMGXMMGXMMGXMMGXMMGXMMGXMMGXMMGXMMGX\",\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"88\",\n" +
//                "\"unLocCode\": \"USSEA\",\n" +
//                "\"locationId\": \"\",\n" +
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
//        List<CanonicalSchedule> canonicalScheduleList = JsonMapper.getCanonicalObject(responseString);
//        Assert.assertEquals("Expected Service Name length to be 60",60,canonicalScheduleList.get(0).getServiceName().length());
//    }
//
//    @Test
//    public void testVesselNameEnricherSuccess() throws IOException{
//        System.out.println("testVesselNameEnricherSuccess");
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
//                "\"networkParticipantId\": \"\",\n" +
//                "\"carrierId\": \"\",\n" +
//                "\"conveyanceReferenceNumber\": \"AEGIA748E\",\n" +
//                "\"vesselOwner\": \"SUDU\",\n" +
//                "\"lloydsNumber\": \"9260902\",\n" +
//                "\"vesselName\": \"\",\n" +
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
//                "\"locationId\": \"\",\n" +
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
//        List<CanonicalSchedule> canonicalScheduleList = JsonMapper.getCanonicalObject(responseString);
//        Assert.assertEquals("Expected Vessel Name to be TO BE DECIDED","TO BE DECIDED",canonicalScheduleList.get(0).getVesselName());
//    }
//
//    @Test
//    public void testLloydsNumberEnricherSuccess() throws IOException{
//        System.out.println("testLloydsNumberEnricherSuccess");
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
//                "\"networkParticipantId\": \"\",\n" +
//                "\"carrierId\": \"\",\n" +
//                "\"conveyanceReferenceNumber\": \"AEGIA748E\",\n" +
//                "\"vesselOwner\": \"SUDU\",\n" +
//                "\"lloydsNumber\": \"\",\n" +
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
//                "\"locationId\": \"\",\n" +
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
//        List<CanonicalSchedule> canonicalScheduleList = JsonMapper.getCanonicalObject(responseString);
//        Assert.assertEquals("Expected Lloyds Number to be 9999999","9999999",canonicalScheduleList.get(0).getLloydsNumber());
//    }
//}
