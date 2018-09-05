package com.inttra.mercury.oceanschedules.util.sns;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.model.PublishRequest;
import mockit.Expectations;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(JMockit.class)
public class SNSClientTest {
    @Mocked
    private AmazonSNS amazonSNS;

    private SNSClient snsClient;

    @Before
    public void setUp() {
        snsClient = new SNSClient(amazonSNS);
    }

    /**
     * Test null target
     */
    @Test(expected = IllegalArgumentException.class)
    public void sendMessageWithNullTarget() {
        snsClient.sendMessage(null, "some data");
    }

    /**
     * Test empty content
     */
    @Test(expected = IllegalArgumentException.class)
    public void sendMessageWithEmptyContent() {
        snsClient.sendMessage("target", "");
    }

    /**
     * Test valid submission with no retries
     */
    @Test
    public void sendMessageNoRetries() {
        new Expectations() {{
            amazonSNS.publish((PublishRequest) any);
            result = null;
        }};

        snsClient.sendMessage("target", "some content");
    }

    /**
     * Test valid submission with One retries
     */
    @Test
    public void sendMessageOneRetry() {
        new Expectations() {{
            amazonSNS.publish((PublishRequest) any);
            result = new SdkClientException("mocked error");
            result = null;
        }};

        snsClient.sendMessage("target", "some content");
    }

    /**
     * Test valid submission with four retries
     */
    @Test
    public void sendMessageThreeRetry() {
        new Expectations() {{
            amazonSNS.publish((PublishRequest) any);
            result = new SdkClientException("mocked error");
            result = new SdkClientException("mocked error");
            result = new SdkClientException("mocked error");
            result = null;
        }};

        snsClient.sendMessage("target", "some content");
    }

    /**
     * Test failed submission with all failed retries
     */
    @Test(expected = RuntimeException.class)
    public void sendMessageFail() {
        new Expectations() {{
            amazonSNS.publish((PublishRequest) any);
            result = new SdkClientException("mocked error");
        }};

        snsClient.sendMessage("target", "some content");
    }

}