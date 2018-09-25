package com.inttra.mercury.rates.batch.infrastructure.filestorage;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.S3Object;
import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.batch.infrastructure.FileStorage;
import com.inttra.mercury.rates.commons.infrastructure.retryer.RetryablePredicate;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.stream.Collectors;

@Slf4j
@Singleton
public class S3FileStorage implements FileStorage {
    private final AmazonS3 s3Client;

    @Inject
    public S3FileStorage(AmazonS3 s3Client) {
        this.s3Client = s3Client;
    }

    @Override
    public void put(String bucket, String path, String content) {
        try {
            s3Client.putObject(bucket, path, content);
        } catch (SdkClientException e) {
            if (!RetryablePredicate.isRetryable(e)) {
                String errorMessage = String.format("Unable to put object: bucket '%s' filename '%s'", bucket, path);
                throw new RuntimeException(errorMessage, e);
            }

            throw e;
        }
    }


    @Timed
    @Override
    public String get(String bucket, String fileName) {
        try {
            log.info("Started downloading object: {}/{}", bucket, fileName);
            S3Object s3object = s3Client.getObject(new GetObjectRequest(bucket, fileName));
            return read(s3object.getObjectContent());
        } catch (SdkClientException e) {
            log.error("Cannot download s3 file.", e);
            if (!RetryablePredicate.isRetryable(e)) {
                throw new RuntimeException(String.format("Unable read object: %s/%s", bucket, fileName), e);
            }
            throw e;
        }
    }

    @Override
    public String head(String bucket, String path, int sizeInBytes) {
        try {
            log.info("Started downloading object: {}/{}", bucket, path);
            S3Object s3object = s3Client.getObject(new GetObjectRequest(bucket, path)
                    .withRange(0, sizeInBytes));
            return read(s3object.getObjectContent());
        } catch (SdkClientException e) {
            log.error("Cannot download s3 file.", e);
            if (!RetryablePredicate.isRetryable(e)) {
                throw new RuntimeException(String.format("Unable read object: %s/%s", bucket, path), e);
            }
            throw e;
        }
    }

    private String read(InputStream input) {
        try (BufferedReader buffer = new BufferedReader(new InputStreamReader(input))) {
            return buffer.lines().collect(Collectors.joining("\n"));
        } catch (IOException e) {
            log.error("Cannot read file.", e);
            throw new RuntimeException("Unable to read S3 object due too unexpected I/O error", e);
        }
    }

}
