package com.inttra.mercury.oceanschedules.process.common.s3;

import com.amazonaws.services.s3.model.ObjectListing;
import com.amazonaws.services.s3.model.PutObjectResult;

import java.io.IOException;

public interface WorkspaceService {
    void copyObject(String sourceBucket, String sourceFileName,
                    String targetBucket, String targetFileName);

    PutObjectResult putObject(String bucket, String fileName, String content);

    String getContent(String bucket, String fileName) throws IOException;

    void deleteObject(String bucket, String fileName);

    ObjectListing getObjectListing (String bucket, String folder, String pathDelimiter);
}
