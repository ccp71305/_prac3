package com.inttra.mercury.booking.common.s3;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.util.IOUtils;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.common.AWSUtil;
import com.inttra.mercury.booking.externalwrapper.exception.UnrecoverableAWSException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.stream.Collectors;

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
     * @throws UnrecoverableAWSException
     * @throws SdkClientException
     */
    @Override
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

    @Override
    public String getContent(String bucket, String fileName, Charset charset) {
        S3Object s3object = s3Client.getObject(new GetObjectRequest(bucket, fileName));
        return read(s3object.getObjectContent(), charset);
    }

    private String read(InputStream input) {
        try (BufferedReader buffer = new BufferedReader(new InputStreamReader(input))) {
            return buffer.lines().collect(Collectors.joining("\n"));
        } catch (IOException e) {
            throw new UnableToReadS3Object("Unable to read S3 object due too unexpected I/O error", e);
        }
    }

    private String read(InputStream input, Charset charset) {
        try {
            byte[] byteArray = IOUtils.toByteArray(input);
            return new String(byteArray, charset);
        } catch (IOException e) {
            throw new com.inttra.mercury.shared.workspace.UnableToReadS3Object("Unable to read S3 object due to unexpected I/O error", e);
        }
    }

}
