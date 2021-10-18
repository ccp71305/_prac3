package com.inttra.mercury.watermill.commons.s3;

import com.amazonaws.services.s3.model.PutObjectResult;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.Map;

public interface WorkspaceService {
    void copyObject(String sourceBucket, String sourceFileName,
                    String targetBucket, String targetFileName);

    PutObjectResult putObject(String bucket, String fileName, String content);

    PutObjectResult putObject(String bucket, String fileName, byte[] content);

    String getContent(String bucket, String fileName) throws IOException;

    String getContent(String bucket, String fileName, Charset charset) throws IOException;

    S3ObjectWrapper getS3ObjectWrapper(String bucket, String fileName);

    void copyObjectWithMetaDate(String sourceBucket, String sourceFileName, String targetBucket, String targetFileName,
                                Map<String, String> metaDataMap);

    Map<String, String> getMetaData(String bucket, String fileName);

    void copyS3FileToFileSystem(String bucket, String s3Key, String fileName);

    InputStream getS3InputStream(String bucket, String fileName);

    PutObjectResult putObjectWithMetaData(String bucket, String fileName, byte[] content, Map<String, String> metaDataMap);
}
