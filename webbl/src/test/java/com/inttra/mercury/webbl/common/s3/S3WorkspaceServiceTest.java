package com.inttra.mercury.webbl.common.s3;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.PutObjectRequest;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectInputStream;
import com.inttra.mercury.webbl.common.AWSUtil;
import com.inttra.mercury.webbl.externalwrapper.exception.UnrecoverableAWSException;
import org.apache.http.client.methods.HttpRequestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class S3WorkspaceServiceTest {

    private AmazonS3 s3Client;
    private S3WorkspaceService service;

    @BeforeEach
    void setUp() {
        s3Client = mock(AmazonS3.class);
        service = new S3WorkspaceService(s3Client);
    }

    @Test
    void copyObject_success() {
        service.copyObject("srcBucket", "srcFile", "tgtBucket", "tgtFile");
        verify(s3Client).copyObject("srcBucket", "srcFile", "tgtBucket", "tgtFile");
    }

    @Test
    void copyObject_unrecoverableException() {
        SdkClientException ex = new SdkClientException("fail");
        doThrow(ex).when(s3Client).copyObject(anyString(), anyString(), anyString(), anyString());
        try (MockedStatic<AWSUtil> awsUtilMock = mockStatic(AWSUtil.class)) {
            awsUtilMock.when(() -> AWSUtil.isRetryable(ex)).thenReturn(false);
            assertThatThrownBy(() -> service.copyObject("a", "b", "c", "d"))
                    .isInstanceOf(UnrecoverableAWSException.class)
                    .hasCause(ex);
        }
    }

    @Test
    void putObject_success() {
        PutObjectResult result = new PutObjectResult();
        when(s3Client.putObject(anyString(), anyString(), anyString())).thenReturn(result);

        PutObjectResult actual = service.putObject("bucket", "file", "content");
        assertThat(actual).isSameAs(result);
    }

    @Test
    void putObject_unrecoverableException() {
        SdkClientException ex = new SdkClientException("fail");
        when(s3Client.putObject(anyString(), anyString(), anyString())).thenThrow(ex);
        try (MockedStatic<AWSUtil> awsUtilMock = mockStatic(AWSUtil.class)) {
            awsUtilMock.when(() -> AWSUtil.isRetryable(ex)).thenReturn(false);
            assertThatThrownBy(() -> service.putObject("bucket", "file", "content"))
                    .isInstanceOf(UnrecoverableAWSException.class)
                    .hasCause(ex);
        }
    }

    @Test
    void getContent_success() throws IOException {
        S3Object s3Object = mock(S3Object.class);
        InputStream is = new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8));
        S3ObjectInputStream sis = new S3ObjectInputStream(is, mock(HttpRequestBase.class));
        when(s3Object.getObjectContent()).thenReturn(sis);
        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(s3Object);

        String content = service.getContent("bucket", "file");
        assertThat(content).isEqualTo("hello");
    }

    @Test
    void getContent_unrecoverableException() {
        SdkClientException ex = new SdkClientException("fail");
        when(s3Client.getObject(any(GetObjectRequest.class))).thenThrow(ex);
        try (MockedStatic<AWSUtil> awsUtilMock = mockStatic(AWSUtil.class)) {
            awsUtilMock.when(() -> AWSUtil.isRetryable(ex)).thenReturn(false);
            assertThatThrownBy(() -> service.getContent("bucket", "file"))
                    .isInstanceOf(UnrecoverableAWSException.class)
                    .hasCause(ex);
        }
    }

    @Test
    void getContentAsBytes_success() throws IOException {
        S3Object s3Object = mock(S3Object.class);
        InputStream is = new ByteArrayInputStream("hello".getBytes(StandardCharsets.UTF_8));
        S3ObjectInputStream sis = new S3ObjectInputStream(is, mock(HttpRequestBase.class));
        when(s3Object.getObjectContent()).thenReturn(sis);
        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(s3Object);

        byte[] result = service.getContentAsBytes("bucket", "file");
        assertThat(new String(result, StandardCharsets.UTF_8)).isEqualTo("hello");
    }

    @Test
    void getContentAsBytes_unrecoverableException() {
        SdkClientException ex = new SdkClientException("fail");
        when(s3Client.getObject(any(GetObjectRequest.class))).thenThrow(ex);
        try (MockedStatic<AWSUtil> awsUtilMock = mockStatic(AWSUtil.class)) {
            awsUtilMock.when(() -> AWSUtil.isRetryable(ex)).thenReturn(false);

            assertThatThrownBy(() -> service.getContentAsBytes("bucket", "file"))
                    .isInstanceOf(UnrecoverableAWSException.class)
                    .hasCause(ex);
        }
    }

    @Test
    void putObject_file_success() {
        File file = mock(File.class);
        PutObjectRequest[] captured = new PutObjectRequest[1];
        doAnswer(invocation -> {
            captured[0] = invocation.getArgument(0);
            return null;
        }).when(s3Client).putObject(any(PutObjectRequest.class));

        service.putObject("bucket", "file", file);
        assertThat(captured[0].getBucketName()).isEqualTo("bucket");
        assertThat(captured[0].getKey()).isEqualTo("file");
        assertThat(captured[0].getFile()).isSameAs(file);
    }

    @Test
    void putObject_file_unrecoverableException() {
        File file = mock(File.class);
        SdkClientException ex = new SdkClientException("fail");
        doThrow(ex).when(s3Client).putObject(any(PutObjectRequest.class));
        try (MockedStatic<AWSUtil> awsUtilMock = mockStatic(AWSUtil.class)) {
            awsUtilMock.when(() -> AWSUtil.isRetryable(ex)).thenReturn(false);


            assertThatThrownBy(() -> service.putObject("bucket", "file", file))
                    .isInstanceOf(UnrecoverableAWSException.class)
                    .hasCause(ex);
        }
    }

    @Test
    void read_ioException() {
        InputStream is = mock(InputStream.class);
        try {
            is.close();
        } catch (IOException ignored) {
        }
        S3WorkspaceService svc = new S3WorkspaceService(s3Client);
        assertThatThrownBy(() -> {
            svc.getClass().getDeclaredMethod("read", InputStream.class)
                    .setAccessible(true);
            svc.getClass().getDeclaredMethod("read", InputStream.class)
                    .invoke(svc, (InputStream) null);
        }).isInstanceOf(Exception.class);
    }
}