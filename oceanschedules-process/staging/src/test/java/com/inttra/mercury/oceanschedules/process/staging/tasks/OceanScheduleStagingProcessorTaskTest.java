package com.inttra.mercury.oceanschedules.process.staging.tasks;

import com.amazonaws.services.sqs.model.Message;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEventHandler;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.EventLogger;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.staging.ModelHelper;
import com.inttra.mercury.oceanschedules.process.staging.config.OceanSchedulesLoaderConfig;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import mockit.Verifications;
import mockit.integration.junit4.JMockit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(JMockit.class)
public class OceanScheduleStagingProcessorTaskTest {

    @Mocked
    private SQSClient sqsClient;

    @Mocked
    private OceanSchedulesLoaderConfig config;

    @Mocked
    private StagedPortPairProcessor stagedPortPairProcessor;

    @Mocked
    private EventLogger eventLogger;

    @Mocked
    private DeltaProcessor deltaProcessor;

    @Mocked
    private ExceptionEventHandler exceptionEventHandler;

    private OceanScheduleStagingProcessorTask task;

    private String metaData;

    private String snsBody;

    @Before
    public void setup() {
        task = new OceanScheduleStagingProcessorTask(sqsClient, config, stagedPortPairProcessor, eventLogger, exceptionEventHandler, deltaProcessor);
        metaData = "{  \n" +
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
                "      \"formatId\":\"58\",\n" +
                "      \"scac\":\"HLCU\",\n" +
                "      \"mftId\":\"CA2000\",\n" +
                "      \"s3EventCreationTime\":\"2018-03-01 03:40:04.06\",\n" +
                "      \"dispatcherStartRunTime\":\"2018-02-28 22:39:58.91\",\n" +
                "      \"contextCode\":\"publishSchedule\",\n" +
                "      \"ediId\":\"CA2000\",\n" +
                "      \"structuralValidationForFormatDisabled\":\"true\",\n" +
                "      \"integrationProfileId\":\"2\",\n" +
                "      \"integrationProfileFormatId\":\"7\"\n" +
                "   }\n" +
                "}";
        snsBody = "{\n" +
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
                "}";
    }

    /**
     * Test new Instance
     */
    @Test
    public void testNewInstance() {
        SQSClient actualSQS = Deencapsulation.getField(
                task,
                "sqsClient");
        assertEquals(sqsClient, actualSQS);

        OceanSchedulesLoaderConfig actualConfig = Deencapsulation.getField(
                task,
                "oceanSchedulesLoaderConfig");
        assertEquals(config, actualConfig);

        StagedPortPairProcessor actualProcessor = Deencapsulation.getField(
                task,
                "stagedPortPairProcessor");
        assertEquals(stagedPortPairProcessor, actualProcessor);

        EventLogger actualEventLogger = Deencapsulation.getField(
                task,
                "eventLogger"
        );
        assertEquals(eventLogger, actualEventLogger);
    }

    /**
     * Test null message list
     */
    @Test(expected = NullPointerException.class)
    public void testNullMessageList() {

        Deencapsulation.invoke(
                task,
                "getMessage",
                new Class<?>[]{List.class},
                (Object) null
        );
    }

    /**
     * Test empty message list
     */
    @Test(expected = NullPointerException.class)
    public void testEmptyMessageList() {

        List<Message> messages = new ArrayList<>();
        Deencapsulation.invoke(
                task,
                "getMessage",
                new Class<?>[]{List.class},
                messages
        );
    }

    /**
     * Test null message in message list
     */
    @Test(expected = NullPointerException.class)
    public void testNullMessageMessageList() {

        List<Message> messages = new ArrayList<>();
        messages.add(null);
        Deencapsulation.invoke(
                task,
                "getMessage",
                new Class<?>[]{List.class},
                messages
        );
    }

    /**
     * Test valid message list
     */
    @Test
    public void testValidMessageList() {

        List<Message> messages = new ArrayList<>();
        Message message = new Message();
        messages.add(message);

        Message actualMessage = Deencapsulation.invoke(
                task,
                "getMessage",
                new Class<?>[]{List.class},
                messages
        );
        assertEquals(message, actualMessage);
    }

    /**
     * Test get metaData - no value
     */
    @Test(expected = NullPointerException.class)
    public void testNoMetaData() {

        Message message = new Message();
        Deencapsulation.invoke(
                task,
                "getMetaData",
                new Class<?>[]{Message.class},
                message
        );
    }

    /**
     * Test get metaData - invalid data
     */
    @Test(expected = IOException.class)
    public void testBadMetaData() {

        Message message = new Message();
        message.setBody("this will not work");
        Deencapsulation.invoke(
                task,
                "getMetaData",
                new Class<?>[]{Message.class},
                message
        );
    }

    /**
     * Test get metaData - valid data
     */
    @Test
    public void testValidMetaData() {

        Message message = new Message();
        message.setBody(metaData);
        MetaData actualMetaData = Deencapsulation.invoke(
                task,
                "getMetaData",
                new Class<?>[]{Message.class},
                message
        );
        assertEquals("f6de168c-4e70-4bdb-bf6b-ffcdc0b61cac", actualMetaData.getWorkflowId());
    }

    /**
     * Test get messageId from metaData - no id
     */
    @Test(expected = NullPointerException.class)
    public void testNoMessageIdFromMetaData() throws IOException {

        MetaData metaDataObj = ModelHelper.OBJECT_MAPPER.readValue(metaData.replace("messageId", "noMessageId"), MetaData.class);
        Deencapsulation.invoke(
                task,
                "getMessageId",
                new Class<?>[]{MetaData.class},
                metaDataObj
        );
    }

    /**
     * Test get messageId from metaData - valid id
     */
    @Test
    public void testValidMessageIdFromMetaData() throws IOException {

        MetaData metaDataObj = ModelHelper.OBJECT_MAPPER.readValue(metaData, MetaData.class);
        String actualMessageId = Deencapsulation.invoke(
                task,
                "getMessageId",
                new Class<?>[]{MetaData.class},
                metaDataObj
        );
        assertEquals(actualMessageId, metaDataObj.getMessageId());
    }

    /**
     * Test get getScacCode from metaData - no projection
     */
    @Test(expected = NullPointerException.class)
    public void testNoProjectionsFromMetaData() throws IOException {

        MetaData metaDataObj = ModelHelper.OBJECT_MAPPER.readValue(metaData.replace("projections", "noProjections"), MetaData.class);
        Deencapsulation.invoke(
                task,
                "getScac",
                new Class<?>[]{Map.class, String.class},
                metaDataObj.getProjections(),
                "id"
        );
    }

    /**
     * Test get getScacCode from metaData - projection, no scac code
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNoScacCodeFromMetaData() throws IOException {

        MetaData metaDataObj = ModelHelper.OBJECT_MAPPER.readValue(metaData.replace("scac", "noScac"), MetaData.class);
        Deencapsulation.invoke(
                task,
                "getScac",
                new Class<?>[]{Map.class, String.class},
                metaDataObj.getProjections(),
                "id"
        );
    }

    /**
     * Test get getScacCode from metaData - valid scac code
     */
    @Test
    public void testValidScacCodeFromMetaData() throws IOException {

        MetaData metaDataObj = ModelHelper.OBJECT_MAPPER.readValue(metaData, MetaData.class);
        String actualScac = Deencapsulation.invoke(
                task,
                "getScac",
                new Class<?>[]{Map.class, String.class},
                metaDataObj.getProjections(),
                "id"
        );
        assertEquals(actualScac, metaDataObj.getProjections().get("scac"));
    }

    /**
     * Test process - StagedPortPairProcessor failure
     */
    @Test
    public void testProcessFailedStagedPortPairProcessor() {
        String errorMsg = "This is a mocked error";
        new MockUp<StagedPortPairProcessor>() {
            @Mock
            public void process(String scac) throws Exception {
                throw new Exception(errorMsg);
            }
        };

        new MockUp<InformationLogger>() {
            @Mock
            String saveToS3(String bucket, String folder, boolean clearList) {
                return "key";
            }
        };

        List<Message> messages = new ArrayList<>();
        Message message = new Message();
        message.setBody(metaData);
        messages.add(message);
        try {
            task.process(messages);
        } catch (Exception e) {
            assertTrue(e.getMessage().contains(errorMsg));
        }
    }

    /**
     * Test process - StagedPortPairProcessor passed
     */
    @Test
    public void testProcessPassedStagedPortPairProcessor() {
        new MockUp<StagedPortPairProcessor>() {
            @Mock
            public void process(String scac) throws Exception {
            }
        };

        new MockUp<InformationLogger>() {
            @Mock
            String saveToS3(String bucket, String folder, boolean clearList) {
                return "key";
            }
        };

        List<Message> messages = new ArrayList<>();
        Message message = new Message();
        message.setBody(metaData);
        messages.add(message);
        task.process(messages);
    }

    /**
     * Test sendOsLoaderMessage - failed SQS submission
     */
    @Test(expected = Exception.class)
    public void testSendOsLoaderMessageFailed() throws IOException {

        MetaData metaDataObj = ModelHelper.OBJECT_MAPPER.readValue(metaData, MetaData.class);
        new Expectations() {
            {
                sqsClient.sendMessage(anyString, anyString);
                result = new Exception("fake error");
            }
        };

        Deencapsulation.invoke(
                task,
                "sendOsLoaderMessage",
                new Class<?>[]{MetaData.class},
                metaDataObj
        );
    }

    /**
     * Test sendOsLoaderMessage - failed SQS submission
     */
    @Test
    public void testSendOsLoaderMessagePassed() throws IOException {

        MetaData metaDataObj = ModelHelper.OBJECT_MAPPER.readValue(metaData, MetaData.class);

        Deencapsulation.invoke(
                task,
                "sendOsLoaderMessage",
                new Class<?>[]{MetaData.class},
                metaDataObj
        );
        new Verifications() {
            {
                sqsClient.sendMessage(anyString, anyString);
                times = 1;
            }
        };

    }
}
