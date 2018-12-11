package com.inttra.mercury.oceanschedules.process.outbound;

import java.util.ArrayList;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.listener.model.SNSNotification;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 *
 *
 */
@RunWith(JMockit.class)
public class OutboundProcessorTaskTest {

    protected final static ObjectMapper OBJECT_MAPPER = ObjectMapperUtil.getDefaultMapper();

    public OutboundProcessorTaskTest() {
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
}
