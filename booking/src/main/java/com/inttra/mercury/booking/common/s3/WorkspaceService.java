package com.inttra.mercury.booking.common.s3;

import com.amazonaws.services.s3.model.PutObjectResult;

import java.io.IOException;
import java.nio.charset.Charset;

public interface WorkspaceService {
    void copyObject(String sourceBucket, String sourceFileName,
                    String targetBucket, String targetFileName);

    PutObjectResult putObject(String bucket, String fileName, String content);

    String getContent(String bucket, String fileName) throws IOException;

    String getContent(String bucket, String fileName, Charset charset) throws IOException;
}
