package com.inttra.mercury.oceanschedules.process.common.eventhandler.logging;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;


import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import lombok.extern.slf4j.Slf4j;

/**
 * Maintains a list of "messages" which can be persisted to S3
 * A "message" can be any serializable object
 */
@Slf4j
@Singleton
public class InformationLogger {


    public static final String INFO_TAG = "INFO";
    public static final String WARN_TAG = "WARNING";
    public static final String ERROR_TAG = "ERROR";
    private static final String TAG_DELIMETER = ":";
    private final static String S3_PREFIX = "s3://";
    private final S3WorkspaceService s3WorkspaceService;
    private final List<String> messages = Collections.synchronizedList(new ArrayList<>());
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    private static final String localTempFolder = "/tmp";
    private File reportFile;
    private BufferedWriter reportWriter;

    @Inject
    public InformationLogger(S3WorkspaceService s3WorkspaceService) {
        this.s3WorkspaceService = s3WorkspaceService;
    }

    private String createFilename(String folder) {
        String filename = UUID.randomUUID().toString();
        return folder +
                S3WorkspaceService.S3_PATH_DELIMITER +
                filename +
                ".json";
    }

    /**
     * Save list of messages as a JSON formatted file to S3
     *
     * @param bucket - S3 bucket name
     * @param folder - S3 prefix
     * @param clearList - Indicator to clear list after persisting
     * True means to clear list
     * False means to maintain list as is
     * @return String - Filename of persisted S3 object (format: folder/UUUID.json )
     */
    public String saveToS3(String bucket, String folder, boolean clearList) {
        if (Strings.isNullOrEmpty(folder)) {
            throw new IllegalArgumentException("Folder name is required");
        }
        if (Strings.isNullOrEmpty(bucket)) {
            throw new IllegalArgumentException("S3 Bucket name is required");
        }

        String key = createFilename(folder);
        String content = String.join("\n", messages);
        s3WorkspaceService.putObject(bucket, key, content);
        if (clearList) {
            clearList();
        }
        return key;
    }

    /**
     * Adds a string message to list of messages
     *
     * @param message - String content to be recorded
     */
    public void addMessage(String message) {
        messages.add(message);
    }

    /**
     * Returns an immutable copy of message list
     */
    public List<String> getMessageList() {
        return messages;
    }

    /**
     * Clears list
     */
    public void clearList() {
        messages.clear();
    }

    public void addInfoLog(String message) {
        addMessage(ZonedDateTime.now(ZoneId.of("UTC")).format(dateTimeFormatter) + " " + INFO_TAG + TAG_DELIMETER + " " + message);
        log.info(message);
    }

    public void addWarnLog(String message) {
        addMessage(ZonedDateTime.now(ZoneId.of("UTC")).format(dateTimeFormatter) + " " + WARN_TAG + TAG_DELIMETER + " " + message);
        log.warn(message);
    }

    public void addErrorLog(String message) {
        addMessage(ZonedDateTime.now(ZoneId.of("UTC")).format(dateTimeFormatter) + " " + ERROR_TAG + TAG_DELIMETER + " " + message);
        log.error(message);
    }

    public void addLog(String message) {
        addMessage(message);
        log.info(message);
    }

    public void startReport(String filename) throws IOException {
        reportFile = new File(localTempFolder + S3WorkspaceService.S3_PATH_DELIMITER + filename);
        reportFile.getParentFile().mkdirs();
        reportWriter = new BufferedWriter(new FileWriter(reportFile));
    }

    public void appendToReport(String content) throws IOException {
        reportWriter.append(content);
    }

    public String closeReportAndSaveToS3(String s3Bucket, String s3Folder) throws IOException {
        reportWriter.flush();
        reportWriter.close();
        String s3Filename = s3Folder + S3WorkspaceService.S3_PATH_DELIMITER + reportFile.getName();
        s3WorkspaceService.multiPartUpload(s3Bucket, s3Filename, reportFile);
        reportFile.delete();
        return S3_PREFIX + s3Bucket + S3WorkspaceService.S3_PATH_DELIMITER + s3Filename;
    }
}
