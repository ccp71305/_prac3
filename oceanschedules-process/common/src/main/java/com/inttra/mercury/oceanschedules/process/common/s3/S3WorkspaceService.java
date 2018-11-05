package com.inttra.mercury.oceanschedules.process.common.s3;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.DeleteObjectRequest;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.ListObjectsRequest;
import com.amazonaws.services.s3.model.ObjectListing;
import com.amazonaws.services.s3.model.PutObjectRequest;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.amazonaws.services.s3.transfer.TransferManager;
import com.amazonaws.services.s3.transfer.TransferManagerBuilder;
import com.amazonaws.services.s3.transfer.Upload;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.AWSUtil;
import com.inttra.mercury.oceanschedules.process.common.externalwrapper.exception.UnrecoverableAWSException;
import com.inttra.mercury.oceanschedules.process.common.externalwrapper.guice.annotation.ExternalCall;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@Singleton
public class S3WorkspaceService implements WorkspaceService {

    public final static String S3_PATH_DELIMITER = "/";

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
     * Create a file in a bucket
     *
     * @param bucket - Bucket location of S3 object
     * @param fileName - File name to be given to S3 object
     * @param sourceFile - File to be uploaded to S3
     */
    @Override
    @ExternalCall(maxAttempts = 3, retryableException = SdkClientException.class)
    public PutObjectResult putObject(String bucket, String fileName, File sourceFile) {
        PutObjectResult putObjectResult;
        try {
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucket, fileName, sourceFile);
            putObjectResult = s3Client.putObject(putObjectRequest);
        } catch (SdkClientException e) {
            if (!AWSUtil.isRetryable(e)) {
                String errorMessage = String.format("Unable to put object: bucket '%s' filename '%s'", bucket, fileName);
                throw new UnrecoverableAWSException(errorMessage, e);
            }

            throw e;
        }

        return putObjectResult;
    }

    @ExternalCall(maxAttempts = 3, retryableException = SdkClientException.class)
    public void multiPartUpload(String bucket, String fileName, File file) {
        TransferManager transferManager = TransferManagerBuilder.
                standard().
                withS3Client(s3Client).
                withMultipartUploadThreshold((long) 5 * 1024 * 1025).
                withMinimumUploadPartSize((long) 5 * 1024 * 1025).
                withExecutorFactory(() -> Executors.newFixedThreadPool(5)).
                build();
        Upload upload = transferManager.upload(bucket, fileName, file);
        try {
            upload.waitForCompletion();
        } catch (SdkClientException e) {
            if (!AWSUtil.isRetryable(e)) {
                throw new UnrecoverableAWSException(String.format("Unable to put object: bucket '%s' filename '%s'", bucket, fileName), e);
            }
            throw e;
        } catch (InterruptedException e) {
            throw new RuntimeException(String.format("Unable to put object: bucket '%s' filename '%s'", bucket, fileName), e);
        }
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

    /**
     * Delete object from S3 bucket
     *
     * @param bucket S3 bucket name
     * @param fileName S3 object name
     */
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

    /**
     * Get an S3 Object Listing for given bucket and "folder" (S3 prefix)
     *
     * @param bucket Source bucket
     * @param folder S3 prefix name
     * @param pathDelimiter If provided, limits results to common prefixes
     */
    @ExternalCall(maxAttempts = 3, retryableException = SdkClientException.class)
    public ObjectListing getObjectListing(String bucket, String folder, String pathDelimiter) {
        try {
            ListObjectsRequest listObjectRequest;
            if (pathDelimiter != null) {
                listObjectRequest = new ListObjectsRequest()
                        .withBucketName(bucket)
                        .withPrefix(folder)
                        .withDelimiter(pathDelimiter);
            } else {
                listObjectRequest = new ListObjectsRequest()
                        .withBucketName(bucket)
                        .withPrefix(folder);
            }
            return s3Client.listObjects(listObjectRequest);
        } catch (SdkClientException e) {
            if (!AWSUtil.isRetryable(e)) {
                throw new UnrecoverableAWSException(String.format("Unable to list objects for: %s/%s", bucket, folder), e);
            }
            throw e;
        }
    }

    /**
     * List "sub folders" (common prefixes) within an S3 folder
     * Assumes "/" will be used as path separator
     *
     * @param bucket Source bucket
     * @param folder S3 prefix name
     */
    @ExternalCall(maxAttempts = 3, retryableException = SdkClientException.class)
    public List<String> listSubFolders(String bucket, String folder) {
        folder = addPrefixDelimiter(folder);
        // set a limit for the number of objects to be returned
        // Avoids the potential of looping through a bucket with millions of objects
        // Ideally, inbound files should not exceed 100,000 files
        int objectLimit = 100000;
        Set<String> paths = new HashSet<>();
        try {
            ListObjectsRequest listObjectRequest = new ListObjectsRequest()
                    .withBucketName(bucket)
                    .withPrefix(folder)
                    .withDelimiter(S3_PATH_DELIMITER);
            ObjectListing objectListing = s3Client.listObjects(listObjectRequest);
            paths.addAll(objectListing.getCommonPrefixes());
            while (objectListing.isTruncated() && paths.size() < objectLimit) {
                objectListing = s3Client.listNextBatchOfObjects(objectListing);
                paths.addAll(objectListing.getCommonPrefixes());
            }
            if (paths.size() >= objectLimit) {
                throw new IndexOutOfBoundsException(String.format("Retrieved too many S3 objects %d in %s/%s", paths.size(), bucket, folder));
            }
        } catch (SdkClientException e) {
            if (!AWSUtil.isRetryable(e)) {
                throw new UnrecoverableAWSException(String.format("Unable to list objects for: %s/%s", bucket, folder), e);
            }
            throw e;
        }
        return new ArrayList<>(paths);
    }

    /**
     * Get list of objects for a bucket and folder
     *
     * @param bucket Source bucket
     * @param folder S3 prefix name
     */
    @ExternalCall(maxAttempts = 3, retryableException = SdkClientException.class)
    public List<S3ObjectSummary> getS3Objects(String bucket, String folder) {
        // set a limit for the number of objects to be returned
        // Avoids the potential of looping through a bucket with millions of objects
        // Ideally, inbound files should not exceed 100,000 files
        int objectLimit = 100000;
        List<S3ObjectSummary> summaries = new ArrayList<>();
        try {
            ListObjectsRequest listObjectRequest = new ListObjectsRequest()
                    .withBucketName(bucket)
                    .withPrefix(folder);
            ObjectListing objectListing = s3Client.listObjects(listObjectRequest);
            summaries.addAll(objectListing.getObjectSummaries());
            while (objectListing.isTruncated() && summaries.size() < objectLimit) {
                objectListing = s3Client.listNextBatchOfObjects(objectListing);
                summaries.addAll(objectListing.getObjectSummaries());
            }
            if (summaries.size() >= objectLimit) {
                throw new IndexOutOfBoundsException(String.format("Retrieved too many S3 objects %d", summaries.size()));
            }
        } catch (SdkClientException e) {
            if (!AWSUtil.isRetryable(e)) {
                throw new UnrecoverableAWSException(String.format("Unable to list objects for: %s/%s", bucket, folder), e);
            }
            throw e;
        }
        return summaries;
    }

    private String addPrefixDelimiter(String prefix) {
        if (!prefix.endsWith(S3_PATH_DELIMITER)) {
            prefix += S3_PATH_DELIMITER;
        }
        return prefix;
    }

    /**
     * Create and initialze an S3 multipart upload process
     *
     * @param destinationBucket - Bucket where the object is to be saced
     * @param destinationObjectName - Name of objected to be saved
     * @return MultiPartUploader - Object for managing the upload process (upload, complete, abort)
     */
    public MultiPartUploader createMultiPartUploader(String destinationBucket, String destinationObjectName) {
        MultiPartUploader uploader = new MultiPartUploader(s3Client, destinationBucket, destinationObjectName);
        uploader.initializeRequest();
        return uploader;
    }

    public ObjectListing getNextObjectListingBatch(ObjectListing objectListing) {
        if (objectListing == null) {
            return null;
        }
        return s3Client.listNextBatchOfObjects(objectListing);
    }

}
