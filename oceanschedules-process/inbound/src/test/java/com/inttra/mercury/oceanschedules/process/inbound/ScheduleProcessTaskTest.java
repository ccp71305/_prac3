package com.inttra.mercury.oceanschedules.process.inbound;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEvent;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEventHandler;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.EventLogger;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.networkservices.format.FormatServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.format.model.Format;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.inbound.config.OceanSchedulesInboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.inbound.mappers.InboundScheduleGenerator;
import com.inttra.mercury.oceanschedules.process.inbound.tasks.PortPairGenerator;
import com.inttra.mercury.oceanschedules.process.inbound.tasks.ScheduleProcessorTask;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertEquals;

@RunWith(JMockit.class)
public class ScheduleProcessTaskTest {

    private ScheduleProcessorTask scheduleProcessorTask;
    private Message message;

    @Mocked
    private InboundScheduleGenerator inboundScheduleGenerator;

    @Mocked
    private ExceptionEventHandler exceptionEventHandler;

    @Mocked
    private S3WorkspaceService s3WorkspaceService;

    @Mocked
    private PortPairGenerator portPairGenerator;

    @Mocked
    private FormatServiceImpl formatServiceImpl;

    @Mocked
    private EventLogger eventLogger;

    @Mocked
    private OceanSchedulesInboundProcessorConfiguration config;

    @Mocked
    private InformationLogger informationLogger;

    private Format format = new Format();

    private String simpleAnsiContent = "{\n" +
            " \"schedules\": [{\n" +
            "  \"interchangeTimestamp\": \"1803122345\",\n" +
            "  \"actionType\": \"9\",\n" +
            "  \"scacCode\": \"CU20\",\n" +
            "  \"conveyanceReferenceNumber\": \"MyCRN\",\n" +
            "  \"vesselOwner\": \"US\",\n" +
            "  \"lloydsNumber\": \"999999\",\n" +
            "  \"vesselName\": \"VSL 101\",\n" +
            "  \"vesselCountryOfOrigin\": \"VSL US\",\n" +
            "  \"voyageNumber\": \"EAST\",\n" +
            "  \"alternateVoyageNumber\": \"WEST\",\n" +
            "  \"serviceName\": \"ServiceName\",\n" +
            "  \"ports\": [{\n" +
            "   \"portTypeId\": \"L\",\n" +
            "   \"unLocCode\": \"USNYC\",\n" +
            "   \"name\": \"NAME\",\n" +
            "   \"countryCode\": \"US\",\n" +
            "   \"dates\": [{\n" +
            "    \"dateType\":\"370\",\n" +
            "    \"dateValue\":\"201803011010\"\n" +
            "   }]\n" +
            "  }]\n" +
            " }]\n" +
            "}\n";

    private static final String s3Content = "{\n" +
            "\"schedule\": [{\n" +
            "\"interchangeTimestamp\": \"1801040255\",\n" +
            "\"actionType\": \"18\",\n" +
            "\"documentDate\": {\n" +
            "\"dateFormatId\": \"203\",\n" +
            "\"dateType\": \"137\",\n" +
            "\"dateValue\": \"201801040255\"\n" +
            "},\n" +
            "\"scacCode\": \"CMDU\",\n" +
            "\"conveyanceReferenceNumber\": \"NGBLST129AJS\",\n" +
            "\"vesselOwner\": \"CMDU\",\n" +
            "\"lloydsNumber\": \"9235103\",\n" +
            "\"vesselName\": \"ANL WAHROONGA\",\n" +
            "\"voyageNumbers\": [{\n" +
            "\"voyageType\": \"VON\",\n" +
            "\"voyageValue\": \"129AJS\"\n" +
            "}],\n" +
            "\"serviceName\": [\"A3CANL\"],\n" +
            "\"ports\": [{\n" +
            "\"portType\": \"9\",\n" +
            "\"unLocCode\": \"CNNGB\",\n" +
            "\"name\": \"LAUNCESTON\",\n" +
            "\"dates\": [{\n" +
            "\"dateFormatId\": \"203\",\n" +
            "\"dateType\": \"133\",\n" +
            "\"dateValue\": \"20180106200000\"\n" +
            "}]\n" +
            "},\n" +
            "{\"portType\": \"11\",\n" +
            "\"unLocCode\": \"AULST\",\n" +
            "\"name\": \"LAUNCESTON\",\n" +
            "\"dates\": [{\n" +
            "\"dateFormatId\": \"203\",\n" +
            "\"dateType\": \"132\",\n" +
            "\"dateValue\": \"20180207000000\"\n" +
            "}]\n" +
            "}]\n" +
            "}]\n" +
            "}";

    private static final String envelopeCode = "102";
    @Before
    public void setUp() throws IOException {
        format.setEnvelopeCode(envelopeCode);
        informationLogger = (new MockUp<InformationLogger>() {
            @Mock
            String saveToS3(String bucket, String folder, boolean clearList) {
                return "key";
            }
        }).getMockInstance();

        formatServiceImpl = (new MockUp<FormatServiceImpl>() {
            @Mock
            public Optional<Format> findFormat(String id) {
                return Optional.of(format);
            }
        }).getMockInstance();

        scheduleProcessorTask = new ScheduleProcessorTask(
                exceptionEventHandler,
                s3WorkspaceService,
                inboundScheduleGenerator,
                portPairGenerator,
                formatServiceImpl,
                eventLogger,
                config,
                informationLogger);
        message = new Message();
        message.setBody("{  \n" +
                "   \"messageId\":\"dc981f7c-b718-4490-b885-b39086771faa\",\n" +
                "   \"workflowId\":\"f6de168c-4e70-4bdb-bf6b-ffcdc0b61cac\",\n" +
                "   \"rootWorkflowId\":\"rudra-test\",\n" +
                "   \"parentWorkflowId\":\"2337736c-f65c-45ac-85ef-9a09e7debf3a\",\n" +
                "   \"bucket\":\"inttra-int-workspace\",\n" +
                "   \"fileName\":\"rudra-test/oneTransFileForTest.txt\",\n" +
                "   \"component\":\"router\",\n" +
                "   \"exitStatus\":\"success\",\n" +
                "   \"timestamp\":\"2018-03-01 03:40:02.75\",\n" +
                "   \"projections\":{  \n" +
                "      \"canonicalJson\":\"failureFileName.json\",\n" +
                "      \"formatId\":\"58\",\n" +
                "      \"mftId\":\"CA2000\",\n" +
                "      \"s3EventCreationTime\":\"2018-03-01 03:40:04.06\",\n" +
                "      \"dispatcherStartRunTime\":\"2018-02-28 22:39:58.91\",\n" +
                "      \"contextCode\":\"publishSchedule\",\n" +
                "      \"pickupFileName\":\"ftppath/ftpfile.edi\",\n" +
                "      \"ediId\":\"CA2000\",\n" +
                "      \"structuralValidationForFormatDisabled\":\"true\",\n" +
                "      \"integrationProfileId\":\"2\",\n" +
                "      \"interchangeControlReferenceNumber\":\"52\",\n" +
                "      \"integrationProfileFormatId\":\"7\"\n" +
                "   }\n" +
                "}");
    }

    @Test
    public void testProcessSuccess() throws Exception {
        new MockUp<S3WorkspaceService>() {
            @Mock
            String getContent(String bucket, String fileName) {
                return s3Content;
            }
        };
        System.out.println("testProcessSuccess");
        format.setEnvelopeCode("EDIFACT");
        new Expectations() {{
            informationLogger.closeReportAndSaveToS3(anyString,anyString);
            result = "s3File";
        }};
        scheduleProcessorTask.process(Lists.newArrayList(message));
    }

    @Test
    public void testProcessFailure() {
        System.out.println("testProcessFailure");
        new Expectations() {{
            exceptionEventHandler.handle(new ExceptionEvent((Message)any, anyString));
        }};
        message.setBody("");
        scheduleProcessorTask.process(Lists.newArrayList(message));
    }

    /**
     * Test ANSI input
     *
     * @throws Exception
     */
    @Test
    public void testProcessSuccessAnsi() throws Exception {

        s3WorkspaceService = (new MockUp<S3WorkspaceService>() {
            @Mock
            String getContent(String bucket, String fileName) {
                return simpleAnsiContent;
            }
        }).getMockInstance();

        new Expectations() {{
            informationLogger.closeReportAndSaveToS3(anyString,anyString);
            result = "s3File";
        }};
        format.setEnvelopeCode("ANSI");
        scheduleProcessorTask.process(Lists.newArrayList(message));
    }

    /**
     * Test getLogPath
     *
     */
    @Test
    public void testGetLogPath() throws Exception {
        ObjectMapper mapper = new ObjectMapper();

        String processDate = LocalDate.now().format(ObjectMapperUtil.UTC_DATE_FORMATTER);
        String logPath = "os/logs/inbound";
        MetaData metaData = mapper.readValue(message.getBody(), MetaData.class);
        String expectedPath = logPath + "/" + processDate + "/CA2000";
        Map<String, String> projections = metaData.getProjections();
        String actualPath = Deencapsulation.invoke(scheduleProcessorTask,
                "getLogPath",
                new Class[]{Map.class, String.class, String.class},
                projections, processDate, logPath);
        assertEquals(expectedPath, actualPath);
    }

    @Test
    public void testGetLogPathNoDate() throws Exception {
        ObjectMapper mapper = new ObjectMapper();

        String logPath = "os/logs/inbound";
        MetaData metaData = mapper.readValue(message.getBody(), MetaData.class);
        String expectedPath = logPath + "/CA2000";
        Map<String, String> projections = metaData.getProjections();
        String actualPath = Deencapsulation.invoke(scheduleProcessorTask,
                "getLogPath",
                new Class[]{Map.class, String.class, String.class},
                projections, "", logPath);
        assertEquals(expectedPath, actualPath);
    }

    @Test
    public void testGetLogPathNoEdi() throws Exception {
        ObjectMapper mapper = new ObjectMapper();

        String processDate = LocalDate.now().format(ObjectMapperUtil.UTC_DATE_FORMATTER);
        String logPath = "os/logs/inbound";
        String noEdiMessage = message.getBody().replaceAll("\"ediId\":\"CA2000\",\n", "");
        MetaData metaData = mapper.readValue(noEdiMessage, MetaData.class);
        String expectedPath = logPath + "/" + processDate;
        Map<String, String> projections = metaData.getProjections();
        String actualPath = Deencapsulation.invoke(scheduleProcessorTask,
                "getLogPath",
                new Class[]{Map.class, String.class, String.class},
                projections, processDate, logPath);
        assertEquals(expectedPath, actualPath);
    }

    @Test
    public void testGetFileName() throws Exception {
        String expectedFile = "rudra-test/oneTransFileForTest.txt";
        ObjectMapper mapper = new ObjectMapper();
        MetaData metaData = mapper.readValue(message.getBody(), MetaData.class);
        Map<String, String> projections = metaData.getProjections();
        String actualFile = Deencapsulation.invoke(scheduleProcessorTask,
                "getFileName",
                new Class[]{MetaData.class, Map.class},
                metaData, projections);
        assertEquals(expectedFile, actualFile);
    }

    @Test
    public void testGetFileNameWithError() throws Exception {
        String expectedFile = "failureFileName.json";
        ObjectMapper mapper = new ObjectMapper();
        String messageWithError = message.getBody().replaceAll("\"exitStatus\":\"success\"", "\"exitStatus\":\"failure\"");
        MetaData metaData = mapper.readValue(messageWithError, MetaData.class);
        Map<String, String> projections = metaData.getProjections();
        String actualFile = Deencapsulation.invoke(scheduleProcessorTask,
                "getFileName",
                new Class[]{MetaData.class, Map.class},
                metaData, projections);
        assertEquals(expectedFile, actualFile);
    }

    @Test(expected = NullPointerException.class)
    public void testGetFileNameNoFIleName() throws Exception {
        String expectedFile = "failureFileName.json";
        ObjectMapper mapper = new ObjectMapper();
        String messageNoFile = message.getBody().replaceAll("rudra-test/oneTransFileForTest.txt", "");
        MetaData metaData = mapper.readValue(messageNoFile, MetaData.class);
        Map<String, String> projections = metaData.getProjections();
        Deencapsulation.invoke(scheduleProcessorTask,
                "getFileName",
                new Class[]{MetaData.class, Map.class},
                metaData, projections);
    }

    @Test
    public void testGetS3FileContent() {
        String bucket = "bucket";
        String file = "rudra-test/oneTransFileForTest.txt";
        new MockUp<S3WorkspaceService>() {
            @Mock
            String getContent(String bucket, String fileName) {
                return s3Content;
            }
        };
        String actualContents = Deencapsulation.invoke(scheduleProcessorTask,
                "getS3FileContent",
                new Class[]{String.class, String.class},
                bucket, file);
        assertEquals(s3Content, actualContents);
    }

    @Test(expected = NullPointerException.class)
    public void testGetS3FileContentNoContent() {
        String bucket = "bucket";
        String file = "rudra-test/oneTransFileForTest.txt";
        new MockUp<S3WorkspaceService>() {
            @Mock
            String getContent(String bucket, String fileName) {
                return null;
            }
        };
        Deencapsulation.invoke(scheduleProcessorTask,
                "getS3FileContent",
                new Class[]{String.class, String.class},
                bucket, file);
    }

    @Test
    public void testGetEnvelopeCode() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        MetaData metaData = mapper.readValue(message.getBody(), MetaData.class);
        Map<String, String> projections = metaData.getProjections();
        String actualValue = Deencapsulation.invoke(scheduleProcessorTask,
                "getEnvelopeCode",
                new Class[]{Map.class},
                projections);
        assertEquals(envelopeCode, actualValue);
    }

    @Test(expected = NullPointerException.class)
    public void testGetEnvelopeCodeNoFormat() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        String noFormatMessage = message.getBody().replaceAll("\"formatId\":\"58\",\n", "");
        MetaData metaData = mapper.readValue(noFormatMessage, MetaData.class);
        Map<String, String> projections = metaData.getProjections();
        Deencapsulation.invoke(scheduleProcessorTask,
                "getEnvelopeCode",
                new Class[]{Map.class},
                projections);
    }

    @Test(expected = NullPointerException.class)
    public void testGetEnvelopeCodeNoEnvelope() throws Exception {
        format.setEnvelopeCode(null);
        ObjectMapper mapper = new ObjectMapper();
        String noFormatMessage = message.getBody().replaceAll("\"formatId\":\"58\",\n", "");
        MetaData metaData = mapper.readValue(noFormatMessage, MetaData.class);
        Map<String, String> projections = metaData.getProjections();
        Deencapsulation.invoke(scheduleProcessorTask,
                "getEnvelopeCode",
                new Class[]{Map.class},
                projections);
    }
    @Test
    public void testGetPickupFilename() throws Exception {
        String expectedFile = "ftppath/ftpfile.edi";
        ObjectMapper mapper = new ObjectMapper();
        MetaData metaData = mapper.readValue(message.getBody(), MetaData.class);
        Map<String, String> projections = metaData.getProjections();
        String actualFile = Deencapsulation.invoke(scheduleProcessorTask,
                "getPickupFilename",
                new Class[]{Map.class},
                projections);
        assertEquals(expectedFile, actualFile);
    }
}
