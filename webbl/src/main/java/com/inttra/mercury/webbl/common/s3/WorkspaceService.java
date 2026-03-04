package com.inttra.mercury.webbl.common.s3;

import java.io.IOException;
import java.nio.charset.Charset;

/**
 * Interface for workspace storage operations.
 * Migrated from AWS SDK 1.x to cloud-sdk-api abstraction.
 */
public interface WorkspaceService {
    void copyObject(String sourceBucket, String sourceFileName,
                    String targetBucket, String targetFileName);

    void putObject(String bucket, String fileName, String content);

    String getContent(String bucket, String fileName) throws IOException;

    String getContent(String bucket, String fileName, Charset charset) throws IOException;
}
