package com.inttra.mercury.rates.batch.infrastructure.logging;

import com.google.inject.Inject;
import com.inttra.mercury.rates.batch.infrastructure.InformationLogger;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.S3FileStorage;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Getter
public class S3InformationLogger implements InformationLogger {
    private static final String S3_PATH_DELIMITER = "/";
    private static final String INFO = "INFO";
    private static final String DEBUG = "DEBUG";
    private static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss SSS";

    private final S3FileStorage s3FileStorage;
    private final String bucket;
    private final String folder;
    private final List<String> messages = new ArrayList<>();

    @Inject
    public S3InformationLogger(S3FileStorage s3FileStorage, String bucket, String folder) {
        this.s3FileStorage = s3FileStorage;
        this.bucket = bucket;
        this.folder = folder;
    }

    @Override
    public void addInfoLog(String message) {
        if (log.isInfoEnabled()) {
            addWithDate(INFO, message);
            log.info(message);
        }
    }

    @Override
    public void addDebugLog(String message) {
        if (log.isDebugEnabled()) {
            addWithDate(DEBUG, message);
            log.debug(message);
        }
    }

    @Override
    public void addErrorLog(String message) {
        if (log.isErrorEnabled()) {
            log.error(message);
        }
    }

    @Override
    public void addErrorLog(String message, Exception ex) {
        if (log.isErrorEnabled()) {
            log.error(message, ex);
        }
    }

    @Override
    public void save() {
        if (!messages.isEmpty()) {
            String filename = UUID.randomUUID().toString();
            String path = folder + S3_PATH_DELIMITER + filename + ".log";
            String content = messages.stream().collect(Collectors.joining("\n"));
            s3FileStorage.put(bucket, path, content);

            messages.clear();
        }
    }

    private void addWithDate(String level, String message) {
        StringBuilder str = new StringBuilder();
        str.append(level).append(" [").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern(DATE_FORMAT)))
                .append("] - ").append(message);

        messages.add(str.toString());
    }
}
