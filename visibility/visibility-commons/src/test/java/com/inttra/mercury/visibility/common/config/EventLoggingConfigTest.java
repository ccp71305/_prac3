package com.inttra.mercury.visibility.common.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EventLoggingConfigTest {

    EventLoggingConfig eventLoggingConfig = new EventLoggingConfig();

    @Test
    void setSnsEventTopicArn() {
        eventLoggingConfig.setSnsEventTopicArn(null);
        assertNull(eventLoggingConfig.getSnsEventTopicArn());
        eventLoggingConfig.setSnsEventTopicArn("eventTopicArn");
        assertEquals("eventTopicArn", eventLoggingConfig.getSnsEventTopicArn());
    }

    @Test
    void setEnabled() {
        eventLoggingConfig.setEnabled(false);
        assertFalse(eventLoggingConfig.isEnabled());
        eventLoggingConfig.setEnabled(true);
        assertTrue(eventLoggingConfig.isEnabled());
    }
}