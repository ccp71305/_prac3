package com.inttra.mercury.booking.common.s3;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectInputStream;
import com.inttra.mercury.booking.common.AWSUtil;
import com.inttra.mercury.booking.externalwrapper.exception.UnrecoverableAWSException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class S3WorkspaceServiceTest {

    @Mock
    private AmazonS3 s3Client;

    @Mock
    private S3Object s3Object;

    private S3WorkspaceService s3WorkspaceService;

    @BeforeEach
    public void setUp() {
        s3WorkspaceService = new S3WorkspaceService(s3Client);
    }

    @Test
    public void constructor_withS3Client_createsInstance() {
        S3WorkspaceService service = new S3WorkspaceService(s3Client);
        assertNotNull(service);
    }

    @Test
    public void copyObject_withValidParameters_copiesSuccessfully() {
        String sourceBucket = "source-bucket";
        String sourceFileName = "source.txt";
        String targetBucket = "target-bucket";
        String targetFileName = "target.txt";

        s3WorkspaceService.copyObject(sourceBucket, sourceFileName, targetBucket, targetFileName);

        verify(s3Client).copyObject(sourceBucket, sourceFileName, targetBucket, targetFileName);
    }

    @Test
    public void copyObject_withRetryableException_throwsSdkClientException() {
        String sourceBucket = "source-bucket";
        String sourceFileName = "source.txt";
        String targetBucket = "target-bucket";
        String targetFileName = "target.txt";
        SdkClientException retryableException = new SdkClientException("Retryable error");

        try (MockedStatic<AWSUtil> awsUtilMock = Mockito.mockStatic(AWSUtil.class)) {
            awsUtilMock.when(() -> AWSUtil.isRetryable(retryableException)).thenReturn(true);
            when(s3Client.copyObject(anyString(), anyString(), anyString(), anyString()))
                    .thenThrow(retryableException);

            assertThrows(SdkClientException.class, () ->
                    s3WorkspaceService.copyObject(sourceBucket, sourceFileName, targetBucket, targetFileName));
        }
    }

    @Test
    public void copyObject_withNonRetryableException_throwsUnrecoverableAWSException() {
        String sourceBucket = "source-bucket";
        String sourceFileName = "source.txt";
        String targetBucket = "target-bucket";
        String targetFileName = "target.txt";
        SdkClientException nonRetryableException = new SdkClientException("Non-retryable error");

        try (MockedStatic<AWSUtil> awsUtilMock = Mockito.mockStatic(AWSUtil.class)) {
            awsUtilMock.when(() -> AWSUtil.isRetryable(nonRetryableException)).thenReturn(false);
            when(s3Client.copyObject(anyString(), anyString(), anyString(), anyString()))
                    .thenThrow(nonRetryableException);

            UnrecoverableAWSException exception = assertThrows(UnrecoverableAWSException.class, () ->
                    s3WorkspaceService.copyObject(sourceBucket, sourceFileName, targetBucket, targetFileName));

            assertTrue(exception.getMessage().contains("Unable to copy object"));
            assertTrue(exception.getMessage().contains(sourceBucket));
            assertTrue(exception.getMessage().contains(sourceFileName));
            assertTrue(exception.getMessage().contains(targetBucket));
            assertTrue(exception.getMessage().contains(targetFileName));
            assertEquals(nonRetryableException, exception.getCause());
        }
    }

    @Test
    public void putObject_withValidParameters_returnsResult() {
        String bucket = "test-bucket";
        String fileName = "test.txt";
        String content = "test content";
        PutObjectResult expectedResult = new PutObjectResult();

        when(s3Client.putObject(bucket, fileName, content)).thenReturn(expectedResult);

        PutObjectResult result = s3WorkspaceService.putObject(bucket, fileName, content);

        assertSame(expectedResult, result);
        verify(s3Client).putObject(bucket, fileName, content);
    }

    @Test
    public void putObject_withRetryableException_throwsSdkClientException() {
        String bucket = "test-bucket";
        String fileName = "test.txt";
        String content = "test content";
        SdkClientException retryableException = new SdkClientException("Retryable error");

        try (MockedStatic<AWSUtil> awsUtilMock = Mockito.mockStatic(AWSUtil.class)) {
            awsUtilMock.when(() -> AWSUtil.isRetryable(retryableException)).thenReturn(true);
            when(s3Client.putObject(anyString(), anyString(), anyString()))
                    .thenThrow(retryableException);

            assertThrows(SdkClientException.class, () ->
                    s3WorkspaceService.putObject(bucket, fileName, content));
        }
    }

    @Test
    public void putObject_withNonRetryableException_throwsUnrecoverableAWSException() {
        String bucket = "test-bucket";
        String fileName = "test.txt";
        String content = "test content";
        SdkClientException nonRetryableException = new SdkClientException("Non-retryable error");

        try (MockedStatic<AWSUtil> awsUtilMock = Mockito.mockStatic(AWSUtil.class)) {
            awsUtilMock.when(() -> AWSUtil.isRetryable(nonRetryableException)).thenReturn(false);
            when(s3Client.putObject(anyString(), anyString(), anyString()))
                    .thenThrow(nonRetryableException);

            UnrecoverableAWSException exception = assertThrows(UnrecoverableAWSException.class, () ->
                    s3WorkspaceService.putObject(bucket, fileName, content));

            assertTrue(exception.getMessage().contains("Unable to put object"));
            assertTrue(exception.getMessage().contains(bucket));
            assertTrue(exception.getMessage().contains(fileName));
            assertEquals(nonRetryableException, exception.getCause());
        }
    }

    @Test
    public void getContent_withValidParameters_returnsContent() {
        String bucket = "test-bucket";
        String fileName = "test.txt";
        String expectedContent = "line1\nline2\nline3";
        InputStream inputStream = new ByteArrayInputStream(expectedContent.getBytes());
        S3ObjectInputStream s3InputStream = new S3ObjectInputStream(inputStream, null);

        ArgumentCaptor<GetObjectRequest> requestCaptor = ArgumentCaptor.forClass(GetObjectRequest.class);
        when(s3Client.getObject(requestCaptor.capture())).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(s3InputStream);

        String result = s3WorkspaceService.getContent(bucket, fileName);

        assertEquals(expectedContent, result);
        GetObjectRequest capturedRequest = requestCaptor.getValue();
        assertEquals(bucket, capturedRequest.getBucketName());
        assertEquals(fileName, capturedRequest.getKey());
    }

    @Test
    public void getContent_withRetryableException_throwsSdkClientException() {
        String bucket = "test-bucket";
        String fileName = "test.txt";
        SdkClientException retryableException = new SdkClientException("Retryable error");

        try (MockedStatic<AWSUtil> awsUtilMock = Mockito.mockStatic(AWSUtil.class)) {
            awsUtilMock.when(() -> AWSUtil.isRetryable(retryableException)).thenReturn(true);
            when(s3Client.getObject(any(GetObjectRequest.class))).thenThrow(retryableException);

            assertThrows(SdkClientException.class, () ->
                    s3WorkspaceService.getContent(bucket, fileName));
        }
    }

    @Test
    public void getContent_withNonRetryableException_throwsUnrecoverableAWSException() {
        String bucket = "test-bucket";
        String fileName = "test.txt";
        SdkClientException nonRetryableException = new SdkClientException("Non-retryable error");

        try (MockedStatic<AWSUtil> awsUtilMock = Mockito.mockStatic(AWSUtil.class)) {
            awsUtilMock.when(() -> AWSUtil.isRetryable(nonRetryableException)).thenReturn(false);
            when(s3Client.getObject(any(GetObjectRequest.class))).thenThrow(nonRetryableException);

            UnrecoverableAWSException exception = assertThrows(UnrecoverableAWSException.class, () ->
                    s3WorkspaceService.getContent(bucket, fileName));

            assertTrue(exception.getMessage().contains("Unable read object"));
            assertTrue(exception.getMessage().contains(bucket));
            assertTrue(exception.getMessage().contains(fileName));
            assertEquals(nonRetryableException, exception.getCause());
        }
    }

    @Test
    public void getContent_withIOException_throwsUncheckedIOException() throws IOException {
        String bucket = "test-bucket";
        String fileName = "test.txt";
        InputStream faultyInputStream = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("Simulated I/O error");
            }
        };
        S3ObjectInputStream s3InputStream = new S3ObjectInputStream(faultyInputStream, null);

        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(s3InputStream);

        // BufferedReader.lines() wraps IOException in UncheckedIOException
        assertThrows(java.io.UncheckedIOException.class, () ->
                s3WorkspaceService.getContent(bucket, fileName));
    }

    @Test
    public void getContentWithCharset_withValidParameters_returnsContent() throws IOException {
        String bucket = "test-bucket";
        String fileName = "test.txt";
        String expectedContent = "test content with special chars: ñ é ü";
        Charset charset = StandardCharsets.UTF_8;
        InputStream inputStream = new ByteArrayInputStream(expectedContent.getBytes(charset));
        S3ObjectInputStream s3InputStream = new S3ObjectInputStream(inputStream, null);

        ArgumentCaptor<GetObjectRequest> requestCaptor = ArgumentCaptor.forClass(GetObjectRequest.class);
        when(s3Client.getObject(requestCaptor.capture())).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(s3InputStream);

        String result = s3WorkspaceService.getContent(bucket, fileName, charset);

        assertEquals(expectedContent, result);
        GetObjectRequest capturedRequest = requestCaptor.getValue();
        assertEquals(bucket, capturedRequest.getBucketName());
        assertEquals(fileName, capturedRequest.getKey());
    }

    @Test
    public void getContentWithCharset_withDifferentCharset_returnsCorrectContent() throws IOException {
        String bucket = "test-bucket";
        String fileName = "test.txt";
        String content = "Special characters: Ø Å Æ";
        Charset charset = StandardCharsets.ISO_8859_1;
        InputStream inputStream = new ByteArrayInputStream(content.getBytes(charset));
        S3ObjectInputStream s3InputStream = new S3ObjectInputStream(inputStream, null);

        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(s3InputStream);

        String result = s3WorkspaceService.getContent(bucket, fileName, charset);

        assertEquals(content, result);
    }

    @Test
    public void getContentWithCharset_withIOException_propagatesException() throws IOException {
        String bucket = "test-bucket";
        String fileName = "test.txt";
        Charset charset = StandardCharsets.UTF_8;
        InputStream faultyInputStream = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("Simulated I/O error");
            }
        };
        S3ObjectInputStream s3InputStream = new S3ObjectInputStream(faultyInputStream, null);

        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(s3InputStream);

        assertThrows(IOException.class, () ->
                s3WorkspaceService.getContent(bucket, fileName, charset));
    }

    @Test
    public void getContent_withEmptyFile_returnsEmptyString() {
        String bucket = "test-bucket";
        String fileName = "empty.txt";
        InputStream inputStream = new ByteArrayInputStream(new byte[0]);
        S3ObjectInputStream s3InputStream = new S3ObjectInputStream(inputStream, null);

        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(s3InputStream);

        String result = s3WorkspaceService.getContent(bucket, fileName);

        assertEquals("", result);
    }

    @Test
    public void getContent_withMultipleLines_preservesNewlines() {
        String bucket = "test-bucket";
        String fileName = "multiline.txt";
        String content = "line1\nline2\nline3\nline4";
        InputStream inputStream = new ByteArrayInputStream(content.getBytes());
        S3ObjectInputStream s3InputStream = new S3ObjectInputStream(inputStream, null);

        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(s3InputStream);

        String result = s3WorkspaceService.getContent(bucket, fileName);

        assertEquals(content, result);
    }
}