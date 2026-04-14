package com.inttra.mercury.booking.common.s3;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.externalwrapper.exception.UnrecoverableAWSException;
import com.inttra.mercury.cloudsdk.storage.api.StorageClient;
import com.inttra.mercury.cloudsdk.storage.api.StorageObject;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.Charset;
import java.util.stream.Collectors;

/**
 * S3 workspace service implementation using cloud-sdk StorageClient.
 * Migrated from AWS SDK 1.x AmazonS3 to cloud-sdk-aws (AWS SDK 2.x wrapper).
 */
@Slf4j
@Singleton
public class S3WorkspaceService implements WorkspaceService {

    private final StorageClient storageClient;

    @Inject
    public S3WorkspaceService(StorageClient storageClient) {
        this.storageClient = storageClient;
    }

    /**
     * Copy the file from one bucket to another
     *
     * @param sourceBucket
     * @param sourceFileName
     * @param targetBucket
     * @param targetFileName
     */
    @Override
    public void copyObject(String sourceBucket, String sourceFileName,
                           String targetBucket, String targetFileName) {
        try {
            storageClient.copyObject(sourceBucket, sourceFileName,
                    targetBucket, targetFileName);
            log.debug("S3 object copied successfully: {}/{} -> {}/{}", sourceBucket, sourceFileName, targetBucket, targetFileName);
        } catch (Exception e) {
            String errorMessage = String.format("Unable to copy object: %s/%s -> %s/%s", sourceBucket, sourceFileName, targetBucket, targetFileName);
            log.error(errorMessage, e);
            throw new UnrecoverableAWSException(errorMessage, e);
        }
    }

    /**
     * Create a file in a bucket
     *
     * @param bucket
     * @param fileName
     * @param content
     */
    @Override
    public boolean putObject(String bucket, String fileName, String content) {
        try {
            storageClient.putObject(bucket, fileName, content);
            log.debug("S3 object put successfully: {}/{}", bucket, fileName);
            return true;
        } catch (Exception e) {
            String errorMessage = String.format("Unable to put object: bucket '%s' filename '%s'", bucket, fileName);
            log.error(errorMessage, e);
            throw new UnrecoverableAWSException(errorMessage, e);
        }
    }

    /**
     * Get content of the file in a bucket
     *
     * @param bucket
     * @param fileName
     * @return
     * @throws UnrecoverableAWSException
     */
    @Override
    public String getContent(String bucket, String fileName) {
        try {
            StorageObject storageObject = storageClient.getObject(bucket, fileName);
            return read(storageObject.getContent());
        } catch (Exception e) {
            log.error("Unable to read object: {}/{}", bucket, fileName, e);
            throw new UnrecoverableAWSException(String.format("Unable read object: %s/%s", bucket, fileName), e);
        }
    }

    @Override
    public String getContent(String bucket, String fileName, Charset charset) throws IOException {
        try {
            StorageObject storageObject = storageClient.getObject(bucket, fileName);
            return read(storageObject.getContent(), charset);
        } catch (Exception e) {
            log.error("Unable to read object: {}/{}", bucket, fileName, e);
            throw new IOException(String.format("Unable read object: %s/%s", bucket, fileName), e);
        }
    }

    private String read(InputStream input) {
        try (BufferedReader buffer = new BufferedReader(new InputStreamReader(input))) {
            return buffer.lines().collect(Collectors.joining("\n"));
        } catch (IOException | UncheckedIOException e) {
            throw new UnableToReadS3Object("Unable to read S3 object due to unexpected I/O error", e);
        }
    }

    private String read(InputStream input, Charset charset) throws IOException {
        try (InputStream is = input) {
            byte[] byteArray = is.readAllBytes();
            return new String(byteArray, charset);
        }
    }

}
