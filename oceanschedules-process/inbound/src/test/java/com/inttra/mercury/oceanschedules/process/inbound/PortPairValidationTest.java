//package com.inttra.mercury.oceanschedules.process.inbound;
//
//import com.inttra.mercury.oceanschedules.process.inbound.mappers.EdifactMapper;
//import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
//import com.inttra.mercury.oceanschedules.process.inbound.models.Port;
//import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;
//import com.inttra.mercury.oceanschedules.process.inbound.resolver.EdifactCanonicalScheduleResolver;
//import com.inttra.mercury.oceanschedules.process.inbound.tasks.PortPairGenerator;
//import mockit.integration.junit4.JMockit;
//import org.junit.Assert;
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//
//import java.util.List;
//import java.util.Map;
//
//@RunWith(JMockit.class)
//public class PortPairValidationTest {
//    private PortPairGenerator portPairGenerator;
//    private String responseString;
//    private Map<String, List<PortPairSchedule>> portPairSchedulesByScacCode;
//    private EdifactMapper edifactMapper;
//
//
//    @Before
//    public void setUp() {
//        edifactMapper = new EdifactMapper(new EdifactCanonicalScheduleResolver());
//        portPairGenerator = new PortPairGenerator();
//    }
//
//    public List<CanonicalSchedule> setCanonicalScheduleId(List<CanonicalSchedule> canonicalScheduleList) {
//        for (CanonicalSchedule canonicalSchedule : canonicalScheduleList) {
//            canonicalSchedule.setCarrierId(1);
//            canonicalSchedule.setNetworkParticipantId(1);
//            List<Port> ports = canonicalSchedule.getPorts();
//            int count = 0;
//            for (Port port : ports) {
//                port.setLocationId(count++);
//            }
//        }
//        return canonicalScheduleList;
//    }
//
//    @Test
//    public void testGetPortPairsValidationSucess() throws Exception {
//        System.out.println("testGetPortPairsValidationSucess");
//        responseString = "{\n" +
//                "\"schedules\": [{\n" +
//                "\"interchangeTimestamp\": \"1801040255\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"137\",\n" +
//                "\"dateValue\": \"201801040255\"\n" +
//                "},\n" +
//                "\"scacCode\": \"CMDU\",\n" +
//                "\"conveyanceReferenceNumber\": \"NGBLST129AJS\",\n" +
//                "\"vesselOwner\": \"CMDU\",\n" +
//                "\"lloydsNumber\": \"9235103\",\n" +
//                "\"vesselName\": \"ANL WAHROONGA\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"129AJS\"\n" +
//                "}],\n" +
//                "\"serviceName\": [\"A3CANL\"],\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"9\",\n" +
//                "\"unLocCode\": \"CNNGB\",\n" +
//                "\"name\": \"LAUNCESTON\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"20180106200000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"AULST\",\n" +
//                "\"name\": \"LAUNCESTON\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"20180207000000\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
//        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.getCanonicalSchedules(responseString);
//        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
//        portPairSchedulesByScacCode = portPairGenerator.createPortPairByScacCode(canonicalScheduleList);
//        Assert.assertEquals("Expect Port Pair Schedules List size to be 1", 1, portPairSchedulesByScacCode.values().size());
//    }
//
//    @Test
//    public void testGetPortPairsValidationLocationIdFailure() throws Exception {
//        System.out.println("testGetPortPairsValidationLocationIdFailure");
//        responseString = "{\n" +
//                "\"schedules\": [{\n" +
//                "\"interchangeTimestamp\": \"1801040255\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"137\",\n" +
//                "\"dateValue\": \"201801040255\"\n" +
//                "},\n" +
//                "\"scacCode\": \"CMDU\",\n" +
//                "\"conveyanceReferenceNumber\": \"NGBLST129AJS\",\n" +
//                "\"vesselOwner\": \"CMDU\",\n" +
//                "\"lloydsNumber\": \"9235103\",\n" +
//                "\"vesselName\": \"ANL WAHROONGA\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"129AJS\"\n" +
//                "}],\n" +
//                "\"serviceName\": [\"A3CANL\"],\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"9\",\n" +
//                "\"unLocCode\": \"CNNGB\",\n" +
//                "\"name\": \"LAUNCESTON\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"20180106200000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"AULST\",\n" +
//                "\"name\": \"LAUNCESTON\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"20180207000000\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
//        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.getCanonicalSchedules(responseString);
//        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
//        canonicalScheduleList.get(0).getPorts().get(0).setLocationId(1);
//        portPairSchedulesByScacCode = portPairGenerator.createPortPairByScacCode(canonicalScheduleList);
//        Assert.assertNull("Expect Port Pair Schedules List to be Null", portPairSchedulesByScacCode);
//    }
//
//    @Test
//    public void testGetPortPairsValidationOriginDestinationTransitDurationLengthFailure() throws Exception {
//        System.out.println("testGetPortPairsValidationOriginDestinationTransitDurationLengthFailure");
//        responseString = "{\n" +
//                "\"schedules\": [{\n" +
//                "\"interchangeTimestamp\": \"1801040255\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"137\",\n" +
//                "\"dateValue\": \"201801040255\"\n" +
//                "},\n" +
//                "\"scacCode\": \"CMDU\",\n" +
//                "\"conveyanceReferenceNumber\": \"NGBLST129AJS\",\n" +
//                "\"vesselOwner\": \"CMDU\",\n" +
//                "\"lloydsNumber\": \"9235103\",\n" +
//                "\"vesselName\": \"ANL WAHROONGA\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"129AJS\"\n" +
//                "}],\n" +
//                "\"serviceName\": [\"A3CANL\"],\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"9\",\n" +
//                "\"unLocCode\": \"CNNGB\",\n" +
//                "\"name\": \"LAUNCESTON\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"20170106200000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"AULST\",\n" +
//                "\"name\": \"LAUNCESTON\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"20180207000000\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
//        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.getCanonicalSchedules(responseString);
//        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
//        portPairSchedulesByScacCode = portPairGenerator.createPortPairByScacCode(canonicalScheduleList);
//        Assert.assertNull("Expect Port Pair Schedules List to be Null",  portPairSchedulesByScacCode);
//    }
//
//    @Test
//    public void testGetPortPairsValidationOriginDateAfterDestinationDateFailure() throws Exception {
//        System.out.println("testGetPortPairsValidationOriginDateAfterDestinationDateFailure");
//        responseString = "{\n" +
//                "\"schedules\": [{\n" +
//                "\"interchangeTimestamp\": \"1801040255\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"137\",\n" +
//                "\"dateValue\": \"201801040255\"\n" +
//                "},\n" +
//                "\"scacCode\": \"CMDU\",\n" +
//                "\"conveyanceReferenceNumber\": \"NGBLST129AJS\",\n" +
//                "\"vesselOwner\": \"CMDU\",\n" +
//                "\"lloydsNumber\": \"9235103\",\n" +
//                "\"vesselName\": \"ANL WAHROONGA\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"129AJS\"\n" +
//                "}],\n" +
//                "\"serviceName\": [\"A3CANL\"],\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"9\",\n" +
//                "\"unLocCode\": \"CNNGB\",\n" +
//                "\"name\": \"LAUNCESTON\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"20180208200000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"AULST\",\n" +
//                "\"name\": \"LAUNCESTON\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"20180207000000\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
//        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.getCanonicalSchedules(responseString);
//        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
//        portPairSchedulesByScacCode = portPairGenerator.createPortPairByScacCode(canonicalScheduleList);
//        Assert.assertNull("Expect Port Pair Schedules List to be Null", portPairSchedulesByScacCode);
//    }
//
//    @Test
//    public void testGetPortPairsValidationOriginDateDestinationDateHoursFailure() throws Exception {
//        System.out.println("testGetPortPairsValidationOriginDateDestinationDateHoursFailure");
//        responseString = "{\n" +
//                "\"schedules\": [{\n" +
//                "\"interchangeTimestamp\": \"1801040255\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"137\",\n" +
//                "\"dateValue\": \"201801040255\"\n" +
//                "},\n" +
//                "\"scacCode\": \"CMDU\",\n" +
//                "\"conveyanceReferenceNumber\": \"NGBLST129AJS\",\n" +
//                "\"vesselOwner\": \"CMDU\",\n" +
//                "\"lloydsNumber\": \"9235103\",\n" +
//                "\"vesselName\": \"ANL WAHROONGA\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"129AJS\"\n" +
//                "}],\n" +
//                "\"serviceName\": [\"A3CANL\"],\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"9\",\n" +
//                "\"unLocCode\": \"CNNGB\",\n" +
//                "\"name\": \"LAUNCESTON\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"20180207000000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"AULST\",\n" +
//                "\"name\": \"LAUNCESTON\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"20180207050000\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
//        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.getCanonicalSchedules(responseString);
//        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
//        portPairSchedulesByScacCode = portPairGenerator.createPortPairByScacCode(canonicalScheduleList);
//        Assert.assertNull("Expect Port Pair Schedules List to be Null",  portPairSchedulesByScacCode);
//    }
//
//    @Test
//    public void testGetPortPairsValidationOriginDateDestinationDateHoursSuccess() throws Exception {
//        System.out.println("testGetPortPairsValidationOriginDateDestinationDateHoursSuccess");
//        responseString = "{\n" +
//                "\"schedules\": [{\n" +
//                "\"interchangeTimestamp\": \"1801040255\",\n" +
//                "\"actionType\": \"18\",\n" +
//                "\"documentDate\": {\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"137\",\n" +
//                "\"dateValue\": \"201801040255\"\n" +
//                "},\n" +
//                "\"scacCode\": \"CMDU\",\n" +
//                "\"conveyanceReferenceNumber\": \"NGBLST129AJS\",\n" +
//                "\"vesselOwner\": \"CMDU\",\n" +
//                "\"lloydsNumber\": \"9235103\",\n" +
//                "\"vesselName\": \"ANL WAHROONGA\",\n" +
//                "\"voyageNumbers\": [{\n" +
//                "\"voyageType\": \"VON\",\n" +
//                "\"voyageValue\": \"129AJS\"\n" +
//                "}],\n" +
//                "\"serviceName\": [\"A3CANL\"],\n" +
//                "\"ports\": [{\n" +
//                "\"portType\": \"9\",\n" +
//                "\"unLocCode\": \"CNNGB\",\n" +
//                "\"name\": \"LAUNCESTON\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"133\",\n" +
//                "\"dateValue\": \"20180207000000\"\n" +
//                "}]\n" +
//                "},\n" +
//                "{\"portType\": \"11\",\n" +
//                "\"unLocCode\": \"AULST\",\n" +
//                "\"name\": \"LAUNCESTON\",\n" +
//                "\"dates\": [{\n" +
//                "\"dateFormatId\": \"203\",\n" +
//                "\"dateType\": \"132\",\n" +
//                "\"dateValue\": \"20180207060100\"\n" +
//                "}]\n" +
//                "}]\n" +
//                "}]\n" +
//                "}";
//        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.getCanonicalSchedules(responseString);
//        canonicalScheduleList = setCanonicalScheduleId(canonicalScheduleList);
//        portPairSchedulesByScacCode = portPairGenerator.createPortPairByScacCode(canonicalScheduleList);
//        Assert.assertEquals("Expect Port Pair Schedules List size to be 1", 1, portPairSchedulesByScacCode.values().size());
//    }
//}
