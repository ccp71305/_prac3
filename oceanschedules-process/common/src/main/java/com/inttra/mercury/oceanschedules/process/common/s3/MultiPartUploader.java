package com.inttra.mercury.oceanschedules.process.common.s3;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.AbortMultipartUploadRequest;
import com.amazonaws.services.s3.model.CompleteMultipartUploadRequest;
import com.amazonaws.services.s3.model.InitiateMultipartUploadRequest;
import com.amazonaws.services.s3.model.InitiateMultipartUploadResult;
import com.amazonaws.services.s3.model.PartETag;
import com.amazonaws.services.s3.model.UploadPartRequest;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.AWSUtil;
import com.inttra.mercury.oceanschedules.process.common.externalwrapper.exception.UnrecoverableAWSException;
import com.inttra.mercury.oceanschedules.process.common.externalwrapper.guice.annotation.ExternalCall;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class MultiPartUploader {

    private final static long PART_SIZE = 5242880; // Set part size to 5 MB.

    @Inject
    private AmazonS3 s3Client;

    private int totalParts = 0;
    private long totalContentSize = 0;
    private String bucket;
    private String objectName;
    private List<PartETag> partETags = new ArrayList<PartETag>();
    private InitiateMultipartUploadResult initResponse;

    public MultiPartUploader(String bucket, String objectName) {
        this.bucket = bucket;
        this.objectName = objectName;
    }

    public String getBucket() {
        return this.bucket;
    }
    public String getObjectName() {
        return this.objectName;
    }
    public InitiateMultipartUploadResult getInitResponse() {
        return this.initResponse;
    }
    public int getTotalParts() {
        return this.totalParts;
    }
    public List<PartETag> getPartETags() {
        return this.partETags;
    }
    public long getTotalContentSize() {
        return this.totalContentSize;
    }
    public void setS3Client(AmazonS3 s3Client) {
        this.s3Client = s3Client;
    }
    public AmazonS3 getS3Client() {
        return this.s3Client;
    }

    @ExternalCall(maxAttempts = 1, retryableException = SdkClientException.class)
    public void initializeRequest() {
        try {
            InitiateMultipartUploadRequest initRequest = new InitiateMultipartUploadRequest(bucket, objectName);
            this.initResponse = s3Client.initiateMultipartUpload(initRequest);
        } catch (SdkClientException e) {
            if (!AWSUtil.isRetryable(e)) {
                String errorMessage = String.format("Unable to initilize multipart upload to: s3://%s/%s ", bucket, objectName);
                throw new UnrecoverableAWSException(errorMessage, e);
            }
            throw e;
        }
    }

    @ExternalCall(maxAttempts = 1, retryableException = SdkClientException.class)
    public void uploadContent(String content) {
        long partSize = PART_SIZE;
        try {
            long contentLength = content.length();
            long currentPosition = 0;
            for (int i = 1; currentPosition < contentLength; i++) {

                // Last part can be less than 5 MB. Adjust part size.
                partSize = Math.min(partSize, (contentLength - currentPosition));

                String part = content.substring((int)currentPosition, (int)(currentPosition + partSize));
                InputStream partStream = new ByteArrayInputStream(part.getBytes());

                 // Create request to upload a part.
                UploadPartRequest uploadRequest = new UploadPartRequest()
                            .withBucketName(bucket).withKey(objectName)
                            .withUploadId(initResponse.getUploadId()).withPartNumber(i)
                            .withInputStream(partStream)
                            .withPartSize(partSize);

                // Upload part and add response to our list.
                partETags.add(s3Client.uploadPart(uploadRequest).getPartETag());

                currentPosition += partSize;
                totalContentSize += partSize;
                totalParts++;
            }
        } catch (SdkClientException e) {
            if (!AWSUtil.isRetryable(e)) {
                String errorMessage = String.format("Unable to upload part %d of multipart upload to: s3://%s/%s ", totalParts, bucket, objectName);
                throw new UnrecoverableAWSException(errorMessage, e);
            }
            throw e;
        }
    }

    @ExternalCall(maxAttempts = 1, retryableException = SdkClientException.class)
    public void completeUpload() {
        try {
            // Step 3: Complete.
            CompleteMultipartUploadRequest compRequest = new CompleteMultipartUploadRequest(
                    bucket,
                    objectName,
                    initResponse.getUploadId(),
                    partETags);

            s3Client.completeMultipartUpload(compRequest);
        } catch (SdkClientException e) {
            if (!AWSUtil.isRetryable(e)) {
                String errorMessage = String.format("Unable to complete multipart upload to: s3://%s/%s ", bucket, objectName);
                throw new UnrecoverableAWSException(errorMessage, e);
            }
            throw e;
        }
    }

    @ExternalCall(maxAttempts = 1, retryableException = SdkClientException.class)
    public void abortUpload() {
        try {
            AbortMultipartUploadRequest abortRequest = new AbortMultipartUploadRequest(
                    bucket, objectName, initResponse.getUploadId());

            s3Client.abortMultipartUpload(abortRequest);
        } catch (SdkClientException e) {
            if (!AWSUtil.isRetryable(e)) {
                String errorMessage = String.format("Unable to abort multipart upload to: s3://%s/%s ", bucket, objectName);
                throw new UnrecoverableAWSException(errorMessage, e);
            }
            throw e;
        }
    }
}
