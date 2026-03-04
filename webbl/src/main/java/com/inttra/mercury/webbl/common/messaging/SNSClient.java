package com.inttra.mercury.webbl.common.messaging;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cloudsdk.notification.api.NotificationService;
import com.inttra.mercury.webbl.externalwrapper.exception.UnrecoverableAWSException;
import lombok.extern.slf4j.Slf4j;

/**
 * SNS client wrapper using cloud-sdk-api NotificationService.
 * Migrated from AWS SDK 1.x AmazonSNS to cloud-sdk-api abstraction.
 */
@Slf4j
@Singleton
public class SNSClient {

    private final NotificationService notificationService;

    @Inject
    public SNSClient(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public void sendMessage(String target, String content) {
        try {
            notificationService.publish(target, content);
        } catch (Exception e) {
            log.error("Failed to publish SNS notification. target: {}, content: {}", target, content, e);
            throw new UnrecoverableAWSException(
                    String.format("Sending failed to %s: %s", target, e.getMessage()), e);
        }
    }
}
