package com.inttra.mercury.oceanschedules.process.loader.tasks;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.config.BaseAWSConfig;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.EventHandlerConfig;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEventHandler;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.EventLogger;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.model.Event;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.listener.model.SNSNotification;
import com.inttra.mercury.oceanschedules.process.loader.ModelHelper;
import com.inttra.mercury.oceanschedules.process.loader.config.ElasticSearchConfig;
import com.inttra.mercury.oceanschedules.process.loader.config.OceanSchedulesLoaderConfig;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.inttra.mercury.oceanschedules.process.loader.config.S3Config;
import com.inttra.mercury.oceanschedules.process.loader.config.SparkConfig;
import mockit.Capturing;
import mockit.Expectations;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import mockit.Verifications;
import mockit.internal.expectations.transformation.ExpectationsTransformer;
import org.junit.Before;
import org.junit.Test;
import org.slf4j.Logger;

public class OceanScheduleLoaderTaskTest {
    private final static ObjectMapper OBJECT_MAPPER = ObjectMapperUtil.getDefaultMapper();

    private OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;

    @Mocked
    private TransshipmentAndUploadTask transshipmentAndUploadTask;

    @Mocked
    private EventLogger eventLogger;

    @Mocked
    private ExceptionEventHandler exceptionEventHandler;

    private OceanScheduleLoaderTask task;

    private String metaData;

    @Before
    public void setup() {
        oceanSchedulesLoaderConfig = ModelHelper.createOceanSchedulesLoaderConfig();
        task = new OceanScheduleLoaderTask(oceanSchedulesLoaderConfig, transshipmentAndUploadTask, exceptionEventHandler, eventLogger);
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
     * Test get metaData - no value
     */
    @Test
    public void testNoMetaData() throws Exception {
        Message message = new Message();
        task.process(List.of(message));
        new Verifications() {{
            transshipmentAndUploadTask.process(anyString); times = 0;
        }};
    }

    /**
     * Test get metaData - invalid data
     */
    @Test
    public void testBadMetaData() throws Exception {
        Message message = new Message();
        message.setBody("this will not work");
        task.process(List.of(message));
        new Verifications() {{
            transshipmentAndUploadTask.process(anyString); times = 0;
        }};
    }

    /**
     * Test get metaData - valid data
     */
    @Test
    public void testValidMetaData() throws Exception {
        SNSNotification snsNotification = new SNSNotification();
        snsNotification.setMessage(metaData);
        String sqsMessageBody = OBJECT_MAPPER.writeValueAsString(snsNotification);
        Message message = new Message();
        message.setBody(sqsMessageBody);
        task.process(List.of(message));
        new Verifications() {{
            transshipmentAndUploadTask.process(anyString);
        }};
    }

    /**
     * Test get messageId from metaData - no id
     */
    @Test
    public void testNoMessageIdFromMetaData() throws Exception {
        String badMetaData = metaData.replace("messageId", "noMessageId");
        SNSNotification snsNotification = new SNSNotification();
        snsNotification.setMessage(badMetaData);
        String sqsMessageBody = OBJECT_MAPPER.writeValueAsString(snsNotification);
        Message message = new Message();
        message.setBody(sqsMessageBody);
        task.process(List.of(message));
        new Verifications() {{
            transshipmentAndUploadTask.process(anyString); times = 0;
        }};
    }

    /**
     * Test get getScacCode from metaData - no projection
     */
    @Test
    public void testNoProjectionsFromMetaData() throws Exception {
        String badMetaData = metaData.replace("projections", "noProjections");
        SNSNotification snsNotification = new SNSNotification();
        snsNotification.setMessage(badMetaData);
        String sqsMessageBody = OBJECT_MAPPER.writeValueAsString(snsNotification);
        Message message = new Message();
        message.setBody(sqsMessageBody);
        task.process(List.of(message));
        new Verifications() {{
            transshipmentAndUploadTask.process(anyString); times = 0;
        }};
    }

    /**
     * Test get getScacCode from metaData - projection, no scac code
     */
    @Test
    public void testNoScacCodeFromMetaData() throws Exception {
        String badMetaData = metaData.replace("scac", "noScac");
        SNSNotification snsNotification = new SNSNotification();
        snsNotification.setMessage(badMetaData);
        String sqsMessageBody = OBJECT_MAPPER.writeValueAsString(snsNotification);
        Message message = new Message();
        message.setBody(sqsMessageBody);
        task.process(List.of(message));
        new Verifications() {{
            transshipmentAndUploadTask.process(anyString); times = 0;
        }};
    }

    /**
     * Test process - TransshipmentAndUploadTask failure
     */
    @Test
    public void testProcessFailedTransshipmentAndUploadTask() throws Exception {
        String errorMsg = "This is a mocked error";
        SNSNotification snsNotification = new SNSNotification();
        snsNotification.setMessage(metaData);
        String sqsMessageBody = OBJECT_MAPPER.writeValueAsString(snsNotification);
        Message message = new Message();
        message.setBody(sqsMessageBody);
        new Expectations() {{
            transshipmentAndUploadTask.process(anyString);
            result = new Exception(errorMsg);
        }};

        task.process(List.of(message));
        new Verifications() {{
            eventLogger.logCloseRunEvent((MetaData)any,
                    (Event)any,
                    anyString,
                    anyString,
                    anyString,
                    false,
                    (Map<String, String>)any);
        }};
    }
}
