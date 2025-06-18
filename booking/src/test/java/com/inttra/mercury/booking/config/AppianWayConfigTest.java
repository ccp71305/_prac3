package com.inttra.mercury.booking.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppianWayConfigTest {

    @Test
    void gettersAndSetters_workCorrectly() {
        AppianWayConfig config = new AppianWayConfig();

        config.setS3WorkSpaceLocation("workspace");
        config.setTransformerSQSUrl("sqsUrl");
        config.setInQueueUrl("inQueue");
        config.setDistributorQueueUrl("distributorQueue");
        config.setSnsTopicARN("snsArn");
        config.setWaitTimeSeconds(10);
        config.setMaxNumberOfMessages(5);
        config.setParallelism(3);
        config.setListenerEnabled(false);
        config.setOutboundEnabled(false);

        assertEquals("workspace", config.getS3WorkSpaceLocation());
        assertEquals("sqsUrl", config.getTransformerSQSUrl());
        assertEquals("inQueue", config.getInQueueUrl());
        assertEquals("distributorQueue", config.getDistributorQueueUrl());
        assertEquals("snsArn", config.getSnsTopicARN());
        assertEquals(10, config.getWaitTimeSeconds());
        assertEquals(5, config.getMaxNumberOfMessages());
        assertEquals(3, config.getParallelism());
        assertFalse(config.isListenerEnabled());
        assertFalse(config.isOutboundEnabled());
    }

    @Test
    void defaultValues_areSetCorrectly() {
        AppianWayConfig config = new AppianWayConfig();

        assertTrue(config.isListenerEnabled());
        assertTrue(config.isOutboundEnabled());
    }

    @Test
    void toString_returnsNonNullString() {
        AppianWayConfig config = new AppianWayConfig();
        config.setS3WorkSpaceLocation("workspace");
        config.setTransformerSQSUrl("sqsUrl");
        config.setInQueueUrl("inQueue");
        config.setDistributorQueueUrl("distributorQueue");
        config.setSnsTopicARN("snsArn");

        assertNotNull(config.toString());
    }
}