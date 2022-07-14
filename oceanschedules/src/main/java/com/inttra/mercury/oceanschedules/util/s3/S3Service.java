package com.inttra.mercury.oceanschedules.util.s3;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.DeleteObjectsRequest;
import com.amazonaws.services.s3.model.DeleteObjectsResult;
import com.amazonaws.services.s3.model.ListObjectsRequest;
import com.amazonaws.services.s3.model.ObjectListing;
import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.exception.ProcessException;
import com.inttra.mercury.oceanschedules.util.AWSUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class S3Service {
    private static final int OBJECT_LIMIT = 2000000;
    public static final String S3_PATH_DELIMITER = "/";
    private static final int S3_OBJECT_LIST_LIMIT = 100000;
    private static final int RETRY_LIMIT = 3;

    private final AmazonS3 s3Client;

    @Inject
    public S3Service(AmazonS3 s3Client) {
        this.s3Client = s3Client;
    }

    /**
     * List "sub folders" (common prefixes) within an S3 folder
     * Assumes "/" will be used as path separator
     *
     * @param bucket Source bucket
     * @param folder S3 prefix name
     */
    public List<String> listSubFolders(String bucket, String folder) {
        folder = addPrefixDelimiter(folder);
        Set<String> paths = new HashSet<>();
        int retries = 0;
        while (retries++ < RETRY_LIMIT) {
            try {
                ListObjectsRequest listObjectRequest = new ListObjectsRequest()
                        .withBucketName(bucket)
                        .withPrefix(folder)
                        .withDelimiter(S3_PATH_DELIMITER);
                ObjectListing objectListing = s3Client.listObjects(listObjectRequest);
                paths.addAll(objectListing.getCommonPrefixes());
                while (objectListing.isTruncated() && paths.size() < S3_OBJECT_LIST_LIMIT) {
                    objectListing = s3Client.listNextBatchOfObjects(objectListing);
                    paths.addAll(objectListing.getCommonPrefixes());
                }
                if (paths.size() >= S3_OBJECT_LIST_LIMIT) {
                    throw new IndexOutOfBoundsException(String.format("Retrieved too many S3 objects %d for %s/%s", paths.size(), bucket, folder));
                }
                return new ArrayList<>(paths);
            } catch (SdkClientException e) {
                if (!AWSUtil.isRetryable(e)) {
                    throw new ProcessException(String.format("Unable to list objects for: %s/%s", bucket, folder), e);
                } else {
                    log.error("Unable to list objects from S3 Attempt #{}", retries, e);
                }
            }
        }
        throw new ProcessException("S3 Listing objects failure - Reached maximum number of retires");
    }

    private String addPrefixDelimiter(String prefix) {
        if (!prefix.endsWith(S3_PATH_DELIMITER)) {
            prefix += S3_PATH_DELIMITER;
        }
        return prefix;
    }

    public int deleteFolder(String sourceBucket, String sourceFolder) {
        sourceFolder = addPrefixDelimiter(sourceFolder);
        int retries = 0;
        int deletedObjects;
        while (retries++ < RETRY_LIMIT) {
            try {
                ListObjectsRequest listObjectRequest = new ListObjectsRequest()
                        .withBucketName(sourceBucket)
                        .withPrefix(sourceFolder);
                ObjectListing objectListing = s3Client.listObjects(listObjectRequest);
                deletedObjects = deleteObjectListing(sourceBucket, objectListing);
                while (objectListing.isTruncated()) {
                    objectListing = s3Client.listNextBatchOfObjects(objectListing);
                    deletedObjects += deleteObjectListing(sourceBucket, objectListing);
                }
                return deletedObjects;
            } catch (SdkClientException e) {
                if (!AWSUtil.isRetryable(e)) {
                    throw new ProcessException(String.format("Unable to list objects for delete in path: %s/%s", sourceBucket, sourceFolder), e);
                } else {
                    log.error("Unable to list objects for delete in path: {}/{}, attempt #{}", sourceBucket, sourceFolder, retries, e);
                }
            }
        }
        throw new ProcessException("S3 Listing objects for delete failure - Reached maximum number of retires");
    }

    private int deleteObjectListing(String bucket, ObjectListing objectListing) {
        int retries = 0;
        while (retries++ < RETRY_LIMIT) {
            try {
                List<DeleteObjectsRequest.KeyVersion> keys =
                        objectListing.getObjectSummaries()
                        .parallelStream()
                        .map(s3ObjectSummary -> new DeleteObjectsRequest.KeyVersion(s3ObjectSummary.getKey()))
                        .collect(Collectors.toList());
                log.debug("Deleting {} objects from bucket {}", keys.size(), bucket);
                DeleteObjectsRequest multiObjectDeleteRequest = new DeleteObjectsRequest(bucket)
                        .withKeys(keys)
                        .withQuiet(false);

                DeleteObjectsResult deleteObjectsResult = s3Client.deleteObjects(multiObjectDeleteRequest);
                int successfulDeletes = deleteObjectsResult.getDeletedObjects().size();
                log.debug("{} objects successfully deleted.", successfulDeletes);
                return successfulDeletes;
            } catch (SdkClientException e) {
                if (!AWSUtil.isRetryable(e)) {
                    throw new ProcessException(String.format("Unable to delete %d objects from bucket %s", objectListing.getObjectSummaries().size(), bucket), e);
                } else {
                    log.error("Unable to delete objects from bucket {}, attempt #{}", bucket, retries, e);
                }
            }
        }
        throw new ProcessException("S3 Delete objects failure - Reached maximum number of retires");
    }

    /**
     * Get list of objects for a bucket and folder
     *
     * @param bucket Source bucket
     * @param folder S3 prefix name
     */
    public List<S3ObjectSummary> getS3Objects(String bucket, String folder) {
        // set a limit for the number of objects to be returned
        // Avoids the potential of looping through a bucket with millions of objects
        // Ideally, inbound files should not exceed 100,000 files
        Set<S3ObjectSummary> summaries = new HashSet<>();
        try {
            ListObjectsRequest listObjectRequest = new ListObjectsRequest()
                    .withBucketName(bucket)
                    .withPrefix(folder);
            ObjectListing objectListing = s3Client.listObjects(listObjectRequest);
            summaries.addAll(objectListing.getObjectSummaries());
            while (objectListing.isTruncated() && summaries.size() < OBJECT_LIMIT) {
                objectListing = s3Client.listNextBatchOfObjects(objectListing);
                summaries.addAll(objectListing.getObjectSummaries());
            }
            if (summaries.size() >= OBJECT_LIMIT) {
                throw new IndexOutOfBoundsException(String.format("Retrieved too many S3 objects %d", summaries.size()));
            }
        } catch (SdkClientException ex) {
            throw new ProcessException(ex);
        }
        return new ArrayList<>(summaries);
    }

    /**
     * Copy the file from one bucket to another
     *
     * @param sourceBucket
     * @param sourceFileName
     * @param targetBucket
     * @param targetFileName
     */
    public void copyObject(String sourceBucket, String sourceFileName,
                           String targetBucket, String targetFileName) {
        try {
            s3Client.copyObject(sourceBucket, sourceFileName,
                    targetBucket,
                    targetFileName);
        } catch (SdkClientException ex) {
            throw new ProcessException(ex);
        }
    }

}
