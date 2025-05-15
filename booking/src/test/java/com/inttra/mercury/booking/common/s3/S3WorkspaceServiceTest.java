package com.inttra.mercury.booking.common.s3;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectInputStream;
import com.inttra.mercury.booking.common.AWSUtil;
import com.inttra.mercury.booking.externalwrapper.exception.UnrecoverableAWSException;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public class S3WorkspaceServiceTest {
    @Test
    public void copyObject_throwsUnrecoverableAWSExceptionForNonRetryableError() {
        AmazonS3 mockS3Client = Mockito.mock(AmazonS3.class);
        S3WorkspaceService service = new S3WorkspaceService(mockS3Client);

        Mockito.doThrow(new SdkClientException("Non-retryable error"))
                .when(mockS3Client).copyObject("sourceBucket", "sourceFile", "targetBucket", "targetFile");

        try (MockedStatic<AWSUtil> mockedStatic = Mockito.mockStatic(AWSUtil.class)) {
            mockedStatic.when(() -> AWSUtil.isRetryable(Mockito.any(SdkClientException.class))).thenReturn(false);

            Assertions.assertThatThrownBy(() ->
                            service.copyObject("sourceBucket", "sourceFile", "targetBucket", "targetFile"))
                    .isInstanceOf(UnrecoverableAWSException.class)
                    .hasMessageContaining("Unable to copy object");
        }
    }

    @Test
    public void putObject_returnsPutObjectResultForValidInput() {
        AmazonS3 mockS3Client = Mockito.mock(AmazonS3.class);
        S3WorkspaceService service = new S3WorkspaceService(mockS3Client);

        PutObjectResult mockResult = new PutObjectResult();
        Mockito.when(mockS3Client.putObject("bucket", "fileName", "content")).thenReturn(mockResult);

        PutObjectResult result = service.putObject("bucket", "fileName", "content");

        Assertions.assertThat(result).isEqualTo(mockResult);
    }

    @Test
    public void getContent_returnsFileContentForValidInput() {
        AmazonS3 mockS3Client = Mockito.mock(AmazonS3.class);
        S3WorkspaceService service = new S3WorkspaceService(mockS3Client);

        S3Object mockS3Object = Mockito.mock(S3Object.class);
        S3ObjectInputStream mockInputStream = new S3ObjectInputStream(
                new ByteArrayInputStream("file content".getBytes()), null);
        Mockito.when(mockS3Object.getObjectContent()).thenReturn(mockInputStream);
        Mockito.when(mockS3Client.getObject(Mockito.any(GetObjectRequest.class))).thenReturn(mockS3Object);

        String content = service.getContent("bucket", "fileName");

        Assertions.assertThat(content).isEqualTo("file content");
    }

    @Test
    public void getContent_throwsUnrecoverableAWSExceptionForNonRetryableError() {
        AmazonS3 mockS3Client = Mockito.mock(AmazonS3.class);
        S3WorkspaceService service = new S3WorkspaceService(mockS3Client);

        Mockito.when(mockS3Client.getObject(Mockito.any(GetObjectRequest.class)))
                .thenThrow(new SdkClientException("Non-retryable error"));

        try (MockedStatic<AWSUtil> mockedStatic = Mockito.mockStatic(AWSUtil.class)) {
            mockedStatic.when(() -> AWSUtil.isRetryable(Mockito.any(SdkClientException.class))).thenReturn(false);

            Assertions.assertThatThrownBy(() -> service.getContent("bucket", "fileName"))
                    .isInstanceOf(UnrecoverableAWSException.class)
                    .hasMessageContaining("Unable read object");
        }
    }
}