package com.inttra.mercury.emailservice.service;

import com.google.inject.Inject;
import com.inttra.mercury.cloudsdk.storage.api.StorageClient;

import java.time.Duration;

public class S3SignatureService {
    private static final int S3_URL_SIGNATURE_EXPIRATION_IN_MINUTES = 60;
    
    @Inject
    private StorageClient s3Client;

    public String getPresignedUrl(String bucketName, String objectKey) {
        return s3Client.generatePresignedUrl(
            bucketName, 
            objectKey, 
            Duration.ofMinutes(S3_URL_SIGNATURE_EXPIRATION_IN_MINUTES),
            null
        );
    }
}