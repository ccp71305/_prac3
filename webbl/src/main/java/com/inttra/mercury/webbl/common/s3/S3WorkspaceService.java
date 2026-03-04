package com.inttra.mercury.webbl.common.s3;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cloudsdk.storage.api.StorageClient;
import com.inttra.mercury.cloudsdk.storage.api.StorageObject;
import com.inttra.mercury.webbl.externalwrapper.exception.UnrecoverableAWSException;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * S3 workspace service implementation using cloud-sdk-api StorageClient.
 * Migrated from AWS SDK 1.x AmazonS3 to cloud-sdk-api abstraction.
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
     * Copy the file from one bucket to another.
     *
     * @param sourceBucket   source bucket name
     * @param sourceFileName source file key
     * @param targetBucket   target bucket name
     * @param targetFileName target file key
     */
    @Override
    public void copyObject(String sourceBucket, String sourceFileName,
                           String targetBucket, String targetFileName) {
        try {
            boolean success = storageClient.copyObject(sourceBucket, sourceFileName, targetBucket, targetFileName);
            if (!success) {
                throw new UnrecoverableAWSException(
                        String.format("Unable to copy object: %s/%s -> %s/%s", sourceBucket, sourceFileName, targetBucket, targetFileName));
            }
        } catch (UnrecoverableAWSException e) {
            throw e;
        } catch (Exception e) {
            String errorMessage = String.format("Unable to copy object: %s/%s -> %s/%s",
                    sourceBucket, sourceFileName, targetBucket, targetFileName);
            throw new UnrecoverableAWSException(errorMessage, e);
        }
    }

    /**
     * Create a file in a bucket.
     *
     * @param bucket   bucket name
     * @param fileName file key
     * @param content  file content as string
     */
    @Override
    public void putObject(String bucket, String fileName, String content) {
        try {
            storageClient.putObject(bucket, fileName, content);
        } catch (Exception e) {
            String errorMessage = String.format("Unable to put object: bucket '%s' filename '%s'", bucket, fileName);
            throw new UnrecoverableAWSException(errorMessage, e);
        }
    }

    /**
     * Get content of the file in a bucket as String (UTF-8).
     *
     * @param bucket   bucket name
     * @param fileName file key
     * @return file content as string
     */
    @Override
    public String getContent(String bucket, String fileName) {
        try {
            return storageClient.getContent(bucket, fileName, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new UnrecoverableAWSException(
                    String.format("Unable read object: %s/%s", bucket, fileName), e);
        }
    }

    /**
     * Get content of the file in a bucket with specified charset.
     *
     * @param bucket   bucket name
     * @param fileName file key
     * @param charset  character set for decoding
     * @return file content as string
     * @throws IOException if an I/O error occurs
     */
    @Override
    public String getContent(String bucket, String fileName, Charset charset) throws IOException {
        try {
            return storageClient.getContent(bucket, fileName, charset);
        } catch (Exception e) {
            throw new IOException(
                    String.format("Unable read object: %s/%s", bucket, fileName), e);
        }
    }

    /**
     * Get content of the file in a bucket as byte array.
     *
     * @param bucket   bucket name
     * @param fileName file key
     * @return file content as byte array
     * @throws IOException if an I/O error occurs
     */
    public byte[] getContentAsBytes(String bucket, String fileName) throws IOException {
        try {
            StorageObject storageObject = storageClient.getObject(bucket, fileName);
            if (storageObject == null || storageObject.getContent() == null) {
                throw new IOException(
                        String.format("Unable read object: %s/%s (object or content is null)", bucket, fileName));
            }
            try (InputStream inputStream = storageObject.getContent()) {
                return inputStream.readAllBytes();
            }
        } catch (Exception e) {
            throw new IOException(
                    String.format("Unable read object: %s/%s", bucket, fileName), e);
        }
    }

    /**
     * Upload a file to a bucket.
     *
     * @param bucket   bucket name
     * @param fileName file key
     * @param file     the file to upload
     */
    public void putObject(String bucket, String fileName, File file) {
        try {
            storageClient.putObject(bucket, fileName, file);
        } catch (Exception e) {
            throw new UnrecoverableAWSException(
                    String.format("Unable to put object: %s/%s", bucket, fileName), e);
        }
    }
}
