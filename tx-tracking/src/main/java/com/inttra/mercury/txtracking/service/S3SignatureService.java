package com.inttra.mercury.txtracking.service;

import com.amazonaws.HttpMethod;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.GeneratePresignedUrlRequest;
import com.amazonaws.services.s3.model.ResponseHeaderOverrides;
import com.google.inject.Inject;

import java.net.URL;

public class S3SignatureService {
    private static int S3_URL_SIGNATURE_EXPIRATION_IN_MINUTES = 60;
    private AmazonS3 s3Client;

    @Inject
    public S3SignatureService() {
        this.s3Client = AmazonS3ClientBuilder.defaultClient();
    }

    public String getPresignedUrl(String bucketName, String objectKey, String fileName) {
        java.util.Date expiration = new java.util.Date();
        long expTimeMillis = expiration.getTime();
        expTimeMillis += 1000 * 60 * S3_URL_SIGNATURE_EXPIRATION_IN_MINUTES;
        expiration.setTime(expTimeMillis);
        
        GeneratePresignedUrlRequest generatePresignedUrlRequest =
                new GeneratePresignedUrlRequest(bucketName, objectKey)
                        .withMethod(HttpMethod.GET)
                        .withExpiration(expiration);

        if(fileName != null){
            generatePresignedUrlRequest = generatePresignedUrlRequest
                    .withResponseHeaders( new ResponseHeaderOverrides().withContentDisposition(fileName));
        }
        URL url = s3Client.generatePresignedUrl(generatePresignedUrlRequest);
        return url.toString();
    }
    public void writeToS3(String bucket, String reportName, String content) {
        s3Client.putObject(bucket, reportName, content);
    }
}