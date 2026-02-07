package com.inttra.mercury.booking.bridge.common.messaging;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.bridge.externalwrapper.exception.UnrecoverableAWSException;
import com.inttra.mercury.cloudsdk.notification.api.NotificationService;
import lombok.extern.slf4j.Slf4j;

/**
 * SNS Client wrapper for publishing messages to SNS topics.
 * Uses cloud-sdk-api NotificationService abstraction for vendor-neutral notifications.
 * Migrated from AWS SDK 1.x to cloud-sdk-aws (AWS SDK 2.x wrapper).
 */
@Slf4j
@Singleton
public class SNSClient {

    private final NotificationService notificationService;

    @Inject
    public SNSClient(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
     * Publishes a message to the specified SNS topic.
     *
     * @param target  The topic ARN
     * @param content The message content
     */
    public void sendMessage(String target, String content) {
        try {
            notificationService.publish(target, content);
            log.debug("SNS message published successfully to topic: {}", target);
        } catch (Exception e) {
            log.error("Exception while publishing to topic: {}", target, e);
            throw new UnrecoverableAWSException(
                    String.format("Sending failed to %s: %s", target, e.getMessage()), e);
        }
    }
}
