package com.inttra.mercury.booking.common.s3;

import java.io.IOException;
import java.nio.charset.Charset;

/**
 * Abstraction for S3 workspace operations.
 * Migrated from AWS SDK 1.x PutObjectResult to boolean return type.
 */
public interface WorkspaceService {
    void copyObject(String sourceBucket, String sourceFileName,
                    String targetBucket, String targetFileName);

    boolean putObject(String bucket, String fileName, String content);

    String getContent(String bucket, String fileName) throws IOException;

    String getContent(String bucket, String fileName, Charset charset) throws IOException;
}
