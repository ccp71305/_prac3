package com.inttra.mercury.rates.batch.infrastructure.filestorage;

import com.amazonaws.services.s3.event.S3EventNotification;
import com.google.common.base.Charsets;
import com.inttra.mercury.rates.batch.application.MetaData;
import lombok.Builder;
import lombok.SneakyThrows;
import lombok.Value;

import java.net.URLDecoder;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Builder
@Value
public class FileStorageItem {
    private static int milliToNanoConst = 1000000;
    private static final String PROJECTIONS_DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss.SSS";
    private static final String PICKUP_FILE_NAME_KEY = "pickupFileName";
    private static final String S_3_EVENT_CREATION_TIME_KEY = "s3EventCreationTime";

    private final String bucket;
    private final String path;
    private final String originalFileName;
    private final long size;
    private final LocalDateTime createdTimeUTC;

    @SneakyThrows
    public static FileStorageItem from(S3EventNotification.S3EventNotificationRecord notificationRecord) {
        final S3EventNotification.S3Entity s3 = notificationRecord.getS3();
        return builder()
                .bucket(s3.getBucket().getName())
                .path(URLDecoder.decode(s3.getObject().getKey(), Charsets.UTF_8.name()))
                .size(s3.getObject().getSizeAsLong())
                .createdTimeUTC(jodaToJavaDateTime(notificationRecord.getEventTime()))
                .build();
    }

    @SneakyThrows
    public static FileStorageItem from(MetaData metaData) {
        return FileStorageItem.builder()
                .bucket(metaData.getBucket())
                 .path(metaData.getFileName())
                .originalFileName(metaData.getProjections().get(PICKUP_FILE_NAME_KEY))
                .createdTimeUTC(LocalDateTime.parse(metaData.getProjections().get(S_3_EVENT_CREATION_TIME_KEY),
                        DateTimeFormatter.ofPattern(PROJECTIONS_DATE_TIME_PATTERN)))
                .build();
    }

    private static java.time.LocalDateTime jodaToJavaDateTime(org.joda.time.DateTime dateTime) {
        return java.time.Instant.ofEpochMilli(dateTime.toInstant().getMillis())
                .atZone(ZoneId.of("UTC"))
                .toLocalDateTime();
    }
}
