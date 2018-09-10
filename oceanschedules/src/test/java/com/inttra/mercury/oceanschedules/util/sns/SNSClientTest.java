package com.inttra.mercury.oceanschedules.util.sns;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.services.sns.AmazonSNS;
import com.amazonaws.services.sns.model.PublishRequest;
import mockit.Expectations;
import mockit.Mock;
import mockit.MockUp;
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
        new MockUp<AmazonServiceException>() {
            @Mock
            int getStatusCode() {
                return 429;
            }
        };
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
            result = new AmazonServiceException("mocked error");
            result = null;
        }};

        snsClient.sendMessage("target", "some content");
    }

    /**
     * Test valid submission with two retries
     */
    @Test
    public void sendMessageThreeRetry() {
        new Expectations() {{
            amazonSNS.publish((PublishRequest) any);
            result = new AmazonServiceException("mocked error - 1");
            result = new AmazonServiceException("mocked error - 2");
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
            result = new AmazonServiceException("mocked error - 1");
            result = new AmazonServiceException("mocked error - 2");
            result = new AmazonServiceException("mocked error - 3");
            result = null;
        }};

        snsClient.sendMessage("target", "some content");
    }

}