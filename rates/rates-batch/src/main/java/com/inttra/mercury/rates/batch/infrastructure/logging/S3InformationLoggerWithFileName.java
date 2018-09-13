package com.inttra.mercury.rates.batch.infrastructure.logging;

import com.google.inject.Inject;
import com.inttra.mercury.rates.batch.infrastructure.InformationLogger;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.S3FileStorage;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
public class S3InformationLoggerWithFileName implements InformationLogger {
    private final S3InformationLogger informationLogger;
    private String fileName;

    private static final String S3_PATH_DELIMITER = "/";

    @Inject
    public S3InformationLoggerWithFileName(S3InformationLogger informationLogger, String fileName) {
        this.informationLogger = informationLogger;
        this.fileName = fileName;
    }

    @Override
    public void addInfoLog(String message) {
        informationLogger.addInfoLog(message);
    }

    @Override
    public void addDebugLog(String message) {
        informationLogger.addDebugLog(message);
    }

    @Override
    public void addErrorLog(String message) {
        informationLogger.addErrorLog(message);
    }

    @Override
    public void addErrorLog(String message, Exception ex) {
        informationLogger.addErrorLog(message, ex);
    }

    @Override
    public void save() {
        if (!informationLogger.getMessages().isEmpty()) {
            String path = informationLogger.getFolder() + S3_PATH_DELIMITER
                    + fileName.substring(0, Math.min(fileName.length(), 10)) + "_" + System.currentTimeMillis() + ".log";
            String content = informationLogger.getMessages().stream().collect(Collectors.joining("\n"));
            informationLogger.getS3FileStorage().put(informationLogger.getBucket(), path, content);

            informationLogger.getMessages().clear();
        }
    }
}
