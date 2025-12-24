package com.inttra.mercury.oceanschedules.process.inbound;

import com.amazonaws.services.sqs.model.Message;
import com.google.common.collect.Lists;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.config.BaseAWSConfig;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEvent;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEventHandler;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.EventLogger;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.networkservices.format.FormatServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.format.model.Format;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.inbound.config.OceanSchedulesInboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.inbound.tasks.InboundScheduleGenerator;
import com.inttra.mercury.oceanschedules.process.inbound.tasks.PortPairGenerator;
import com.inttra.mercury.oceanschedules.process.inbound.tasks.ScheduleProcessorTask;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ScheduleProcessTaskTest {

    private ScheduleProcessorTask scheduleProcessorTask;
    private Message message;

    @Mock
    private InboundScheduleGenerator inboundScheduleGenerator;

    @Mock
    private ExceptionEventHandler exceptionEventHandler;

    @Mock
    private S3WorkspaceService s3WorkspaceService;

    @Mock
    private PortPairGenerator portPairGenerator;

    @Mock
    private FormatServiceImpl formatServiceImpl;

    @Mock
    private EventLogger eventLogger;

    @Mock
    private OceanSchedulesInboundProcessorConfiguration config;

    @Mock
    private InformationLogger informationLogger;

    @Mock
    private BaseAWSConfig baseAWSConfig;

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
    @BeforeEach
    public void setUp() throws IOException {
        format.setEnvelopeCode(envelopeCode);
        
        Mockito.lenient().when(informationLogger.saveToS3(anyString(), anyString(), any(Boolean.class))).thenReturn("key");
        Mockito.lenient().when(formatServiceImpl.findFormat(anyString())).thenReturn(Optional.of(format));
        Mockito.lenient().when(config.getAwsConfig()).thenReturn(baseAWSConfig);
        Mockito.lenient().when(baseAWSConfig.getInQueueUrl()).thenReturn("test-queue-url");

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
        Mockito.lenient().when(s3WorkspaceService.getContent(anyString(), anyString())).thenReturn(s3Content);
        System.out.println("testProcessSuccess");
        format.setEnvelopeCode("EDIFACT");
        Mockito.lenient().when(informationLogger.closeReportAndSaveToS3(anyString(), anyString())).thenReturn("s3File");
        scheduleProcessorTask.process(Lists.newArrayList(message));
    }

    @Test
    public void testProcessFailure() {
        System.out.println("testProcessFailure");
        message.setBody("");
        scheduleProcessorTask.process(Lists.newArrayList(message));
        // Verify that exception handler was called
        Mockito.verify(exceptionEventHandler).handle(any(ExceptionEvent.class));
    }

    /**
     * Test ANSI input
     *
     * @throws Exception
     */
    @Test
    public void testProcessSuccessAnsi() throws Exception {
        Mockito.lenient().when(s3WorkspaceService.getContent(anyString(), anyString())).thenReturn(simpleAnsiContent);
        Mockito.lenient().when(informationLogger.closeReportAndSaveToS3(anyString(), anyString())).thenReturn("s3File");
        format.setEnvelopeCode("ANSI");
        scheduleProcessorTask.process(Lists.newArrayList(message));
    }

    /**
     * Test getLogPath 
     *
     */
    @Test
    public void testGetLogPath() throws Exception {
        String processDate = LocalDate.now().format(ObjectMapperUtil.UTC_DATE_FORMATTER);
        String logPath = "os/logs/inbound";
        MetaData metaData = ObjectMapperUtil.fromJsonString(message.getBody(), MetaData.class);
        String expectedPath = logPath + "/" + processDate + "/CA2000";
        Map<String, String> projections = metaData.getProjections();
        
        Method getLogPathMethod = ScheduleProcessorTask.class.getDeclaredMethod("getLogPath", Map.class, String.class, String.class);
        getLogPathMethod.setAccessible(true);
        String actualPath = (String) getLogPathMethod.invoke(scheduleProcessorTask, projections, processDate, logPath);
        assertEquals(expectedPath, actualPath);
    }

    @Test
    public void testGetLogPathNoDate() throws Exception {
        String logPath = "os/logs/inbound";
        MetaData metaData = ObjectMapperUtil.fromJsonString(message.getBody(), MetaData.class);
        String expectedPath = logPath + "/CA2000";
        Map<String, String> projections = metaData.getProjections();
        
        Method getLogPathMethod = ScheduleProcessorTask.class.getDeclaredMethod("getLogPath", Map.class, String.class, String.class);
        getLogPathMethod.setAccessible(true);
        String actualPath = (String) getLogPathMethod.invoke(scheduleProcessorTask, projections, "", logPath);
        assertEquals(expectedPath, actualPath);
    }

    @Test
    public void testGetLogPathNoEdi() throws Exception {
        String processDate = LocalDate.now().format(ObjectMapperUtil.UTC_DATE_FORMATTER);
        String logPath = "os/logs/inbound";
        String noEdiMessage = message.getBody().replaceAll("\"ediId\":\"CA2000\",\n", "");
        MetaData metaData = ObjectMapperUtil.fromJsonString(noEdiMessage, MetaData.class);
        String expectedPath = logPath + "/" + processDate;
        Map<String, String> projections = metaData.getProjections();
        
        Method getLogPathMethod = ScheduleProcessorTask.class.getDeclaredMethod("getLogPath", Map.class, String.class, String.class);
        getLogPathMethod.setAccessible(true);
        String actualPath = (String) getLogPathMethod.invoke(scheduleProcessorTask, projections, processDate, logPath);
        assertEquals(expectedPath, actualPath);
    }

    @Test
    public void testGetFileName() throws Exception {
        String expectedFile = "rudra-test/oneTransFileForTest.txt";
        MetaData metaData = ObjectMapperUtil.fromJsonString(message.getBody(), MetaData.class);
        Map<String, String> projections = metaData.getProjections();
        
        Method getFileNameMethod = ScheduleProcessorTask.class.getDeclaredMethod("getFileName", MetaData.class, Map.class);
        getFileNameMethod.setAccessible(true);
        String actualFile = (String) getFileNameMethod.invoke(scheduleProcessorTask, metaData, projections);
        assertEquals(expectedFile, actualFile);
    }

    @Test
    public void testGetFileNameWithError() throws Exception {
        String expectedFile = "failureFileName.json";
        String messageWithError = message.getBody().replaceAll("\"exitStatus\":\"success\"", "\"exitStatus\":\"failure\"");
        MetaData metaData = ObjectMapperUtil.fromJsonString(messageWithError, MetaData.class);
        Map<String, String> projections = metaData.getProjections();
        
        Method getFileNameMethod = ScheduleProcessorTask.class.getDeclaredMethod("getFileName", MetaData.class, Map.class);
        getFileNameMethod.setAccessible(true);
        String actualFile = (String) getFileNameMethod.invoke(scheduleProcessorTask, metaData, projections);
        assertEquals(expectedFile, actualFile);
    }

    @Test
    public void testGetFileNameNoFIleName() throws Exception {
        String messageNoFile = message.getBody().replaceAll("rudra-test/oneTransFileForTest.txt", "");
        MetaData metaData = ObjectMapperUtil.fromJsonString(messageNoFile, MetaData.class);
        Map<String, String> projections = metaData.getProjections();
        
        Method getFileNameMethod = ScheduleProcessorTask.class.getDeclaredMethod("getFileName", MetaData.class, Map.class);
        getFileNameMethod.setAccessible(true);
        
        assertThrows(Exception.class, () -> {
            try {
                getFileNameMethod.invoke(scheduleProcessorTask, metaData, projections);
            } catch (java.lang.reflect.InvocationTargetException e) {
                if (e.getCause() instanceof NullPointerException) {
                    throw (NullPointerException) e.getCause();
                }
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    public void testGetS3FileContent() throws Exception {
        String bucket = "bucket";
        String file = "rudra-test/oneTransFileForTest.txt";
        when(s3WorkspaceService.getContent(bucket, file)).thenReturn(s3Content);
        
        Method getS3FileContentMethod = ScheduleProcessorTask.class.getDeclaredMethod("getS3FileContent", String.class, String.class);
        getS3FileContentMethod.setAccessible(true);
        String actualContents = (String) getS3FileContentMethod.invoke(scheduleProcessorTask, bucket, file);
        assertEquals(s3Content, actualContents);
    }

    @Test
    public void testGetS3FileContentNoContent() throws Exception {
        String bucket = "bucket";
        String file = "rudra-test/oneTransFileForTest.txt";
        when(s3WorkspaceService.getContent(bucket, file)).thenReturn(null);
        
        Method getS3FileContentMethod = ScheduleProcessorTask.class.getDeclaredMethod("getS3FileContent", String.class, String.class);
        getS3FileContentMethod.setAccessible(true);
        
        assertThrows(Exception.class, () -> {
            try {
                getS3FileContentMethod.invoke(scheduleProcessorTask, bucket, file);
            } catch (java.lang.reflect.InvocationTargetException e) {
                if (e.getCause() instanceof NullPointerException) {
                    throw (NullPointerException) e.getCause();
                }
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    public void testGetEnvelopeCode() throws Exception {
        MetaData metaData = ObjectMapperUtil.fromJsonString(message.getBody(), MetaData.class);
        Map<String, String> projections = metaData.getProjections();
        
        Method getEnvelopeCodeMethod = ScheduleProcessorTask.class.getDeclaredMethod("getEnvelopeCode", Map.class);
        getEnvelopeCodeMethod.setAccessible(true);
        String actualValue = (String) getEnvelopeCodeMethod.invoke(scheduleProcessorTask, projections);
        assertEquals(envelopeCode, actualValue);
    }

    @Test
    public void testGetEnvelopeCodeNoFormat() throws Exception {
        String noFormatMessage = message.getBody().replaceAll("\"formatId\":\"58\",\n", "");
        MetaData metaData = ObjectMapperUtil.fromJsonString(noFormatMessage, MetaData.class);
        Map<String, String> projections = metaData.getProjections();
        
        Method getEnvelopeCodeMethod = ScheduleProcessorTask.class.getDeclaredMethod("getEnvelopeCode", Map.class);
        getEnvelopeCodeMethod.setAccessible(true);
        
        assertThrows(Exception.class, () -> {
            try {
                getEnvelopeCodeMethod.invoke(scheduleProcessorTask, projections);
            } catch (java.lang.reflect.InvocationTargetException e) {
                if (e.getCause() instanceof NullPointerException) {
                    throw (NullPointerException) e.getCause();
                }
                throw new RuntimeException(e);
            }
        });
    }

    @Test
    public void testGetEnvelopeCodeNoEnvelope() throws Exception {
        format.setEnvelopeCode(null);
        String noFormatMessage = message.getBody().replaceAll("\"formatId\":\"58\",\n", "");
        MetaData metaData = ObjectMapperUtil.fromJsonString(noFormatMessage, MetaData.class);
        Map<String, String> projections = metaData.getProjections();
        
        Method getEnvelopeCodeMethod = ScheduleProcessorTask.class.getDeclaredMethod("getEnvelopeCode", Map.class);
        getEnvelopeCodeMethod.setAccessible(true);
        
        assertThrows(Exception.class, () -> {
            try {
                getEnvelopeCodeMethod.invoke(scheduleProcessorTask, projections);
            } catch (java.lang.reflect.InvocationTargetException e) {
                if (e.getCause() instanceof NullPointerException) {
                    throw (NullPointerException) e.getCause();
                }
                throw new RuntimeException(e);
            }
        });
    }
    @Test
    public void testGetPickupFilename() throws Exception {
        String expectedFile = "ftppath/ftpfile.edi";
        MetaData metaData = ObjectMapperUtil.fromJsonString(message.getBody(), MetaData.class);
        Map<String, String> projections = metaData.getProjections();
        
        Method getPickupFilenameMethod = ScheduleProcessorTask.class.getDeclaredMethod("getPickupFilename", Map.class);
        getPickupFilenameMethod.setAccessible(true);
        String actualFile = (String) getPickupFilenameMethod.invoke(scheduleProcessorTask, projections);
        assertEquals(expectedFile, actualFile);
    }
}
