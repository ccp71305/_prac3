package com.inttra.mercury.bookingoutbound.reprocess;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.CognitoIdentity;
import com.amazonaws.services.lambda.runtime.ClientContext;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.inttra.mercury.partnerintegration.Authorizer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BookingOutboundReprocessTest {

    private static class TestLogger implements LambdaLogger {
        private final List<String> logs = new ArrayList<>();

        @Override
        public void log(String message) {
            logs.add(message);
        }

        @Override
        public void log(byte[] message) {
            logs.add(new String(message));
        }

        List<String> getLogs() { return logs; }
    }

    private static class TestContext implements Context {
        private final LambdaLogger logger;
        TestContext(LambdaLogger logger) { this.logger = logger; }
        @Override public String getAwsRequestId() { return "req"; }
        @Override public String getLogGroupName() { return "group"; }
        @Override public String getLogStreamName() { return "stream"; }
        @Override public String getFunctionName() { return "func"; }
        @Override public String getFunctionVersion() { return "1"; }
        @Override public String getInvokedFunctionArn() { return "arn"; }
        @Override public CognitoIdentity getIdentity() { return null; }
        @Override public ClientContext getClientContext() { return null; }
        @Override public int getRemainingTimeInMillis() { return 1000; }
        @Override public int getMemoryLimitInMB() { return 128; }
        @Override public LambdaLogger getLogger() { return logger; }
    }

    /**
     * Dummy service to avoid external network calls and exercise success path.
     */
    private static class DummyService extends BookingOutboundService {
        public DummyService() throws IOException { super(null, null); }
        @Override
        public int postReprocessRequest(String inttraReferenceNumber, String sequenceNumber, String workflowId,
                                        String parentWorkflowId, String rootWorkflowId) {
            return 200; // simulate OK
        }
    }

    private SNSEvent buildEvent(String message, String messageId) {
        SNSEvent.SNS sns = new SNSEvent.SNS();
        sns.setMessage(message);
        sns.setMessageId(messageId);
        SNSEvent.SNSRecord record = new SNSEvent.SNSRecord() {
            @Override
            public SNSEvent.SNS getSNS() {
                return sns;
            }
        };
        SNSEvent event = new SNSEvent();
        event.setRecords(Collections.singletonList(record));
        return event;
    }

    @Test
    public void testHandleRequest_nullEvent_returnsTrue() throws Exception {
        Authorizer authorizer = Mockito.mock(Authorizer.class);
        TestLogger logger = new TestLogger();
        TestContext context = new TestContext(logger);
        BookingOutboundReprocess handler = new BookingOutboundReprocess(authorizer);

        Boolean result = handler.handleRequest(null, context);
        Assertions.assertTrue(result);
    }

    @Test
    public void testHandleRequest_badMessage_returnsFalse() throws Exception {
        Authorizer authorizer = Mockito.mock(Authorizer.class);
        TestLogger logger = new TestLogger();
        TestContext context = new TestContext(logger);
        BookingOutboundReprocess handler = new BookingOutboundReprocess(authorizer);

        SNSEvent event = buildEvent("badline", "id-1");
        Boolean result = handler.handleRequest(event, context);
        Assertions.assertFalse(result);
    }

    @Test
    public void testHandleRequest_nullRecordAndEmptyMessage_returnsTrue() throws Exception {
        Authorizer authorizer = Mockito.mock(Authorizer.class);
        TestLogger logger = new TestLogger();
        TestContext context = new TestContext(logger);
        BookingOutboundReprocess handler = new BookingOutboundReprocess(authorizer);

        // Build one null record and one record with empty message which should be ignored
        SNSEvent.SNS emptySns = new SNSEvent.SNS();
        emptySns.setMessage("");
        emptySns.setMessageId("mid-empty");
        SNSEvent.SNSRecord emptyRecord = new SNSEvent.SNSRecord() {
            @Override
            public SNSEvent.SNS getSNS() { return emptySns; }
        };

        List<SNSEvent.SNSRecord> records = new ArrayList<>();
        records.add(null); // will be filtered out
        records.add(emptyRecord); // will be ignored due to empty message

        SNSEvent event = new SNSEvent();
        event.setRecords(records);

        Boolean result = handler.handleRequest(event, context);
        Assertions.assertTrue(result);
    }

    @Test
    public void testProcessSNSMessage_success_logsAndNoException() throws Exception {
        Authorizer authorizer = Mockito.mock(Authorizer.class);
        TestLogger logger = new TestLogger();
        BookingOutboundReprocess handler = new BookingOutboundReprocess(authorizer);

        SNSEvent.SNS sns = new SNSEvent.SNS();
        sns.setMessage("IR123,1,WF123,PF456,RF789\n");
        sns.setMessageId("mid-1");

        Method m = BookingOutboundReprocess.class.getDeclaredMethod(
                "processSNSMessage", SNSEvent.SNS.class, LambdaLogger.class, BookingOutboundService.class);
        m.setAccessible(true);
        m.invoke(handler, sns, logger, new DummyService());

        // Verify something was logged
        Assertions.assertTrue(logger.getLogs().stream().anyMatch(s -> s.contains("Booking Reprocess invoked"))
                || logger.getLogs().stream().anyMatch(s -> s.contains("Payload")));
    }

    @Test
    public void testProcessSNSMessage_error_logsAndThrows() throws Exception {
        Authorizer authorizer = Mockito.mock(Authorizer.class);
        TestLogger logger = new TestLogger();
        BookingOutboundReprocess handler = new BookingOutboundReprocess(authorizer);

        SNSEvent.SNS sns = new SNSEvent.SNS();
        sns.setMessage("badline");
        sns.setMessageId("mid-2");

        Method m = BookingOutboundReprocess.class.getDeclaredMethod(
                "processSNSMessage", SNSEvent.SNS.class, LambdaLogger.class, BookingOutboundService.class);
        m.setAccessible(true);
        try {
            m.invoke(handler, sns, logger, new DummyService());
            Assertions.fail("Expected exception");
        } catch (Exception e) {
            // Ensure error was logged
            Assertions.assertTrue(logger.getLogs().stream().anyMatch(s -> s.contains("Could not reprocess booking")));
        }
    }

    @Test
    public void testProcessSNSMessage_ignoredWhenMessageOrIdEmpty() throws Exception {
        Authorizer authorizer = Mockito.mock(Authorizer.class);
        TestLogger logger = new TestLogger();
        BookingOutboundReprocess handler = new BookingOutboundReprocess(authorizer);

        // Case 1: Empty message
        SNSEvent.SNS sns1 = new SNSEvent.SNS();
        sns1.setMessage("");
        sns1.setMessageId("mid-3");

        Method m = BookingOutboundReprocess.class.getDeclaredMethod(
                "processSNSMessage", SNSEvent.SNS.class, LambdaLogger.class, BookingOutboundService.class);
        m.setAccessible(true);
        m.invoke(handler, sns1, logger, new DummyService());
        int logsAfterFirst = logger.getLogs().size();

        // Case 2: Empty messageId
        SNSEvent.SNS sns2 = new SNSEvent.SNS();
        sns2.setMessage("IR111,2,WF-111,PWF-111,RWF-111");
        sns2.setMessageId("");
        m.invoke(handler, sns2, logger, new DummyService());

        // No new logs should be added for ignored inputs
        Assertions.assertEquals(logsAfterFirst, logger.getLogs().size());
    }
}
