package com.inttra.mercury.oceanschedules.process.staging.tasks;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEvent;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEventHandler;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.EventLogger;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.model.Event;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.listener.model.SNSNotification;
import com.inttra.mercury.oceanschedules.process.common.networkservices.messageRegister.MessageRegisterService;
import com.inttra.mercury.oceanschedules.process.common.networkservices.osprocessmaintenance.OSMaintenanceService;
import com.inttra.mercury.oceanschedules.process.staging.config.OceanSchedulesLoaderConfig;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OceanScheduleStagingProcessorTaskTest {

    @Mocked
    private OSMaintenanceService osMaintenanceService;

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

    @Mocked
    private MessageRegisterService messageRegisterService;

    private OceanScheduleStagingProcessorTask task;

    private final static ObjectMapper OBJECT_MAPPER = ObjectMapperUtil.getDefaultMapper();

    @Before
    public void setup() {
        task = new OceanScheduleStagingProcessorTask(osMaintenanceService, config, stagedPortPairProcessor, eventLogger, exceptionEventHandler, deltaProcessor, messageRegisterService);
    }


    /**
     * Null SQS Body
     */
    @Test
    public void testNullSqsBody() {
        Message message = buildSqsMessage(null);
        List<Message> messages = Arrays.asList(message);
        task.process(messages);
        new Verifications() {{
            new ExceptionEvent(message, "Body content is null or missing from SQS Message. Could not process SQS message ID null");
        }};
    }

    /**
     * Null SNS Body
     */
    @Test
    public void testNullSNSBody() throws IOException {
        Message message = buildSqsMessage(buildSnsMessage(null));
        List<Message> messages = Arrays.asList(message);
        task.process(messages);
        new Verifications() {{
            new ExceptionEvent(message, "No Metadata found in SNS message. Could not process SQS message ID null");
        }};
    }

    /**
     * Null RootWorkflow ID
     */
    @Test
    public void testNullRootWorkFlowId() throws IOException {
        Message message = buildSqsMessage(buildSnsMessage(buildMetaData(null, null)));
        List<Message> messages = Arrays.asList(message);
        task.process(messages);
        new Verifications() {{
            new ExceptionEvent(message, "Root Work Flow Id was not provided");
        }};
    }

    /**
     * Empty Projections
     */
    @Test
    public void testEmptyProjections() throws IOException {
        Message message = buildSqsMessage(buildSnsMessage(buildMetaData("rootWorkflowId", buildProjection(null, null))));
        List<Message> messages = Arrays.asList(message);
        task.process(messages);
        new Verifications() {{
            new ExceptionEvent(message, "No Projections found in Metadata");
        }};
    }

    /**
     * Null SCAC in Projections
     */
    @Test
    public void testNullScacInProjection() throws IOException {
        Message message = buildSqsMessage(buildSnsMessage(buildMetaData("rootWorkflowId", buildProjection("scac", ""))));
        List<Message> messages = Arrays.asList(message);
        task.process(messages);
        new Verifications() {{
            new ExceptionEvent(message, "SCAC code is missing from meta data for root workflow id rootWorkflowId");
        }};
    }

    /**
     * Failed canProcess Check
     */
    @Test
    public void failedCanProcessCheck() throws IOException {
        Message message = buildSqsMessage(buildSnsMessage(buildMetaData("rootWorkflowId", buildProjection("scac", "scac"))));
        List<Message> messages = Arrays.asList(message);
        String errorMessage = "mocked error";
        new Expectations() {{
            messageRegisterService.blockMessage(anyString);
            result = new IOException(errorMessage);
        }};

        task.process(messages);
        new Verifications() {{
            new ExceptionEvent(message, errorMessage);
        }};
    }

    /**
     * Failed publish event
     */
    @Test
    public void failedPublishEvent() throws IOException {
        Message message = buildSqsMessage(buildSnsMessage(buildMetaData("rootWorkflowId", buildProjection("scac", "scac"))));
        List<Message> messages = Arrays.asList(message);
        String errorMessage = "mocked error";
        new Expectations() {{
            messageRegisterService.blockMessage(anyString);
            result = true;
            eventLogger.logStartWorkflowEvent((MetaData)any, anyString, anyString, anyBoolean);
            result = new IOException(errorMessage);
        }};

        task.process(messages);
        new Verifications() {{
            new ExceptionEvent(message, errorMessage);
        }};
    }

    /**
     * Failed publish event
     */
    @Test
    public void alreadyProcessingScac() throws IOException {
        Message message = buildSqsMessage(buildSnsMessage(buildMetaData("rootWorkflowId", buildProjection("scac", "scac"))));
        List<Message> messages = Arrays.asList(message);
        String errorMessage = "mocked error";
        new Expectations() {{
            messageRegisterService.blockMessage(anyString);
            result = false;
        }};
        task.process(messages);
    }

    /**
     * Failed start event
     */
    @Test
    public void failedStartEvent() throws IOException {
        Message message = buildSqsMessage(buildSnsMessage(buildMetaData("rootWorkflowId", buildProjection("scac", "scac"))));
        List<Message> messages = Arrays.asList(message);
        String errorMessage = "mocked error";
        new Expectations() {{
            messageRegisterService.blockMessage(anyString);
            result = true;
            eventLogger.logStartWorkflowEvent((MetaData)any, anyString, anyString, anyBoolean);
            eventLogger.logStartRunEvent((MetaData)any,anyString,anyString,anyString,anyString);
            result = new IOException(errorMessage);
        }};

        task.process(messages);
        new Verifications() {{
            new ExceptionEvent(message, errorMessage);
        }};
    }

    /**
     * Failed staged processing
     */
    @Test
    public void failedStagingProcess() throws Exception {
        Message message = buildSqsMessage(buildSnsMessage(buildMetaData("rootWorkflowId", buildProjection("scac", "scac"))));
        List<Message> messages = Arrays.asList(message);
        String errorMessage = "mocked error";
        new Expectations() {{
            messageRegisterService.blockMessage(anyString);
            result = true;
            eventLogger.logStartWorkflowEvent((MetaData)any, anyString, anyString, anyBoolean);
            eventLogger.logStartRunEvent((MetaData)any,anyString,anyString,anyString,anyString);
            stagedPortPairProcessor.process(anyString, anyString);
            result = new IOException(errorMessage);
            eventLogger.logCloseRunEvent(
                    (MetaData)any,
                    (Event)any,
                    anyString,
                    anyString,
                    anyString,
                    anyBoolean,
                    (Map<String, String>)any
            );
        }};

        task.process(messages);
        new Verifications() {{
            new ExceptionEvent(message, errorMessage);
        }};
    }

    /**
     * Failed delta processing
     */
    @Test
    public void failedDeltaProcess() throws Exception {
        Message message = buildSqsMessage(buildSnsMessage(buildMetaData("rootWorkflowId", buildProjection("scac", "scac"))));
        List<Message> messages = Arrays.asList(message);
        String errorMessage = "mocked error";
        new Expectations() {{
            messageRegisterService.blockMessage(anyString);
            result = true;
            eventLogger.logStartWorkflowEvent((MetaData)any, anyString, anyString, anyBoolean);
            eventLogger.logStartRunEvent((MetaData)any,anyString,anyString,anyString,anyString);
            stagedPortPairProcessor.process(anyString, anyString);
            deltaProcessor.process(anyString, anyString);
            result = new IOException(errorMessage);
            eventLogger.logCloseRunEvent(
                    (MetaData)any,
                    (Event)any,
                    anyString,
                    anyString,
                    anyString,
                    anyBoolean,
                    (Map<String, String>)any
            );
        }};

        task.process(messages);
        new Verifications() {{
            new ExceptionEvent(message, errorMessage);
        }};
    }

    /**
     * Failed send loader sqs
     */
    @Test
    public void failedSendLoaderSqs() throws Exception {
        Message message = buildSqsMessage(buildSnsMessage(buildMetaData("rootWorkflowId", buildProjection("scac", "scac"))));
        List<Message> messages = Arrays.asList(message);
        String errorMessage = "mocked error";
        new Expectations() {{
            messageRegisterService.blockMessage(anyString);
            result = true;
            eventLogger.logStartWorkflowEvent((MetaData)any, anyString, anyString, anyBoolean);
            eventLogger.logStartRunEvent((MetaData)any,anyString,anyString,anyString,anyString);
            stagedPortPairProcessor.process(anyString, anyString);
            deltaProcessor.process(anyString, anyString);
            osMaintenanceService.startOceanScheduleLoaderProcess((MetaData)any);
            result = new IOException(errorMessage);
            eventLogger.logCloseRunEvent(
                    (MetaData)any,
                    (Event)any,
                    anyString,
                    anyString,
                    anyString,
                    anyBoolean,
                    (Map<String, String>)any
            );
        }};

        task.process(messages);
        new Verifications() {{
            new ExceptionEvent(message, errorMessage);
        }};
    }

    /**
     * Failed send outbound sqs
     */
    @Test
    public void failedSendOutboundSqs() throws Exception {
        Message message = buildSqsMessage(buildSnsMessage(buildMetaData("rootWorkflowId", buildProjection("scac", "scac"))));
        List<Message> messages = Arrays.asList(message);
        String errorMessage = "mocked error";
        new Expectations() {{
            messageRegisterService.blockMessage(anyString);
            result = true;
            eventLogger.logStartWorkflowEvent((MetaData)any, anyString, anyString, anyBoolean);
            eventLogger.logStartRunEvent((MetaData)any,anyString,anyString,anyString,anyString);
            stagedPortPairProcessor.process(anyString, anyString);
            deltaProcessor.process(anyString, anyString);
            osMaintenanceService.startOceanScheduleLoaderProcess((MetaData)any);
            osMaintenanceService.startOceanScheduleOutboundProcess((MetaData)any);
            result = new IOException(errorMessage);
            eventLogger.logCloseRunEvent(
                    (MetaData)any,
                    (Event)any,
                    anyString,
                    anyString,
                    anyString,
                    anyBoolean,
                    (Map<String, String>)any
            );
        }};

        task.process(messages);
        new Verifications() {{
            new ExceptionEvent(message, errorMessage);
        }};
    }

    /**
     * Test process - StagedPortPairProcessor passed
     */
    @Test
    public void testProcessPassedStagedPortPairProcessor() throws Exception {
        Message message = buildSqsMessage(buildSnsMessage(buildMetaData("rootWorkflowId", buildProjection("scac", "scac"))));
        List<Message> messages = Arrays.asList(message);
        new Expectations() {{
            messageRegisterService.blockMessage(anyString);
            result = true;
            eventLogger.logStartWorkflowEvent((MetaData)any, anyString, anyString, anyBoolean);
            eventLogger.logStartRunEvent((MetaData)any,anyString,anyString,anyString,anyString);
            stagedPortPairProcessor.process(anyString, anyString);
            deltaProcessor.process(anyString, anyString);
            osMaintenanceService.startOceanScheduleLoaderProcess((MetaData)any);
            osMaintenanceService.startOceanScheduleOutboundProcess((MetaData)any);
            eventLogger.logCloseRunEvent(
                    (MetaData)any,
                    (Event)any,
                    anyString,
                    anyString,
                    anyString,
                    anyBoolean,
                    (Map<String, String>)any
            );
        }};
        task.process(messages);
    }

    private Message buildSqsMessage(String body) {
        Message message = new Message();
        message.setBody(body);
        return message;
    }

    private String buildSnsMessage(String body) throws IOException {
        SNSNotification snsNotification = new SNSNotification();
        snsNotification.setMessage(body);
        return OBJECT_MAPPER.writeValueAsString(snsNotification);
    }

    private String buildMetaData(String id, Map<String, String> projections) throws IOException{
        MetaData metaData = new MetaData(id, id, id, id, id, id, id, null, null, projections);
        return OBJECT_MAPPER.writeValueAsString(metaData);
    }

    private Map<String, String> buildProjection(String key, String value) throws IOException{
        Map<String, String> projection = new HashMap<>();
        if (key != null) {
            projection.put(key, value);
        }
        return projection;
    }
}
