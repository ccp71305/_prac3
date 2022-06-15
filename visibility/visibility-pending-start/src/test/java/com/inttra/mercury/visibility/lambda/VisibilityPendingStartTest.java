package com.inttra.mercury.visibility.lambda;

import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.events.ScheduledEvent;
import com.amazonaws.services.sqs.AmazonSQS;
import com.amazonaws.services.sqs.model.SendMessageResult;
import mockit.Capturing;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Before;
import org.junit.Test;
import org.slf4j.Logger;

public class VisibilityPendingStartTest {
    @Mocked
    private AmazonSQS sqsClient;

    @Mocked
    private LambdaLogger logger;

    private VisibilityPendingStart visibilityPendingStart;

    @Before
    public void setup() {
        visibilityPendingStart = new VisibilityPendingStart(sqsClient, "sqs");
    }

    @Test
    public void successfulSending(@Capturing Logger logger) {
        new Expectations() {{
            sqsClient.sendMessage(anyString, anyString);
            result = new SendMessageResult();
        }};
        visibilityPendingStart.handleRequest(new ScheduledEvent());
        new Verifications() {{
            sqsClient.sendMessage(anyString, anyString); times = 2560;
        }};

    }

}