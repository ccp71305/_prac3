//package com.inttra.mercury.oceanschedules.process.inbound;
//
//import com.amazonaws.services.s3.model.PutObjectResult;
//import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
//import com.inttra.mercury.oceanschedules.process.inbound.config.OceanSchedulesInboundProcessorConfiguration;
//import com.inttra.mercury.oceanschedules.process.inbound.mappers.EdifactMapper;
//import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
//import com.inttra.mercury.oceanschedules.process.inbound.models.Port;
//import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;
//import com.inttra.mercury.oceanschedules.process.inbound.resolver.EdifactCanonicalScheduleResolver;
//import com.inttra.mercury.oceanschedules.process.inbound.tasks.PortPairGenerator;
//import com.inttra.mercury.oceanschedules.process.inbound.tasks.PortPairPersister;
//import mockit.Mock;
//import mockit.MockUp;
//import mockit.Mocked;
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
//public class PortPairPersisterTest {
//
//    @Mocked
//    private S3WorkspaceService s3WorkspaceService;
//
//    @Mocked
//    private OceanSchedulesInboundProcessorConfiguration oceanSchedulesInboundProcessorConfiguration;
//
//    private PortPairGenerator portPairGenerator;
//    private String responseString;
//    private Map<String, List<PortPairSchedule>> portPairSchedulesByScacCode;
//    private EdifactMapper edifactMapper;
//    private PortPairPersister portPairPersister;
//    private boolean writeSuccessful;
//
//    @Before
//    public void setUp() {
//        edifactMapper = new EdifactMapper(new EdifactCanonicalScheduleResolver());
//        portPairGenerator = new PortPairGenerator();
//
//        s3WorkspaceService = (new MockUp<S3WorkspaceService>() {
//            @Mock
//            public PutObjectResult putObject(String bucketName, String destinationFileName, String content) {
//                return new PutObjectResult();
//            }
//
//            @Mock
//            public void deleteObject(String bucketName, String fileName) {
//
//            }
//        }).getMockInstance();
//
//        oceanSchedulesInboundProcessorConfiguration = (new MockUp<OceanSchedulesInboundProcessorConfiguration>() {
//            @Mock
//            public String getS3WorkspaceBucket() {
//                return "inttra-int-workspace";
//            }
//
//            @Mock
//            public String getS3PortPairDestinationPrefix() {
//                return "os/staging";
//            }
//
//            @Mock
//            public int getPortPairSchedulesPerFileLimit() {
//                return 500000;
//            }
//        }).getMockInstance();
//
//        portPairPersister = new PortPairPersister(s3WorkspaceService, oceanSchedulesInboundProcessorConfiguration);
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
//    public void testGetPortPairsPersisterSucess() throws Exception {
//        System.out.println("testGetPortPairsPersisterSucess");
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
//        writeSuccessful = portPairPersister.savePortPairByScacCode(portPairSchedulesByScacCode);
//        Assert.assertTrue("Expected write successful to be true", writeSuccessful);
//    }
//
//    @Test
//    public void testGetPortPairsPersisterFailure() throws Exception {
//        System.out.println("testGetPortPairsPersisterFailure");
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
//        canonicalScheduleList.clear();
//        portPairSchedulesByScacCode = portPairGenerator.createPortPairByScacCode(canonicalScheduleList);
//        writeSuccessful = portPairPersister.savePortPairByScacCode(portPairSchedulesByScacCode);
//        Assert.assertFalse("Expected write successful to be false", writeSuccessful);
//    }
//}
