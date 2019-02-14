package com.inttra.mercury.oceanschedules.process.outbound;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEventHandler;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.EventLogger;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.listener.model.SNSNotification;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.outbound.config.S3Config;
import com.inttra.mercury.oceanschedules.process.outbound.service.ExportService;
import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 *
 *
 */
@RunWith(JMockit.class)
public class OutboundProcessorTaskTest {
    private final static String SOURCE_DATE = "sourceDate";
    protected final static ObjectMapper OBJECT_MAPPER = ObjectMapperUtil.getDefaultMapper();
    private OutboundProcessorTask outboundProcessorTask;
    @Mocked ExportService oceanSchedulesOutboundProcess;
    @Mocked S3WorkspaceService s3WorkspaceService;
    @Mocked OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration;
    @Mocked ExceptionEventHandler exceptionEventHandler;
    @Mocked EventLogger eventLogger;
    @Mocked InformationLogger informationLogger;


    @Before
    public void setUp() throws Exception {
        String s3Path = "folder/";
        String s3Bucket = "bucket";
        S3Config s3Config = new S3Config();
        s3Config.setS3InputPath(s3Path);
        s3Config.setS3Bucket(s3Bucket);
        oceanSchedulesOutboundProcessorConfiguration.setS3Config(s3Config);

        outboundProcessorTask = new OutboundProcessorTask(oceanSchedulesOutboundProcess,
                s3WorkspaceService,
                oceanSchedulesOutboundProcessorConfiguration,
                exceptionEventHandler,
                eventLogger,
                informationLogger);
    }

    /**
     * Test of process method, of class OutboundProcessorTask.
     * null list
     */
    @Test(expected = NullPointerException.class)
    public void testProcessNullList() {
        System.out.println("testProcessNullMessageList");
        OutboundProcessorTask scheduleProcesorTask = new OutboundProcessorTask(null, null, null, null, null, null);
        scheduleProcesorTask.process(null);
    }

    /**
     * Test of process method, of class OutboundProcessorTask.
     * empty list
     */
    @Test
    public void testProcessEmptyList() {
        System.out.println("testProcessEmptyList");
        OutboundProcessorTask scheduleProcesorTask = new OutboundProcessorTask(null, null, null, null, null, null);
        scheduleProcesorTask.process(new ArrayList<>());
    }

    @Test
    public void testSNSMessage() throws Exception {
        System.out.println("testSNSMessage");
        Message message = new Message();
        message.setBody("{\n" +
                "  \"Type\" : \"Notification\",\n" +
                "  \"MessageId\" : \"a87b27cd-4198-5a09-b0cb-7434597d3b6b\",\n" +
                "  \"TopicArn\" : \"arn:aws:sns:us-east-1:081020446316:inttra_int_sns_start_osng_loader\",\n" +
                "  \"Subject\" : \"os-Outbound\",\n" +
                "  \"Message\" : \"{  \\n  \\\"messageId\\\":\\\"25\\\",\\n  \\\"workflowId\\\":\\\"f6de168c-4e70-4bdb-bf6b-ffcdc0b61cac\\\",\\n  \\\"rootWorkflowId\\\":\\\"rudra-test\\\",\\n  \\\"parentWorkflowId\\\":\\\"2337736c-f65c-45ac-85ef-9a09e7debf3a\\\",\\n  \\\"bucket\\\":\\\"inttra-int-workspace\\\",\\n  \\\"fileName\\\":\\\"rudra-test/oneTransFileForTest.txt\\\",\\n  \\\"component\\\":\\\"router\\\",\\n  \\\"exitStatus\\\":\\\"success\\\",\\n  \\\"timestamp\\\":\\\"2018-03-01 03:40:02.75\\\",\\n  \\\"projections\\\":{  \\n     \\\"processDate\\\": \\\"2018-08-08\\\",\\n     \\\"scac\\\": \\\"test\\\"\\n  }\\n}\",\n" +
                "  \"Timestamp\" : \"2018-08-23T20:18:45.180Z\",\n" +
                "  \"SignatureVersion\" : \"1\",\n" +
                "  \"Signature\" : \"Osn6z8CK62qYM2SFOVHmu7yWmWEMPiTHPYI1LO+21gmDY045Warq26rUKQ3lH5X5COmWj7T52rYtoSn8+xd9Jr6e707qQrF7Hff7ZtJRBoHyVK5Tw5IkcCY8ZbcP3vmgMDouiTvgWN2lrMjvN1x8aKOvcA/PyHXxZpo9th3d4gCKo4bsGW9zqPju63yj9MWEjrBODb+7WHUd+FjtniSyEfdwxINRAw8JXCUw9ckDhs9BCvxaENzanJD3wHZt4WWkgaeVXilHjeC4mDxww51LCBUKHxobxfQziZiqSUc5UbsUNu2fjmJ4J/z/GTnCDYTQQg8XEKrtMoeFSfvoYZ3E0A==\",\n" +
                "  \"SigningCertURL\" : \"https://sns.us-east-1.amazonaws.com/SimpleNotificationService-eaea6120e66ea12e88dcd8bcbddca752.pem\",\n" +
                "  \"UnsubscribeURL\" : \"https://sns.us-east-1.amazonaws.com/?Action=Unsubscribe&SubscriptionArn=arn:aws:sns:us-east-1:081020446316:inttra_int_sns_start_osng_loader:76c92586-6a01-41f0-b04b-c76ead6e5c01\"\n" +
                "}");
        SNSNotification snsNotification = OBJECT_MAPPER.readValue(message.getBody(), SNSNotification.class);
        MetaData metaData = OBJECT_MAPPER.readValue(snsNotification.getMessage(), MetaData.class);
        Assert.assertEquals("Expect messageId to be 25", "25", metaData.getMessageId());
    }

    @Test(expected = NullPointerException.class)
    public void testSNSMessageBodyFailure() throws Exception {
        System.out.println("testSNSMessageBodyFailure");
        Message message = new Message();
        SNSNotification snsNotification = OBJECT_MAPPER.readValue(message.getBody(), SNSNotification.class);
        MetaData metaData = OBJECT_MAPPER.readValue(snsNotification.getMessage(), MetaData.class);
    }

    @Test(expected = NullPointerException.class)
    public void testSNSMessageFailure() throws Exception {
        System.out.println("testSNSMessageFailure");
        Message message = new Message();
        message.setBody("{\n" +
                "  \"Type\" : \"Notification\",\n" +
                "  \"MessageId\" : \"a87b27cd-4198-5a09-b0cb-7434597d3b6b\",\n" +
                "  \"TopicArn\" : \"arn:aws:sns:us-east-1:081020446316:inttra_int_sns_start_osng_loader\",\n" +
                "  \"Subject\" : \"os-Outbound\",\n" +
                "  \"Timestamp\" : \"2018-08-23T20:18:45.180Z\",\n" +
                "  \"SignatureVersion\" : \"1\",\n" +
                "  \"Signature\" : \"Osn6z8CK62qYM2SFOVHmu7yWmWEMPiTHPYI1LO+21gmDY045Warq26rUKQ3lH5X5COmWj7T52rYtoSn8+xd9Jr6e707qQrF7Hff7ZtJRBoHyVK5Tw5IkcCY8ZbcP3vmgMDouiTvgWN2lrMjvN1x8aKOvcA/PyHXxZpo9th3d4gCKo4bsGW9zqPju63yj9MWEjrBODb+7WHUd+FjtniSyEfdwxINRAw8JXCUw9ckDhs9BCvxaENzanJD3wHZt4WWkgaeVXilHjeC4mDxww51LCBUKHxobxfQziZiqSUc5UbsUNu2fjmJ4J/z/GTnCDYTQQg8XEKrtMoeFSfvoYZ3E0A==\",\n" +
                "  \"SigningCertURL\" : \"https://sns.us-east-1.amazonaws.com/SimpleNotificationService-eaea6120e66ea12e88dcd8bcbddca752.pem\",\n" +
                "  \"UnsubscribeURL\" : \"https://sns.us-east-1.amazonaws.com/?Action=Unsubscribe&SubscriptionArn=arn:aws:sns:us-east-1:081020446316:inttra_int_sns_start_osng_loader:76c92586-6a01-41f0-b04b-c76ead6e5c01\"\n" +
                "}");
        SNSNotification snsNotification = OBJECT_MAPPER.readValue(message.getBody(), SNSNotification.class);
        MetaData metaData = OBJECT_MAPPER.readValue(snsNotification.getMessage(), MetaData.class);
    }


    @Test
    public void testExtractSourceDateNoValue() throws Exception {
        MetaData metaData = getMetaDate();
        Map<String, String> projections = metaData.getProjections();
        projections.remove(SOURCE_DATE);
        String processDate = "2018-12-12";
        String sourceDate = Deencapsulation.invoke(outboundProcessorTask,
                "extractSourceDate",
                new Class[]{Map.class, String.class},
                projections, processDate);
        Assert.assertEquals(processDate, sourceDate);
    }

    @Test
    public void testExtractSourceDateHasValue() throws Exception {
        MetaData metaData = getMetaDate();
        Map<String, String> projections = metaData.getProjections();
        String processDate = projections.get(SOURCE_DATE);
        String sourceDate = Deencapsulation.invoke(outboundProcessorTask,
                "extractSourceDate",
                new Class[]{Map.class, String.class},
                projections, processDate);
        Assert.assertEquals(processDate, sourceDate);
    }

    @Test
    public void testGetFolderForFullDatasetSameDate() throws Exception {
        LocalDate maxDate = LocalDate.of(2018,12,12);
        String scac = "SCAC";
        String expectedDate = "2018-12-12";
        List<String> subFolders = Arrays.asList("s3path/SCAC/2018-11-11", "s3path/SCAC/" + expectedDate);

        new Expectations() {{
            s3WorkspaceService.listSubFolders(anyString, anyString);
            result = subFolders;
        }};
        String fullFolderDate = Deencapsulation.invoke(outboundProcessorTask,
                "getFolderForFullDataset",
                new Class[]{LocalDate.class, String.class},
                maxDate, scac);
        Assert.assertEquals(expectedDate, fullFolderDate);
    }

    @Test
    public void testGetFolderForFullDatasetOldDate() throws Exception {
        LocalDate maxDate = LocalDate.of(2018,11,11);
        String scac = "SCAC";
        String expectedDate = "2018-11-11";
        List<String> subFolders = Arrays.asList("s3path/SCAC/2018-12-12", "s3path/SCAC/" + expectedDate);

        new Expectations() {{
            s3WorkspaceService.listSubFolders(anyString, anyString);
            result = subFolders;
        }};
        String fullFolderDate = Deencapsulation.invoke(outboundProcessorTask,
                "getFolderForFullDataset",
                new Class[]{LocalDate.class, String.class},
                maxDate, scac);
        Assert.assertEquals(expectedDate, fullFolderDate);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetFolderForFullDatasetNoDateFound() throws Exception {
        LocalDate maxDate = LocalDate.of(2018,10,10);
        String scac = "SCAC";
        String expectedDate = "2018-11-11";
        List<String> subFolders = Arrays.asList("s3path/SCAC/2018-12-12", "s3path/SCAC/" + expectedDate);

        new Expectations() {{
            s3WorkspaceService.listSubFolders(anyString, anyString);
            result = subFolders;
        }};
        Deencapsulation.invoke(outboundProcessorTask,
                "getFolderForFullDataset",
                new Class[]{LocalDate.class, String.class},
                maxDate, scac);
    }

    @Test
    public void testGetFolderForDeltaDatasetSameDate() throws Exception {
        LocalDate maxDate = LocalDate.of(2018,12,12);
        String scac = "SCAC";
        String expectedDate = "2018-12-12";
        List<String> subFolders = Arrays.asList("s3path/SCAC/2018-11-11", "s3path/SCAC/" + expectedDate);

        new Expectations() {{
            s3WorkspaceService.listSubFolders(anyString, anyString);
            result = subFolders;
        }};
        String deltaFolderDate = Deencapsulation.invoke(outboundProcessorTask,
                "getFolderForDeltaDataset",
                new Class[]{LocalDate.class, String.class},
                maxDate, scac);
        Assert.assertEquals(expectedDate, deltaFolderDate);
    }

    @Test
    public void testGetFolderForDeltaDatasetOldDate() throws Exception {
        LocalDate maxDate = LocalDate.of(2018,11,11);
        String scac = "SCAC";
        String expectedDate = "2018-11-11";
        List<String> subFolders = Arrays.asList("s3path/SCAC/2018-12-12", "s3path/SCAC/" + expectedDate);

        new Expectations() {{
            s3WorkspaceService.listSubFolders(anyString, anyString);
            result = subFolders;
        }};
        String deltaFolderDate = Deencapsulation.invoke(outboundProcessorTask,
                "getFolderForDeltaDataset",
                new Class[]{LocalDate.class, String.class},
                maxDate, scac);
        Assert.assertEquals(expectedDate, deltaFolderDate);
    }

    @Test
    public void testGetFolderForDeltaDatasetNoDateFound() throws Exception {
        LocalDate maxDate = LocalDate.of(2018,10,10);
        String scac = "SCAC";
        String expectedDate = "2018-11-11";
        List<String> subFolders = Arrays.asList("s3path/SCAC/2018-12-12", "s3path/SCAC/" + expectedDate);

        new Expectations() {{
            s3WorkspaceService.listSubFolders(anyString, anyString);
            result = subFolders;
        }};
        String deltaFolderDate = Deencapsulation.invoke(outboundProcessorTask,
                "getFolderForDeltaDataset",
                new Class[]{LocalDate.class, String.class},
                maxDate, scac);
        Assert.assertNull(deltaFolderDate);
    }


    @Test
    public void testGetSubFolderHasFolders() throws Exception {
        List<String> subFolders = Arrays.asList("s3path/SCAC/2018-12-12", "s3path/SCAC/2018-11-11");
        String s3Path = "s3path/SCAC/";
        new Expectations() {{
            s3WorkspaceService.listSubFolders(anyString, anyString);
            result = subFolders;
        }};
        List<String> expectedResults = Deencapsulation.invoke(outboundProcessorTask,
                "getSubFolder",
                new Class[]{String.class},
                s3Path);
        Assert.assertEquals(subFolders, expectedResults);
    }

    @Test
    public void testGetSubFolderNoFolders() throws Exception {
        List<String> subFolders = null;
        String s3Path = "s3path/SCAC/";
        new Expectations() {{
            s3WorkspaceService.listSubFolders(anyString, anyString);
            result = subFolders;
        }};
        List<String> actualSubFolders =Deencapsulation.invoke(outboundProcessorTask,
                "getSubFolder",
                new Class[]{String.class},
                s3Path);
        Assert.assertNull(actualSubFolders);
    }

    private MetaData getMetaDate() throws Exception {
        Message message = new Message();
        message.setBody("{\n" +
                "  \"Type\" : \"Notification\",\n" +
                "  \"MessageId\" : \"a87b27cd-4198-5a09-b0cb-7434597d3b6b\",\n" +
                "  \"TopicArn\" : \"arn:aws:sns:us-east-1:081020446316:inttra_int_sns_start_osng_loader\",\n" +
                "  \"Subject\" : \"os-Outbound\",\n" +
                "  \"Message\" : \"{  \\n  \\\"messageId\\\":\\\"25\\\",\\n  \\\"workflowId\\\":\\\"f6de168c-4e70-4bdb-bf6b-ffcdc0b61cac\\\",\\n  \\\"rootWorkflowId\\\":\\\"rudra-test\\\",\\n  \\\"parentWorkflowId\\\":\\\"2337736c-f65c-45ac-85ef-9a09e7debf3a\\\",\\n  \\\"bucket\\\":\\\"inttra-int-workspace\\\",\\n  \\\"fileName\\\":\\\"rudra-test/oneTransFileForTest.txt\\\",\\n  \\\"component\\\":\\\"router\\\",\\n  \\\"exitStatus\\\":\\\"success\\\",\\n  \\\"timestamp\\\":\\\"2018-03-01 03:40:02.75\\\",\\n  \\\"projections\\\":{  \\n     \\\"sourceDate\\\": \\\"2018-08-08\\\",\\n     \\\"scac\\\": \\\"test\\\"\\n  }\\n}\",\n" +
                "  \"Timestamp\" : \"2018-08-23T20:18:45.180Z\",\n" +
                "  \"SignatureVersion\" : \"1\",\n" +
                "  \"Signature\" : \"Osn6z8CK62qYM2SFOVHmu7yWmWEMPiTHPYI1LO+21gmDY045Warq26rUKQ3lH5X5COmWj7T52rYtoSn8+xd9Jr6e707qQrF7Hff7ZtJRBoHyVK5Tw5IkcCY8ZbcP3vmgMDouiTvgWN2lrMjvN1x8aKOvcA/PyHXxZpo9th3d4gCKo4bsGW9zqPju63yj9MWEjrBODb+7WHUd+FjtniSyEfdwxINRAw8JXCUw9ckDhs9BCvxaENzanJD3wHZt4WWkgaeVXilHjeC4mDxww51LCBUKHxobxfQziZiqSUc5UbsUNu2fjmJ4J/z/GTnCDYTQQg8XEKrtMoeFSfvoYZ3E0A==\",\n" +
                "  \"SigningCertURL\" : \"https://sns.us-east-1.amazonaws.com/SimpleNotificationService-eaea6120e66ea12e88dcd8bcbddca752.pem\",\n" +
                "  \"UnsubscribeURL\" : \"https://sns.us-east-1.amazonaws.com/?Action=Unsubscribe&SubscriptionArn=arn:aws:sns:us-east-1:081020446316:inttra_int_sns_start_osng_loader:76c92586-6a01-41f0-b04b-c76ead6e5c01\"\n" +
                "}");
        SNSNotification snsNotification = OBJECT_MAPPER.readValue(message.getBody(), SNSNotification.class);
        return OBJECT_MAPPER.readValue(snsNotification.getMessage(), MetaData.class);

    }

}
