package com.inttra.mercury.rates.batch.infrastructure.logging;

import com.google.common.base.Joiner;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.infrastructure.Spy;
import com.inttra.mercury.rates.batch.infrastructure.SpyWriter;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageItem;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.RatesFileStorageConfig;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.S3FileStorage;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Slf4j
@Singleton
public class S3SpyWriter implements SpyWriter {
    private static final String S3_PATH_DELIMITER = "/";
    private static final DateTimeFormatter AW_COMPATIBLE_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd")
            .withZone(ZoneOffset.UTC);

    private final RatesFileStorageConfig ratesFileStorageConfig;
    private final S3FileStorage s3FileStorage;
    private final LogFileNameFactory logFileNameFactory;
    private final Clock clock;

    @Inject
    public S3SpyWriter(RatesFileStorageConfig ratesFileStorageConfig, S3FileStorage s3FileStorage,
                       LogFileNameFactory logFileNameFactory, Clock clock) {
        this.ratesFileStorageConfig = ratesFileStorageConfig;
        this.s3FileStorage = s3FileStorage;
        this.logFileNameFactory = logFileNameFactory;
        this.clock = clock;
    }

    @Override
    public SpyReportMeta writeData(FileStorageItem processedItem, Spy spy) {
        String originalFileName = processedItem.getOriginalFileName();
        String logFileName = logFileNameFactory.createLogFileName(originalFileName);
        return writeData(logFileName, spy);
    }

    @Override
    public SpyReportMeta writeData(Spy spy) {
        String logFileName = logFileNameFactory.createLogFileName(StringUtils.EMPTY);
        return writeData(logFileName, spy);
    }

    private SpyReportMeta writeData(String logFileName, Spy spy) {
        String processDate = LocalDateTime.now(clock).format(AW_COMPATIBLE_DATE_FORMATTER);
        String path = Joiner.on(S3_PATH_DELIMITER)
                .join(ratesFileStorageConfig.getLogPath(), processDate, logFileName);
        String content = String.join("\n", spy.getData());
        s3FileStorage.put(ratesFileStorageConfig.getBucket(), path, content);
        return SpyReportMeta.builder()
                .reportPath(path)
                .build();
    }
}
