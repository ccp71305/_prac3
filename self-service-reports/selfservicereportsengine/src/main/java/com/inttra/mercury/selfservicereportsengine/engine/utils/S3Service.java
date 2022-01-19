package com.inttra.mercury.selfservicereportsengine.engine.utils;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.S3Object;
import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;

@Slf4j
public class S3Service {

    private final AmazonS3 s3Client;

    @Inject
    public S3Service(AmazonS3 s3Client) {
        this.s3Client = s3Client;
    }

    public InputStream getFile(String bucket, String fileKey) {
        try {
            S3Object s3object = s3Client.getObject(new GetObjectRequest(bucket, fileKey));
            return s3object.getObjectContent();
        }
        catch (SdkClientException ex) {
            throw new RuntimeException(String.format("Error while fetching file from S3 bucket %s - File - %s ", bucket, fileKey));
        }
    }
}
