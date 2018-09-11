package com.inttra.mercury.oceanschedules.util.s3;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.ListObjectsRequest;
import com.amazonaws.services.s3.model.ObjectListing;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.util.AWSUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
public class S3Service {

    public static final String S3_PATH_DELIMITER = "/";
    private static final int s3ObjectListLimit = 100000;
    private static final int retryLimit = 3;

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
        while (retries++ < retryLimit) {
            try {
                ListObjectsRequest listObjectRequest = new ListObjectsRequest()
                        .withBucketName(bucket)
                        .withPrefix(folder)
                        .withDelimiter(S3_PATH_DELIMITER);
                ObjectListing objectListing = s3Client.listObjects(listObjectRequest);
                paths.addAll(objectListing.getCommonPrefixes());
                while (objectListing.isTruncated() && paths.size() < s3ObjectListLimit) {
                    objectListing = s3Client.listNextBatchOfObjects(objectListing);
                    paths.addAll(objectListing.getCommonPrefixes());
                }
                if (paths.size() >= s3ObjectListLimit) {
                    throw new IndexOutOfBoundsException(String.format("Retrieved too many S3 objects %d for %s/%s", paths.size(), bucket, folder));
                }
                return new ArrayList<>(paths);
            } catch (SdkClientException e) {
                if (!AWSUtil.isRetryable(e)) {
                    throw new RuntimeException(String.format("Unable to list objects for: %s/%s", bucket, folder), e);
                } else {
                    log.error("Unable to list objects from S3 Attempt #{}", (retries + 1), e);
                }
            }
        }
        throw new RuntimeException("S3 Listing objects - Reached maximum number of retires");
    }

    private String addPrefixDelimiter(String prefix) {
        if (!prefix.endsWith(S3_PATH_DELIMITER)) {
            prefix += S3_PATH_DELIMITER;
        }
        return prefix;
    }

}
