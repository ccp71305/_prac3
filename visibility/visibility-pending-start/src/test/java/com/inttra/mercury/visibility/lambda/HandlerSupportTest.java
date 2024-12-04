package com.inttra.mercury.visibility.lambda;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@ExtendWith(MockitoExtension.class)
class HandlerSupportTest {

    @Test()
    @Disabled
    void getPendingSqsUrl() {
        System.setProperty(HandlerSupport.PENDING_SQS_URL, "someURL");
        System.getenv().put(HandlerSupport.PENDING_SQS_URL, "someURL");
        assertNotNull(HandlerSupport.getPendingSqsUrl());
    }

    @Test
    void newSQSClient() {
        assertNotNull(HandlerSupport.newSQSClient());
    }
}