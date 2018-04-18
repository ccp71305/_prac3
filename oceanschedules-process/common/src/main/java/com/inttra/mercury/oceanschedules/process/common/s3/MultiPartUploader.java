package com.inttra.mercury.oceanschedules.process.common.s3;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.AbortMultipartUploadRequest;
import com.amazonaws.services.s3.model.CompleteMultipartUploadRequest;
import com.amazonaws.services.s3.model.InitiateMultipartUploadRequest;
import com.amazonaws.services.s3.model.InitiateMultipartUploadResult;
import com.amazonaws.services.s3.model.PartETag;
import com.amazonaws.services.s3.model.UploadPartRequest;
import com.amazonaws.services.s3.model.UploadPartResult;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.AWSUtil;
import com.inttra.mercury.oceanschedules.process.common.externalwrapper.exception.UnrecoverableAWSException;
import com.inttra.mercury.oceanschedules.process.common.externalwrapper.guice.annotation.ExternalCall;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.ProcessingException;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * This class will provide access to uploading large files via S3s multipart upload process
 * The intent is to create a new instance of the class each time a file upload is needed using a factory method
 * After instantiation, there are three steps to upload a file
 * 1. Initialize upload
 * 2. Upload parts of a file
 * 3. Complete or abort file upload
 *
 * It is important to perform step 3 to avoid additional storage charges from Amazon
 */
@Slf4j
public class MultiPartUploader {

    private final static long PART_SIZE = 5242880; // Set part size to 5 MB.

    private final AmazonS3 s3Client;
    private final String bucket;
    private final String objectName;

    private int totalParts = 0;
    private long totalContentSize = 0;
    private List<PartETag> partETags = new ArrayList<PartETag>();
    private InitiateMultipartUploadResult initResponse;

    private MultiPartUploader(AmazonS3 s3Client, String bucket, String objectName) {
        this.s3Client = s3Client;
        this.bucket = bucket;
        this.objectName = objectName;
    }

    /**
     * Create a new instance of MultiPartUploader
     * @param s3Client - Amazon S3 client
     * @param destinationBucket - Buckent name where the file contents will be stored
     * @param destinationObjectName - Object name where contents will be stored
     * @return
     */
    public static MultiPartUploader create(AmazonS3 s3Client, String destinationBucket, String destinationObjectName) {
        return new MultiPartUploader(s3Client, destinationBucket, destinationObjectName);
    }

    /**
     * Get destination bucket name where contents will be stored
     * @return String
     */
    public String getBucket() {
        return this.bucket;
    }

    /**
     * Get destination object name where contents will be stored
     * @return String
     */
    public String getObjectName() {
        return this.objectName;
    }

    /**
     * Get the response from initial multipart upload request
     * @return InitiateMultipartUploadResult
     */
    public InitiateMultipartUploadResult getInitResponse() {
        return this.initResponse;
    }

    /**
     * Get total number of parts which were uploaded
     * @return int
     */
    public int getTotalParts() {
        return this.totalParts;
    }

    /**
     * Get list PartETags - results of uploaded parts
     * @return
     */
    public List<PartETag> getPartETags() {
        return this.partETags;
    }

    /**
     * Get total content size uploaded to S3
     * @return
     */
    public long getTotalContentSize() {
        return this.totalContentSize;
    }

    /**
     * Request multipart upload - Must be called prior to performing any other functions
     */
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

    /**
     * Upload given content in parts.
     * Each part will be 5M in size
     * @param content - Content to be uploaded
     */
    @ExternalCall(maxAttempts = 1, retryableException = SdkClientException.class)
    public void uploadContent(String content) {
        if (Strings.isNullOrEmpty(content)) {
            throw new IllegalArgumentException("Content must not be null or empty");
        }
        if (initResponse == null) {
            throw new ProcessingException("Must execute initializeRequest() prior to uploading parts");
        }
        long partSize = PART_SIZE;
        try {
            long contentLength = content.length();
            long currentPosition = 0;
            while(currentPosition < contentLength) {
                totalParts++;

                // Last part can be less than 5 MB. Adjust part size.
                partSize = Math.min(partSize, (contentLength - currentPosition));
                InputStream partStream = getNextPartAsStream(content, currentPosition, partSize);

                 // Create request to upload a part.
                String uploadId = initResponse.getUploadId();
                UploadPartRequest uploadRequest = new UploadPartRequest()
                            .withBucketName(bucket)
                            .withKey(objectName)
                            .withUploadId(uploadId)
                            .withPartNumber(totalParts)
                            .withInputStream(partStream)
                            .withPartSize(partSize);

                // Upload part and add response to our list.
                UploadPartResult uploadPartResult = s3Client.uploadPart(uploadRequest);
                partETags.add(uploadPartResult.getPartETag());

                currentPosition += partSize;
                totalContentSize += partSize;
            }
        } catch (SdkClientException e) {
            if (!AWSUtil.isRetryable(e)) {
                String errorMessage = String.format("Unable to upload part %d of multipart upload to: s3://%s/%s ", totalParts, bucket, objectName);
                throw new UnrecoverableAWSException(errorMessage, e);
            }
            throw e;
        }
    }

    private InputStream getNextPartAsStream(String content, long currentPosition, long partSize) {
        String part = content.substring((int)currentPosition, (int)(currentPosition + partSize));
        return new ByteArrayInputStream(part.getBytes());
    }

    /**
     * Complete multipart upload
     */
    @ExternalCall(maxAttempts = 1, retryableException = SdkClientException.class)
    public void completeUpload() {
        if (initResponse == null) {
            throw new ProcessingException("Must execute initializeRequest() prior to completing upload");
        }
        if (partETags == null || partETags.size() == 0) {
            throw new ProcessingException("No parts were uploaded. Cannot complete upload until at least one part is uploaded");
        }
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

    /**
     * Abort multipart upload
     */
    @ExternalCall(maxAttempts = 1, retryableException = SdkClientException.class)
    public void abortUpload() {
        if (initResponse == null) {
            throw new ProcessingException("Must execute initializeRequest() prior to aborting upload");
        }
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
