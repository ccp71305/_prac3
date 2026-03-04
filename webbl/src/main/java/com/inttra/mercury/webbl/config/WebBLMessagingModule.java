package com.inttra.mercury.webbl.config;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.cloudsdk.messaging.api.MessagingClient;
import com.inttra.mercury.cloudsdk.messaging.factory.MessagingClientFactory;
import com.inttra.mercury.cloudsdk.notification.api.NotificationService;
import com.inttra.mercury.cloudsdk.notification.factory.NotificationClientFactory;
import com.inttra.mercury.cloudsdk.notification.workflow.EventPublisher;
import com.inttra.mercury.webbl.util.Json;
import lombok.extern.slf4j.Slf4j;

/**
 * Guice module for cloud-sdk messaging and notification configuration for WebBL service.
 * Provides MessagingClient (SQS) and NotificationService (SNS) using cloud-sdk-aws factories (AWS SDK 2.x).
 *
 * <p>Replaces direct AmazonSNS and AmazonSQS (SDK 1.x) bindings from WebBLInjector.
 * Also provides EventPublisher for event logging.
 */
@Slf4j
public class WebBLMessagingModule extends AbstractModule {

    private final WebBLConfig config;

    public WebBLMessagingModule(WebBLConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("config must not be null");
        }
        this.config = config;
    }

    @Override
    protected void configure() {
        log.info("Configuring WebBL Messaging module (SNS + SQS) ...");
    }

    /**
     * Provides MessagingClient for SQS using cloud-sdk-aws factory.
     * Uses default AWS configuration (region from environment, default credentials).
     *
     * @return A configured MessagingClient instance for String messages
     */
    @Provides
    @Singleton
    public MessagingClient<String> provideMessagingClient() {
        log.info("Creating SQS MessagingClient using cloud-sdk-aws factory");
        return MessagingClientFactory.createDefaultStringClient();
    }
    @Provides
    @Singleton
    public NotificationService provideNotificationService() {
        log.info("Creating SNS NotificationService using cloud-sdk-aws factory");
        String topicArn = config.getSnsEventTopicArn();
        if (topicArn == null || topicArn.trim().isEmpty()) {
            throw new IllegalStateException("WebBL SNS event topic ARN is not configured");
        }
        NotificationService notificationService = NotificationClientFactory.createDefaultClient(topicArn);
        log.info("SNS NotificationService created successfully for topic: {}", topicArn);
        return notificationService;
    }

    /**
     * Provides EventPublisher for event logging using the webbl SNSClient
     * which delegates to NotificationService.
     * This replaces the old SNSEventPublisher backed by commons SNSClient (AmazonSNS SDK 1.x).
     *
     * @param snsClient the webbl SNSClient backed by NotificationService
     * @return A configured EventPublisher instance
     */
    @Provides
    @Singleton
    public EventPublisher provideEventPublisher(NotificationService notificationService) {
        String topicArn = config.getSnsEventTopicArn();
        log.info("Creating EventPublisher with cloud-sdk NotificationService for topic: {}", topicArn);
        return events -> {
            try {
                notificationService.publish(topicArn, Json.toJsonString(events));
            } catch (Exception e) {
                log.info("SNS_Failed_AFTER_RETRY :" + Json.toJsonString(events));
            }
        };
    }
}
