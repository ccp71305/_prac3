package com.inttra.mercury.visibility.common.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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