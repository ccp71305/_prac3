package com.inttra.mercury.booking.common.s3;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectInputStream;
import com.inttra.mercury.booking.common.AWSUtil;
import com.inttra.mercury.booking.externalwrapper.exception.UnrecoverableAWSException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.mockito.Mockito.*;

public class S3WorkspaceServiceTest {

    @Mock
    private AmazonS3 s3Client;

    private S3WorkspaceService s3WorkspaceService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        s3WorkspaceService = new S3WorkspaceService(s3Client);
    }

    @Test
    public void copyObjectSucceeds() {
        String sourceBucket = "source-bucket";
        String sourceFileName = "source-file";
        String targetBucket = "target-bucket";
        String targetFileName = "target-file";

        s3WorkspaceService.copyObject(sourceBucket, sourceFileName, targetBucket, targetFileName);

        verify(s3Client).copyObject(sourceBucket, sourceFileName, targetBucket, targetFileName);
    }

    @Test
    public void copyObjectThrowsUnrecoverableAWSException() {
        String sourceBucket = "source-bucket";
        String sourceFileName = "source-file";
        String targetBucket = "target-bucket";
        String targetFileName = "target-file";

        doThrow(new SdkClientException("Non-retryable error")).when(s3Client).copyObject(sourceBucket, sourceFileName, targetBucket, targetFileName);

        try (MockedStatic<AWSUtil> mockedAWSUtil = mockStatic(AWSUtil.class)) {
            mockedAWSUtil.when(() -> AWSUtil.isRetryable(any())).thenReturn(false);

            Assertions.assertThrows(UnrecoverableAWSException.class, () ->
                    s3WorkspaceService.copyObject(sourceBucket, sourceFileName, targetBucket, targetFileName)
            );
        }
    }

    @Test
    public void putObjectSucceeds() {
        String bucket = "bucket";
        String fileName = "file";
        String content = "content";
        PutObjectResult result = mock(PutObjectResult.class);

        when(s3Client.putObject(bucket, fileName, content)).thenReturn(result);

        PutObjectResult actualResult = s3WorkspaceService.putObject(bucket, fileName, content);

        Assertions.assertEquals(result, actualResult);
    }

    @Test
    public void putObjectThrowsUnrecoverableAWSException() {
        String bucket = "bucket";
        String fileName = "file";
        String content = "content";

        doThrow(new SdkClientException("Non-retryable error")).when(s3Client).putObject(bucket, fileName, content);

        try (MockedStatic<AWSUtil> mockedAWSUtil = mockStatic(AWSUtil.class)) {
            mockedAWSUtil.when(() -> AWSUtil.isRetryable(any())).thenReturn(false);

            Assertions.assertThrows(UnrecoverableAWSException.class, () ->
                    s3WorkspaceService.putObject(bucket, fileName, content)
            );
        }
    }

    @Test
    public void getContentReturnsContent() {
        String bucket = "bucket";
        String fileName = "file";
        String content = "file content";
        S3Object s3Object = mock(S3Object.class);

        when(s3Client.getObject(new GetObjectRequest(bucket, fileName))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(new S3ObjectInputStream(
                new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)), null));

        String result = s3WorkspaceService.getContent(bucket, fileName);

        Assertions.assertEquals(content, result);
    }

    @Test
    public void getContentThrowsUnrecoverableAWSException() {
        String bucket = "bucket";
        String fileName = "file";

        doThrow(new SdkClientException("Non-retryable error")).when(s3Client).getObject(new GetObjectRequest(bucket, fileName));

        try (MockedStatic<AWSUtil> mockedAWSUtil = mockStatic(AWSUtil.class)) {
            mockedAWSUtil.when(() -> AWSUtil.isRetryable(any())).thenReturn(false);

            Assertions.assertThrows(UnrecoverableAWSException.class, () ->
                    s3WorkspaceService.getContent(bucket, fileName)
            );
        }
    }

    @Test
    public void getContentWithCharsetReturnsContent() throws IOException {
        String bucket = "bucket";
        String fileName = "file";
        String content = "file content";
        S3Object s3Object = mock(S3Object.class);

        when(s3Client.getObject(new GetObjectRequest(bucket, fileName))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(new S3ObjectInputStream(
                new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)), null));

        String result = s3WorkspaceService.getContent(bucket, fileName, StandardCharsets.UTF_8);

        Assertions.assertEquals(content, result);
    }
}