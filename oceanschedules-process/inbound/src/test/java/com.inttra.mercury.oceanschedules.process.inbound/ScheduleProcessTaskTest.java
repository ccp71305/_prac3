//package com.inttra.mercury.oceanschedules.process.inbound;
//
//import com.amazonaws.services.sqs.model.Message;
//import com.google.common.collect.Lists;
//import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
//import mockit.Mock;
//import mockit.MockUp;
//import mockit.Mocked;
//import mockit.integration.junit4.JMockit;
//import org.junit.Assert;
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//
//import java.io.IOException;
//
//@RunWith(JMockit.class)
//public class ScheduleProcessTaskTest {
//
//    private ScheduleProcessorTask scheduleProcessorTask;
//    private Message message;
//
//    @Mocked
//    private JsonMapper jsonMapper;
//
//    @Mocked
//    private S3WorkspaceService s3WorkspaceService;
//
//    @Mocked
//    private PortPairGenerator portPairGenerator;
//
//    @Before
//    public void setUp() throws IOException {
//        s3WorkspaceService = (new MockUp<S3WorkspaceService>() {
//            @Mock
//            String getContent(String bucket, String fileName) {
//                String responseString = "{\n" +
//                        "\"schedule\": [{\n" +
//                        "\"interchangeTimestamp\": \"1801110614\",\n" +
//                        "\"actionType\": \"18\",\n" +
//                        "\"documentDate\": {\n" +
//                        "\"dateFormatId\": \"203\",\n" +
//                        "\"dateValue\": \"201801110612\"\n" +
//                        "},\n" +
//                        "\"documentTimestamp\": \"\",\n" +
//                        "\"scacCode\": \"SUDU\",\n" +
//                        "\"networkParticipantId\": \"1\",\n" +
//                        "\"carrierId\": \"1\",\n" +
//                        "\"conveyanceReferenceNumber\": \"AEGIA748E\",\n" +
//                        "\"vesselOwner\": \"SUDU\",\n" +
//                        "\"lloydsNumber\": \"9260902\",\n" +
//                        "\"vesselName\": \"AEGIALI\",\n" +
//                        "\"voyageNumbers\": [{\n" +
//                        "\"voyageType\": \"VON\",\n" +
//                        "\"voyageValue\": \"748E\"\n" +
//                        "}],\n" +
//                        "\"voyageNumber\": \"\",\n" +
//                        "\"alternateVoyageNumber\": \"\",\n" +
//                        "\"serviceName\": \"MMGX\",\n" +
//                        "\"ports\": [{\n" +
//                        "\"portType\": \"88\",\n" +
//                        "\"unLocCode\": \"USSEA\",\n" +
//                        "\"locationId\": \"1\",\n" +
//                        "\"name\": \"SEATTLE WA US\",\n" +
//                        "\"departureDate\": \"\",\n" +
//                        "\"actualDepartureIndicator\": \"\",\n" +
//                        "\"arrivalDate\": \"\",\n" +
//                        "\"actualArrivalIndicator\": \"\",\n" +
//                        "\"dates\": [{\n" +
//                        "\"dateFormatId\": \"203\",\n" +
//                        "\"dateType\": \"132\",\n" +
//                        "\"dateValue\": \"201712140000\"\n" +
//                        "},\n" +
//                        "{\"dateFormatId\": \"203\",\n" +
//                        "\"dateType\": \"133\",\n" +
//                        "\"dateValue\": \"201712140000\"\n" +
//                        "},\n" +
//                        "{\"dateFormatId\": \"203\",\n" +
//                        "\"dateType\": \"180\",\n" +
//                        "\"dateValue\": \"201712140000\"\n" +
//                        "}]\n" +
//                        "},\n" +
//                        "{\"portType\": \"11\",\n" +
//                        "\"unLocCode\": \"USDEN\",\n" +
//                        "\"locationId\": \"1\",\n" +
//                        "\"name\": \"DENVER CO US\",\n" +
//                        "\"departureDate\": \"\",\n" +
//                        "\"actualDepartureIndicator\": \"\",\n" +
//                        "\"arrivalDate\": \"\",\n" +
//                        "\"actualArrivalIndicator\": \"\",\n" +
//                        "\"dates\": [{\n" +
//                        "\"dateFormatId\": \"203\",\n" +
//                        "\"dateType\": \"132\",\n" +
//                        "\"dateValue\": \"201712150000\"\n" +
//                        "},\n" +
//                        "{\"dateFormatId\": \"203\",\n" +
//                        "\"dateType\": \"133\",\n" +
//                        "\"dateValue\": \"201712150000\"\n" +
//                        "},\n" +
//                        "{\"dateFormatId\": \"203\",\n" +
//                        "\"dateType\": \"180\",\n" +
//                        "\"dateValue\": \"201712150000\"\n" +
//                        "}]\n" +
//                        "}]\n" +
//                        "}]\n" +
//                        "}";
//                return responseString;
//            }
//        }).getMockInstance();
//        scheduleProcessorTask = new ScheduleProcessorTask(s3WorkspaceService, jsonMapper, portPairGenerator);
//        message = new Message();
//        message.setBody("{  \n" +
//                "   \"messageId\":\"dc981f7c-b718-4490-b885-b39086771faa\",\n" +
//                "   \"workflowId\":\"f6de168c-4e70-4bdb-bf6b-ffcdc0b61cac\",\n" +
//                "   \"rootWorkflowId\":\"rudra-test\",\n" +
//                "   \"parentWorkflowId\":\"2337736c-f65c-45ac-85ef-9a09e7debf3a\",\n" +
//                "   \"bucket\":\"inttra-int-workspace\",\n" +
//                "   \"fileName\":\"rudra-test/oneTransFileForTest.txt\",\n" +
//                "   \"component\":\"router\",\n" +
//                "   \"exitStatus\":\"success\",\n" +
//                "   \"timestamp\":\"2018-03-01 03:40:02.75\",\n" +
//                "   \"projections\":{  \n" +
//                "      \"formatId\":\"58\",\n" +
//                "      \"mftId\":\"CA2000\",\n" +
//                "      \"s3EventCreationTime\":\"2018-03-01 03:40:04.06\",\n" +
//                "      \"dispatcherStartRunTime\":\"2018-02-28 22:39:58.91\",\n" +
//                "      \"contextCode\":\"publishSchedule\",\n" +
//                "      \"ediId\":\"CA2000\",\n" +
//                "      \"structuralValidationForFormatDisabled\":\"true\",\n" +
//                "      \"integrationProfileId\":\"2\",\n" +
//                "      \"integrationProfileFormatId\":\"7\"\n" +
//                "   }\n" +
//                "}");
//    }
//
//    @Test
//    public void testProcessSuccess() {
//        System.out.println("testProcessSuccess");
//        boolean processed = scheduleProcessorTask.process(Lists.newArrayList(message));
//        Assert.assertTrue(processed);
//    }
//
//    @Test
//    public void testProcessFailure() {
//        System.out.println("testProcessFailure");
//        message.setBody("");
//        boolean processed = scheduleProcessorTask.process(Lists.newArrayList(message));
//        Assert.assertFalse(processed);
//    }
//}
