package com.inttra.mercury.booking.config;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.inttra.mercury.cloudsdk.messaging.api.MessagingClient;
import com.inttra.mercury.cloudsdk.messaging.factory.MessagingClientFactory;
import com.inttra.mercury.cloudsdk.notification.api.NotificationService;
import com.inttra.mercury.cloudsdk.notification.factory.NotificationClientFactory;
import com.inttra.mercury.cloudsdk.storage.api.StorageClient;
import com.inttra.mercury.cloudsdk.storage.factory.StorageClientFactory;
import lombok.extern.slf4j.Slf4j;

/**
 * Guice module for cloud-sdk messaging, notification, and storage configuration for Booking service.
 * Provides MessagingClient (SQS), NotificationService (SNS), and StorageClient (S3)
 * using cloud-sdk-aws factories (AWS SDK 2.x).
 * <p>
 * Migrated from direct AWS SDK 1.x client instantiation in BookingApplicationInjector.
 * </p>
 */
@Slf4j
public class BookingMessagingModule extends AbstractModule {

    private final BookingConfig bookingConfig;

    public BookingMessagingModule(BookingConfig bookingConfig) {
        if (bookingConfig == null) {
            throw new IllegalArgumentException("bookingConfig must not be null");
        }
        this.bookingConfig = bookingConfig;
    }

    @Override
    protected void configure() {
        log.info("Configuring Booking Messaging module (SQS/SNS/S3) ...");
    }

    /**
     * Provides the SQS MessagingClient using cloud-sdk-aws factory.
     * Replaces AmazonSQS from AWS SDK 1.x.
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
     * Provides the SNS NotificationService using cloud-sdk-aws factory.
     * Replaces AmazonSNS from AWS SDK 1.x.
     */
    @Provides
    @Singleton
    public NotificationService provideNotificationService() {
        log.info("Creating SNS NotificationService using cloud-sdk-aws factory");

        AppianWayConfig awConfig = bookingConfig.getAppianWayConfig();
        String topicArn = awConfig.getSnsTopicARN();
        if (topicArn == null || topicArn.trim().isEmpty()) {
            throw new IllegalStateException("Booking event topic ARN is not configured");
        }

        NotificationService notificationService = NotificationClientFactory.createDefaultClient(topicArn);
        log.info("SNS NotificationService created successfully for topic: {}", topicArn);

        return notificationService;
    }

    /**
     * Provides the S3 StorageClient using cloud-sdk-aws factory.
     * Replaces AmazonS3 from AWS SDK 1.x.
     */
    @Provides
    @Singleton
    public StorageClient provideStorageClient() {
        log.info("Creating S3 StorageClient using cloud-sdk-aws factory");
        StorageClient storageClient = StorageClientFactory.createDefaultS3Client();
        log.info("S3 StorageClient created successfully");
        return storageClient;
    }
}
