package com.inttra.mercury.oceanschedules.process.loader.tasks;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEventHandler;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.EventLogger;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.listener.model.SNSNotification;
import com.inttra.mercury.oceanschedules.process.loader.ModelHelper;
import com.inttra.mercury.oceanschedules.process.loader.config.OceanSchedulesLoaderConfig;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import mockit.Deencapsulation;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(JMockit.class)
public class OceanScheduleLoaderTaskTest {
    private final static ObjectMapper OBJECT_MAPPER = ObjectMapperUtil.getDefaultMapper();

    @Mocked
    private OceanSchedulesLoaderConfig config;

    @Mocked
    private TransshipmentAndUploadTask processor;

    @Mocked
    private EventLogger eventLogger;

    @Mocked
    private ExceptionEventHandler exceptionEventHandler;

    private OceanScheduleLoaderTask task;

    private String metaData;

    @Before
    public void setup() {
        task = new OceanScheduleLoaderTask(config, processor, exceptionEventHandler, eventLogger);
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
    }

    /**
     * Test new Instance
     */
    @Test
    public void testNewInstance() {

        OceanSchedulesLoaderConfig actualConfig = Deencapsulation.getField(
                task,
                "oceanSchedulesLoaderConfig");
        assertEquals(config, actualConfig);

        TransshipmentAndUploadTask actualProcessor = Deencapsulation.getField(
                task,
                "transshipmentAndUploadTask");
        assertEquals(processor, actualProcessor);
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
    public void testValidMetaData() throws IOException {
        SNSNotification snsNotification = new SNSNotification();
        snsNotification.setMessage(metaData);
        String sqsMessageBody = OBJECT_MAPPER.writeValueAsString(snsNotification);
        Message message = new Message();
        message.setBody(sqsMessageBody);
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
     * Test process - TransshipmentAndUploadTask failure
     */
    @Test
    public void testProcessFailedTransshipmentAndUploadTask() {
        String errorMsg = "This is a mocked error";
        new MockUp<TransshipmentAndUploadTask>() {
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
     * Test process - TransshipmentAndUploadTask passed
     */
    @Test
    public void testProcessPassedTransshipmentAndUploadTask() {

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
}
