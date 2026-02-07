package com.inttra.mercury.booking.bridge.config;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.cloudsdk.messaging.api.MessagingClient;
import com.inttra.mercury.cloudsdk.messaging.aws.impl.SqsMessagingClient;
import com.inttra.mercury.cloudsdk.messaging.factory.MessagingClientFactory;
import com.inttra.mercury.cloudsdk.notification.api.NotificationService;
import com.inttra.mercury.cloudsdk.notification.factory.NotificationClientFactory;
import lombok.extern.slf4j.Slf4j;

/**
 * Guice module for cloud-sdk messaging and notification configuration for Booking Bridge service.
 * Provides MessagingClient (SQS) and NotificationService (SNS) using cloud-sdk-aws factories.
 * 
 * <p>Uses cloud-sdk-api abstractions:
 * <ul>
 *   <li>MessagingClient - for SQS operations</li>
 *   <li>NotificationService - for SNS operations</li>
 * </ul>
 * </p>
 */
@Slf4j
public class BookingBridgeMessagingModule extends AbstractModule {
    
    private final BookingBridgeConfig config;
    
    public BookingBridgeMessagingModule(BookingBridgeConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("config must not be null");
        }
        this.config = config;
    }
    
    /**
     * Configures the Booking Bridge Messaging module.
     * Binds the MessagingClient with proper type literal for String message payloads.
     */
    @Override
    protected void configure() {
        log.info("Configuring Booking Bridge Messaging module (SQS/SNS) ...");
        bind(BookingBridgeConfig.class).toInstance(config);
    }
    
    /**
     * Provides MessagingClient for SQS using cloud-sdk-aws factory.
     * Uses default AWS configuration (region from environment, default credentials).
     * 
     * @return A configured MessagingClient instance for String message payloads
     */
    @Provides
    @Singleton
    public MessagingClient<String> provideMessagingClient() {
        log.info("Creating SQS MessagingClient using cloud-sdk-aws factory");
        MessagingClient<String> messagingClient = MessagingClientFactory.createDefaultStringClient();
        log.info("SQS MessagingClient created successfully");
        return messagingClient;
    }
    
    /**
     * Provides NotificationService for SNS using cloud-sdk-aws factory.
     * Uses default AWS configuration (region from environment, default credentials).
     * 
     * @return A configured NotificationService instance
     */
    @Provides
    @Singleton
    public NotificationService provideNotificationService() {
        log.info("Creating SNS NotificationService using cloud-sdk-aws factory");
        
        String topicArn = config.getSnsTopicARN();
        if (topicArn == null || topicArn.trim().isEmpty()) {
            throw new IllegalStateException("Booking Bridge event topic ARN is not configured");
        }
        
        NotificationService notificationService = NotificationClientFactory.createDefaultClient(topicArn);
        log.info("SNS NotificationService created successfully for topic: {}", topicArn);
        
        return notificationService;
    }
}
