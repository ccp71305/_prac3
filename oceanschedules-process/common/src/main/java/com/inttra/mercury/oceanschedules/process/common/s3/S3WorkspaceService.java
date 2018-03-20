package com.inttra.mercury.oceanschedules.process.common.s3;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.DeleteObjectRequest;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.amazonaws.services.s3.model.S3Object;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.AWSUtil;
import com.inttra.mercury.oceanschedules.process.common.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.oceanschedules.process.common.externalwrapper.exception.UnrecoverableAWSException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.stream.Collectors;

import static com.amazonaws.retry.RetryUtils.isClockSkewError;
import static com.amazonaws.retry.RetryUtils.isRetryableServiceException;
import static com.amazonaws.retry.RetryUtils.isThrottlingException;

@Singleton
public class S3WorkspaceService implements WorkspaceService {

    private final AmazonS3 s3Client;

    @Inject
    public S3WorkspaceService(AmazonS3 s3Client) {
        this.s3Client = s3Client;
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
    @ExternalCall(maxAttempts = 3, retryableException = SdkClientException.class)
    public void copyObject(String sourceBucket, String sourceFileName,
                           String targetBucket, String targetFileName) {
        try {
            s3Client.copyObject(sourceBucket, sourceFileName,
                    targetBucket,
                    targetFileName);
        } catch (SdkClientException e) {
            if (!AWSUtil.isRetryable(e)) {
                String errorMessage = String.format("Unable to copy object: %s/%s -> %s/%s", sourceBucket, sourceFileName, targetBucket, targetFileName);
                throw new UnrecoverableAWSException(errorMessage, e);
            }

            throw e;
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
    @ExternalCall(maxAttempts = 3, retryableException = SdkClientException.class)
    public PutObjectResult putObject(String bucket, String fileName, String content) {
        PutObjectResult putObjectResult;
        try {
            putObjectResult = s3Client.putObject(bucket, fileName, content);
        } catch (SdkClientException e) {
            if (!AWSUtil.isRetryable(e)) {
                String errorMessage = String.format("Unable to put object: bucket '%s' filename '%s'", bucket, fileName);
                throw new UnrecoverableAWSException(errorMessage, e);
            }

            throw e;
        }

        return putObjectResult;
    }

    /**
     * Get content of the file in a bucket
     *
     * @param bucket
     * @param fileName
     * @return
     * @throws Exception
     */
    @Override
    @ExternalCall(maxAttempts = 3, retryableException = {SdkClientException.class, UnableToReadS3Object.class})
    public String getContent(String bucket, String fileName) {
        try {
            S3Object s3object = s3Client.getObject(new GetObjectRequest(bucket, fileName));
            return read(s3object.getObjectContent());
        } catch (SdkClientException e) {
            if (!AWSUtil.isRetryable(e)) {
                throw new UnrecoverableAWSException(String.format("Unable read object: %s/%s", bucket, fileName), e);
            }
            throw e;
        }
    }

    private String read(InputStream input) {
        try (BufferedReader buffer = new BufferedReader(new InputStreamReader(input))) {
            return buffer.lines().collect(Collectors.joining("\n"));
        } catch (IOException e) {
            throw new UnableToReadS3Object("Unable to read S3 object due too unexpected I/O error", e);
        }
    }

    @Override
    @ExternalCall(maxAttempts = 3, retryableException = SdkClientException.class)
    public void deleteObject(String bucket, String fileName) {
        try {
            s3Client.deleteObject(new DeleteObjectRequest(bucket, fileName));
        } catch (SdkClientException e) {
            if (!AWSUtil.isRetryable(e)) {
                throw new UnrecoverableAWSException(String.format("Unable to delete object: %s/%s", bucket, fileName), e);
            }
            throw e;
        }
    }

}
