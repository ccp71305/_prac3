package com.inttra.mercury.rates.api.infrastructure.filestorage;

import com.amazonaws.services.s3.event.S3EventNotification;
import com.google.common.base.Charsets;
import lombok.Builder;
import lombok.SneakyThrows;
import lombok.Value;

import java.net.URLDecoder;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Builder
@Value
public class FileStorageItem {
    private static int milliToNanoConst = 1000000;

    private final String bucket;
    private final String path;
    private final long size;
    private final LocalDateTime createdTimeUTC;

    @SneakyThrows
    public static FileStorageItem from(S3EventNotification.S3EventNotificationRecord notificationRecord) {
        final S3EventNotification.S3Entity s3 = notificationRecord.getS3();
        return FileStorageItem.builder()
                .bucket(s3.getBucket().getName())
                .path(URLDecoder.decode(s3.getObject().getKey(), Charsets.UTF_8.name()))
                .size(s3.getObject().getSizeAsLong())
                .createdTimeUTC(jodaToJavaDateTime(notificationRecord.getEventTime()))
                .build();
    }

    private static java.time.LocalDateTime jodaToJavaDateTime(org.joda.time.DateTime dateTime) {
        return java.time.Instant.ofEpochMilli(dateTime.toInstant().getMillis())
                .atZone(ZoneId.of("UTC"))
                .toLocalDateTime();
    }
}
