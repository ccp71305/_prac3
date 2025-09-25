package com.inttra.mercury.txtracking.service;

import com.google.inject.Inject;
import com.inttra.mercury.cloudsdk.storage.api.StorageClient;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class S3SignatureService {
    private static final int S3_URL_SIGNATURE_EXPIRATION_IN_MINUTES = 60;
    private final StorageClient s3Client;

    @Inject
    public S3SignatureService(StorageClient s3Client) {
        this.s3Client = s3Client;
    }

    public String getPresignedUrl(String bucketName, String objectKey, String fileName) {
        
        Duration expiration = Duration.ofMinutes(S3_URL_SIGNATURE_EXPIRATION_IN_MINUTES);
        return s3Client.generatePresignedUrl(bucketName, objectKey, expiration, extractFileNameFromPath(fileName));
    }

    public void writeToS3(String bucket, String reportName, String content) {
        s3Client.putObject(bucket, reportName, content);
    }

    public void writeToS3(String bucket, String reportName, StringBuilder content, ByteArrayInputStream inputStream) {
        s3Client.putObject(bucket, reportName, inputStream, content.toString().getBytes(StandardCharsets.UTF_8).length);
    }
    
    /**
     * Extracts the file name from a given path by returning the substring after the last '/'.
     * Returns null if the input is null or empty.
     * If '/' is not present, returns the input as is.
     *
     * @param fullFilePath the full file path or name
     * @return the file name after the last '/', or null if input is invalid
     */
    private String extractFileNameFromPath(String fullFilePath) {
        if (fullFilePath == null || fullFilePath.isEmpty()) {
            return null;
        }
        int lastSlash = fullFilePath.lastIndexOf('/');
        if (lastSlash == -1 || lastSlash == fullFilePath.length() - 1) {
            return fullFilePath;
        }
        return fullFilePath.substring(lastSlash + 1);
    }
}