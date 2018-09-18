package com.inttra.mercury.rates.batch.infrastructure.logging;

import com.google.common.base.Joiner;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.infrastructure.Spy;
import com.inttra.mercury.rates.batch.infrastructure.SpyWriter;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageConfig;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.S3FileStorage;
import com.inttra.mercury.rates.commons.infrastructure.UniqueIdFactory;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Slf4j
@Singleton
public class S3SpyWriter implements SpyWriter {
    private static final String S3_PATH_DELIMITER = "/";
    private static final DateTimeFormatter UTC_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            .withZone(ZoneOffset.UTC);

    private final FileStorageConfig fileStorageConfig;
    private final S3FileStorage s3FileStorage;
    private final UniqueIdFactory idFactory;
    private final Clock clock;

    @Inject
    public S3SpyWriter(FileStorageConfig fileStorageConfig, S3FileStorage s3FileStorage,
                       UniqueIdFactory idFactory, Clock clock) {
        this.fileStorageConfig = fileStorageConfig;
        this.s3FileStorage = s3FileStorage;
        this.idFactory = idFactory;
        this.clock = clock;
    }

    @Override
    public SpyReportMeta writeData(Spy spy) {
        String processDate = LocalDateTime.now(clock).format(UTC_DATE_FORMATTER);
        String path = Joiner.on(S3_PATH_DELIMITER)
                .join(fileStorageConfig.getLogPath(), processDate, idFactory.createUniqueId() + ".log");
        String content = String.join("\n", spy.getData());
        s3FileStorage.put(fileStorageConfig.getBucket(), path, content);
        return SpyReportMeta.builder()
                .reportPath(path)
                .build();
    }
}
