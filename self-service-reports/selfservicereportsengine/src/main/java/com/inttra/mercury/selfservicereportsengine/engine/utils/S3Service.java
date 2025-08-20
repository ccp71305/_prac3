package com.inttra.mercury.selfservicereportsengine.engine.utils;

import com.inttra.mercury.cloudsdk.storage.api.StorageClient;
import software.amazon.awssdk.core.exception.SdkClientException;

import com.google.inject.Inject;
import com.inttra.mercury.cloudsdk.storage.api.StorageObject;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;

@Slf4j
public class S3Service {
    
    private final StorageClient s3Client;

    @Inject
    public S3Service(StorageClient s3Client) {
        this.s3Client = s3Client;
    }

    public InputStream getFile(String bucket, String fileKey) {
        try {
            StorageObject storageObject = s3Client.getObject(bucket, fileKey);
            return storageObject.getContent();
        }
        catch (SdkClientException ex) {
            throw new RuntimeException(String.format("Error while fetching file from S3 bucket %s - File - %s ", bucket, fileKey));
        }
    }
}
