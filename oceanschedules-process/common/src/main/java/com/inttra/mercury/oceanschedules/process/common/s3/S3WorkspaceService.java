package com.inttra.mercury.oceanschedules.process.common.s3;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.CopyObjectRequest;
import com.amazonaws.services.s3.model.DeleteObjectRequest;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.ListObjectsRequest;
import com.amazonaws.services.s3.model.ObjectListing;
import com.amazonaws.services.s3.model.PutObjectRequest;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.transfer.TransferManager;
import com.amazonaws.services.s3.transfer.TransferManagerBuilder;
import com.amazonaws.services.s3.transfer.Upload;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.process.common.externalwrapper.exception.RecoverableException;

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
    private static final int OBJECT_LIMIT = 2000000;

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
    public void copyObject(String sourceBucket, String sourceFileName,
                           String targetBucket, String targetFileName) {
        try {
            s3Client.copyObject(sourceBucket, sourceFileName,
                    targetBucket,
                    targetFileName);
        } catch (SdkClientException ex) {
            throw new RecoverableException(ex);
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
    public PutObjectResult putObject(String bucket, String fileName, String content) {
        try {
            return s3Client.putObject(bucket, fileName, content);
        } catch (SdkClientException ex) {
            throw new RecoverableException(ex);
        }
    }

    /**
     * Create a file in a bucket
     *
     * @param bucket - Bucket location of S3 object
     * @param fileName - File name to be given to S3 object
     * @param sourceFile - File to be uploaded to S3
     */
    @Override
    public PutObjectResult putObject(String bucket, String fileName, File sourceFile) {
        try {
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucket, fileName, sourceFile);
            return s3Client.putObject(putObjectRequest);
        } catch (SdkClientException ex) {
            throw new RecoverableException(ex);
        }
    }

    /**
     * Create a file in a bucket
     *
     * @param bucket - Bucket location of S3 object
     * @param fileName - File name to be given to S3 object
     * @param sourceFile - File to be uploaded to S3
     * @param metadata - Metadata to be added to the file
     */
    @Override
    public PutObjectResult putObject(String bucket, String fileName, File sourceFile, ObjectMetadata metadata) {
        try {
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucket, fileName, sourceFile);
            putObjectRequest.setMetadata(metadata);
            return s3Client.putObject(putObjectRequest);
        } catch (SdkClientException ex) {
            throw new RecoverableException(ex);
        }
    }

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
        } catch (SdkClientException | InterruptedException e) {
            throw new RecoverableException(String.format("Unable to put object: bucket '%s' filename '%s'", bucket, fileName), e);
        }
    }

    /**
     * Perform a multi-part upload to S3.
     * Then assign metadata to S3 object (by copying the object to itself)
     * @param bucket - S3 bucket
     * @param keyName - S3 Object key name
     * @param file - File to be uploaded to S3
     * @param metadata - Metadata Object (contains information typically used by Appian Way)
     */
    public void multiPartUpload(String bucket, String keyName, File file, ObjectMetadata metadata ) {
        multiPartUpload(bucket, keyName, file);
        try {
            CopyObjectRequest copyRequest = new CopyObjectRequest(bucket, keyName, bucket, keyName)
                    .withNewObjectMetadata(metadata);
            s3Client.copyObject(copyRequest);
        } catch (SdkClientException e) {
            throw new RecoverableException(String.format("Unable to copy object with metadata object: bucket '%s' filename '%s' metadata '%s'", bucket, keyName, metadata), e);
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
    public String getContent(String bucket, String fileName) {
        try {
            S3Object s3object = s3Client.getObject(new GetObjectRequest(bucket, fileName));
            return read(s3object.getObjectContent());
        } catch (SdkClientException | UnableToReadS3Object e) {
            throw new RecoverableException(e);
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
    public void deleteObject(String bucket, String fileName) {
        try {
            s3Client.deleteObject(new DeleteObjectRequest(bucket, fileName));
        } catch (SdkClientException ex) {
            throw new RecoverableException(ex);
        }
    }

    /**
     * Get an S3 Object Listing for given bucket and "folder" (S3 prefix)
     *
     * @param bucket Source bucket
     * @param folder S3 prefix name
     * @param pathDelimiter If provided, limits results to common prefixes
     */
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
        } catch (SdkClientException ex) {
            throw new RecoverableException(ex);
        }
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
        // set a limit for the number of objects to be returned
        // Avoids the potential of looping through a bucket with millions of objects
        // Ideally, inbound files should not exceed 100,000 files
        Set<String> paths = new HashSet<>();
        try {
            ListObjectsRequest listObjectRequest = new ListObjectsRequest()
                    .withBucketName(bucket)
                    .withPrefix(folder)
                    .withDelimiter(S3_PATH_DELIMITER);
            ObjectListing objectListing = s3Client.listObjects(listObjectRequest);
            paths.addAll(objectListing.getCommonPrefixes());
            while (objectListing.isTruncated() && paths.size() < OBJECT_LIMIT) {
                objectListing = s3Client.listNextBatchOfObjects(objectListing);
                paths.addAll(objectListing.getCommonPrefixes());
            }
            if (paths.size() >= OBJECT_LIMIT) {
                throw new IndexOutOfBoundsException(String.format("Retrieved too many S3 objects %d in %s/%s", paths.size(), bucket, folder));
            }
        } catch (SdkClientException ex) {
            throw new RecoverableException(ex);
        }
        return new ArrayList<>(paths);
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
            throw new RecoverableException(ex);
        }
        return new ArrayList<>(summaries);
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
