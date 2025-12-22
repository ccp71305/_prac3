package com.inttra.mercury.watermill.commons.s3;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.CopyObjectRequest;
import com.amazonaws.services.s3.model.GetObjectMetadataRequest;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectInputStream;

@ExtendWith(MockitoExtension.class)
class S3WorkspaceServiceTest {

    @Mock
    private AmazonS3 s3Client;

    private S3WorkspaceService service;

    @BeforeEach
    void setUp() {
        service = new S3WorkspaceService(s3Client);
    }

    @Test
    void shouldCopyObjectSuccessfully() {
        // Given
        String sourceBucket = "source-bucket";
        String sourceFileName = "source-file.txt";
        String targetBucket = "target-bucket";
        String targetFileName = "target-file.txt";

        // When
        service.copyObject(sourceBucket, sourceFileName, targetBucket, targetFileName);

        // Then
        verify(s3Client).copyObject(sourceBucket, sourceFileName, targetBucket, targetFileName);
    }

    @Test
    void shouldThrowRecoverableExceptionWhenCopyObjectFails() {
        // Given
        String sourceBucket = "source-bucket";
        String sourceFileName = "source-file.txt";
        String targetBucket = "target-bucket";
        String targetFileName = "target-file.txt";
        SdkClientException sdkException = new SdkClientException("S3 error");

        when(s3Client.copyObject(anyString(), anyString(), anyString(), anyString()))
                .thenThrow(sdkException);

        // When & Then
        RecoverableException exception = assertThrows(RecoverableException.class,
                () -> service.copyObject(sourceBucket, sourceFileName, targetBucket, targetFileName));
        assertEquals(sdkException, exception.getCause());
    }

    @Test
    void shouldCopyObjectWithMetadataSuccessfully() {
        // Given
        String sourceBucket = "source-bucket";
        String sourceFileName = "source-file.txt";
        String targetBucket = "target-bucket";
        String targetFileName = "target-file.txt";
        Map<String, String> metadata = new HashMap<>();
        metadata.put("key1", "value1");
        metadata.put("key2", "value2");

        // When
        service.copyObjectWithMetaDate(sourceBucket, sourceFileName, targetBucket, targetFileName, metadata);

        // Then
        ArgumentCaptor<CopyObjectRequest> requestCaptor = ArgumentCaptor.forClass(CopyObjectRequest.class);
        verify(s3Client).copyObject(requestCaptor.capture());

        CopyObjectRequest capturedRequest = requestCaptor.getValue();
        assertEquals(sourceBucket, capturedRequest.getSourceBucketName());
        assertEquals(sourceFileName, capturedRequest.getSourceKey());
        assertEquals(targetBucket, capturedRequest.getDestinationBucketName());
        assertEquals(targetFileName, capturedRequest.getDestinationKey());
        assertNotNull(capturedRequest.getNewObjectMetadata());
        assertEquals(metadata, capturedRequest.getNewObjectMetadata().getUserMetadata());
    }

    @Test
    void shouldThrowRecoverableExceptionWhenCopyObjectWithMetadataFails() {
        // Given
        Map<String, String> metadata = new HashMap<>();
        metadata.put("key", "value");
        SdkClientException sdkException = new SdkClientException("S3 error");

        when(s3Client.copyObject(any(CopyObjectRequest.class))).thenThrow(sdkException);

        // When & Then
        RecoverableException exception = assertThrows(RecoverableException.class,
                () -> service.copyObjectWithMetaDate("bucket", "source", "bucket", "target", metadata));
        assertEquals(sdkException, exception.getCause());
    }

    @Test
    void shouldPutObjectWithStringContentSuccessfully() {
        // Given
        String bucket = "test-bucket";
        String fileName = "test-file.txt";
        String content = "test content";
        PutObjectResult expectedResult = new PutObjectResult();

        when(s3Client.putObject(bucket, fileName, content)).thenReturn(expectedResult);

        // When
        PutObjectResult result = service.putObject(bucket, fileName, content);

        // Then
        assertEquals(expectedResult, result);
        verify(s3Client).putObject(bucket, fileName, content);
    }

    @Test
    void shouldThrowRecoverableExceptionWhenPutObjectWithStringFails() {
        // Given
        SdkClientException sdkException = new SdkClientException("S3 error");
        when(s3Client.putObject(anyString(), anyString(), anyString())).thenThrow(sdkException);

        // When & Then
        RecoverableException exception = assertThrows(RecoverableException.class,
                () -> service.putObject("bucket", "file", "content"));
        assertEquals(sdkException, exception.getCause());
    }

    @Test
    void shouldPutObjectWithByteArrayContentSuccessfully() {
        // Given
        String bucket = "test-bucket";
        String fileName = "test-file.txt";
        byte[] content = "test content".getBytes();
        PutObjectResult expectedResult = new PutObjectResult();

        when(s3Client.putObject(eq(bucket), eq(fileName), any(InputStream.class), any(ObjectMetadata.class)))
                .thenReturn(expectedResult);

        // When
        PutObjectResult result = service.putObject(bucket, fileName, content);

        // Then
        assertEquals(expectedResult, result);
        ArgumentCaptor<ObjectMetadata> metadataCaptor = ArgumentCaptor.forClass(ObjectMetadata.class);
        verify(s3Client).putObject(eq(bucket), eq(fileName), any(InputStream.class), metadataCaptor.capture());
        assertEquals(content.length, metadataCaptor.getValue().getContentLength());
    }

    @Test
    void shouldThrowRecoverableExceptionWhenPutObjectWithByteArrayFails() {
        // Given
        byte[] content = "test".getBytes();
        SdkClientException sdkException = new SdkClientException("S3 error");

        when(s3Client.putObject(anyString(), anyString(), any(InputStream.class), any(ObjectMetadata.class)))
                .thenThrow(sdkException);

        // When & Then
        RecoverableException exception = assertThrows(RecoverableException.class,
                () -> service.putObject("bucket", "file", content));
        assertEquals(sdkException, exception.getCause());
    }

    @Test
    void shouldPutObjectWithMetadataSuccessfully() {
        // Given
        String bucket = "test-bucket";
        String fileName = "test-file.txt";
        byte[] content = "test content".getBytes();
        Map<String, String> metadata = new HashMap<>();
        metadata.put("author", "test-user");
        metadata.put("version", "1.0");
        PutObjectResult expectedResult = new PutObjectResult();

        when(s3Client.putObject(eq(bucket), eq(fileName), any(InputStream.class), any(ObjectMetadata.class)))
                .thenReturn(expectedResult);

        // When
        PutObjectResult result = service.putObjectWithMetaData(bucket, fileName, content, metadata);

        // Then
        assertEquals(expectedResult, result);
        ArgumentCaptor<ObjectMetadata> metadataCaptor = ArgumentCaptor.forClass(ObjectMetadata.class);
        verify(s3Client).putObject(eq(bucket), eq(fileName), any(InputStream.class), metadataCaptor.capture());
        
        ObjectMetadata capturedMetadata = metadataCaptor.getValue();
        assertEquals(content.length, capturedMetadata.getContentLength());
        assertEquals(metadata, capturedMetadata.getUserMetadata());
    }

    @Test
    void shouldThrowRecoverableExceptionWhenPutObjectWithMetadataFails() {
        // Given
        byte[] content = "test".getBytes();
        Map<String, String> metadata = new HashMap<>();
        SdkClientException sdkException = new SdkClientException("S3 error");

        when(s3Client.putObject(anyString(), anyString(), any(InputStream.class), any(ObjectMetadata.class)))
                .thenThrow(sdkException);

        // When & Then
        RecoverableException exception = assertThrows(RecoverableException.class,
                () -> service.putObjectWithMetaData("bucket", "file", content, metadata));
        assertEquals(sdkException, exception.getCause());
    }

    @Test
    void shouldGetContentSuccessfully() {
        // Given
        String bucket = "test-bucket";
        String fileName = "test-file.txt";
        String expectedContent = "line1\nline2\nline3";
        
        S3Object s3Object = mock(S3Object.class);
        S3ObjectInputStream inputStream = new S3ObjectInputStream(
                new ByteArrayInputStream(expectedContent.getBytes()),
                null
        );
        
        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(inputStream);

        // When
        String result = service.getContent(bucket, fileName);

        // Then
        assertEquals(expectedContent, result);
        verify(s3Client).getObject(any(GetObjectRequest.class));
    }

    @Test
    void shouldThrowRecoverableExceptionWhenGetContentFailsWithSdkException() {
        // Given
        SdkClientException sdkException = new SdkClientException("S3 error");
        when(s3Client.getObject(any(GetObjectRequest.class))).thenThrow(sdkException);

        // When & Then
        RecoverableException exception = assertThrows(RecoverableException.class,
                () -> service.getContent("bucket", "file"));
        assertEquals(sdkException, exception.getCause());
    }

    @Test
    void shouldGetContentWithCharsetSuccessfully() {
        // Given
        String bucket = "test-bucket";
        String fileName = "test-file.txt";
        String expectedContent = "test content with special chars: ñáéíóú";
        Charset charset = StandardCharsets.UTF_8;
        
        S3Object s3Object = mock(S3Object.class);
        S3ObjectInputStream inputStream = new S3ObjectInputStream(
                new ByteArrayInputStream(expectedContent.getBytes(charset)),
                null
        );
        
        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(inputStream);

        // When
        String result = service.getContent(bucket, fileName, charset);

        // Then
        assertEquals(expectedContent, result);
        verify(s3Client).getObject(any(GetObjectRequest.class));
    }

    @Test
    void shouldThrowRecoverableExceptionWhenGetContentWithCharsetFails() {
        // Given
        SdkClientException sdkException = new SdkClientException("S3 error");
        when(s3Client.getObject(any(GetObjectRequest.class))).thenThrow(sdkException);

        // When & Then
        RecoverableException exception = assertThrows(RecoverableException.class,
                () -> service.getContent("bucket", "file", StandardCharsets.UTF_8));
        assertEquals(sdkException, exception.getCause());
    }

    @Test
    void shouldGetS3ObjectWrapperSuccessfully() {
        // Given
        String bucket = "test-bucket";
        String fileName = "test-file.txt";
        String content = "test content";
        Map<String, String> metadata = new HashMap<>();
        metadata.put("key", "value");
        
        S3Object s3Object = mock(S3Object.class);
        ObjectMetadata objectMetadata = mock(ObjectMetadata.class);
        S3ObjectInputStream inputStream = new S3ObjectInputStream(
                new ByteArrayInputStream(content.getBytes()),
                null
        );
        
        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(inputStream);
        when(s3Object.getObjectMetadata()).thenReturn(objectMetadata);
        when(objectMetadata.getUserMetadata()).thenReturn(metadata);

        // When
        S3ObjectWrapper result = service.getS3ObjectWrapper(bucket, fileName);

        // Then
        assertNotNull(result);
        assertEquals(content, result.getContents());
        assertEquals(metadata, result.getUserMetaData());
    }

    @Test
    void shouldThrowRecoverableExceptionWhenGetS3ObjectWrapperFails() {
        // Given
        SdkClientException sdkException = new SdkClientException("S3 error");
        when(s3Client.getObject(any(GetObjectRequest.class))).thenThrow(sdkException);

        // When & Then
        RecoverableException exception = assertThrows(RecoverableException.class,
                () -> service.getS3ObjectWrapper("bucket", "file"));
        assertEquals(sdkException, exception.getCause());
    }

    @Test
    void shouldGetS3InputStreamSuccessfully() {
        // Given
        String bucket = "test-bucket";
        String fileName = "test-file.txt";
        
        S3Object s3Object = mock(S3Object.class);
        S3ObjectInputStream expectedInputStream = new S3ObjectInputStream(
                new ByteArrayInputStream("test".getBytes()),
                null
        );
        
        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(expectedInputStream);

        // When
        InputStream result = service.getS3InputStream(bucket, fileName);

        // Then
        assertEquals(expectedInputStream, result);
        verify(s3Client).getObject(any(GetObjectRequest.class));
    }

    @Test
    void shouldThrowRecoverableExceptionWhenGetS3InputStreamFails() {
        // Given
        SdkClientException sdkException = new SdkClientException("S3 error");
        when(s3Client.getObject(any(GetObjectRequest.class))).thenThrow(sdkException);

        // When & Then
        RecoverableException exception = assertThrows(RecoverableException.class,
                () -> service.getS3InputStream("bucket", "file"));
        assertEquals(sdkException, exception.getCause());
    }

    @Test
    void shouldGetMetadataSuccessfully() {
        // Given
        String bucket = "test-bucket";
        String fileName = "test-file.txt";
        Map<String, String> expectedMetadata = new HashMap<>();
        expectedMetadata.put("author", "test-user");
        expectedMetadata.put("version", "1.0");
        
        ObjectMetadata objectMetadata = mock(ObjectMetadata.class);
        when(s3Client.getObjectMetadata(any(GetObjectMetadataRequest.class))).thenReturn(objectMetadata);
        when(objectMetadata.getUserMetadata()).thenReturn(expectedMetadata);

        // When
        Map<String, String> result = service.getMetaData(bucket, fileName);

        // Then
        assertEquals(expectedMetadata, result);
        verify(s3Client).getObjectMetadata(any(GetObjectMetadataRequest.class));
    }

    @Test
    void shouldThrowRecoverableExceptionWhenGetMetadataFails() {
        // Given
        SdkClientException sdkException = new SdkClientException("S3 error");
        when(s3Client.getObjectMetadata(any(GetObjectMetadataRequest.class))).thenThrow(sdkException);

        // When & Then
        RecoverableException exception = assertThrows(RecoverableException.class,
                () -> service.getMetaData("bucket", "file"));
        assertEquals(sdkException, exception.getCause());
    }

    @Test
    void shouldCopyS3FileToFileSystemSuccessfully(@TempDir Path tempDir) throws IOException {
        // Given
        String bucket = "test-bucket";
        String s3Key = "test-key";
        Path targetFile = tempDir.resolve("output.txt");
        String fileContent = "test content for file system";
        
        S3Object s3Object = mock(S3Object.class);
        S3ObjectInputStream inputStream = new S3ObjectInputStream(
                new ByteArrayInputStream(fileContent.getBytes()),
                null
        );
        
        when(s3Client.getObject(bucket, s3Key)).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(inputStream);

        // When
        service.copyS3FileToFileSystem(bucket, s3Key, targetFile.toString());

        // Then
        assertTrue(Files.exists(targetFile));
        String writtenContent = Files.readString(targetFile);
        assertEquals(fileContent, writtenContent);
    }

    @Test
    void shouldThrowRecoverableExceptionWhenCopyS3FileToFileSystemFailsOnGetObject() {
        // Given
        SdkClientException sdkException = new SdkClientException("S3 error");
        when(s3Client.getObject(anyString(), anyString())).thenThrow(sdkException);

        // When & Then
        RecoverableException exception = assertThrows(RecoverableException.class,
                () -> service.copyS3FileToFileSystem("bucket", "key", "file.txt"));
        assertEquals(sdkException, exception.getCause());
    }

    @Test
    void shouldThrowRecoverableExceptionWhenCopyS3FileToFileSystemFailsOnFileWrite() {
        // Given
        String bucket = "test-bucket";
        String s3Key = "test-key";
        String invalidPath = "Z:\\invalid\\path\\file.txt"; // Invalid path to cause IOException
        
        S3Object s3Object = mock(S3Object.class);
        S3ObjectInputStream inputStream = new S3ObjectInputStream(
                new ByteArrayInputStream("test".getBytes()),
                null
        );
        
        when(s3Client.getObject(bucket, s3Key)).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(inputStream);

        // When & Then
        assertThrows(RecoverableException.class,
                () -> service.copyS3FileToFileSystem(bucket, s3Key, invalidPath));
    }

    @Test
    void shouldHandleEmptyContentInGetContent() {
        // Given
        String bucket = "test-bucket";
        String fileName = "empty-file.txt";
        
        S3Object s3Object = mock(S3Object.class);
        S3ObjectInputStream inputStream = new S3ObjectInputStream(
                new ByteArrayInputStream(new byte[0]),
                null
        );
        
        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(inputStream);

        // When
        String result = service.getContent(bucket, fileName);

        // Then
        assertEquals("", result);
    }

    @Test
    void shouldHandleMultipleLineContentInGetContent() {
        // Given
        String bucket = "test-bucket";
        String fileName = "multi-line.txt";
        String content = "line1\nline2\nline3\nline4";
        
        S3Object s3Object = mock(S3Object.class);
        S3ObjectInputStream inputStream = new S3ObjectInputStream(
                new ByteArrayInputStream(content.getBytes()),
                null
        );
        
        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(inputStream);

        // When
        String result = service.getContent(bucket, fileName);

        // Then
        assertEquals(content, result);
    }

    @Test
    void shouldHandleDifferentCharsetsInGetContentWithCharset() {
        // Given
        String bucket = "test-bucket";
        String fileName = "test-file.txt";
        String content = "Special: ñáéíóú";
        Charset charset = StandardCharsets.ISO_8859_1;
        
        S3Object s3Object = mock(S3Object.class);
        S3ObjectInputStream inputStream = new S3ObjectInputStream(
                new ByteArrayInputStream(content.getBytes(charset)),
                null
        );
        
        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(inputStream);

        // When
        String result = service.getContent(bucket, fileName, charset);

        // Then
        assertEquals(content, result);
    }

    @Test
    void shouldHandleEmptyMetadata() {
        // Given
        String bucket = "test-bucket";
        String fileName = "test-file.txt";
        Map<String, String> emptyMetadata = new HashMap<>();
        
        ObjectMetadata objectMetadata = mock(ObjectMetadata.class);
        when(s3Client.getObjectMetadata(any(GetObjectMetadataRequest.class))).thenReturn(objectMetadata);
        when(objectMetadata.getUserMetadata()).thenReturn(emptyMetadata);

        // When
        Map<String, String> result = service.getMetaData(bucket, fileName);

        // Then
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldHandleLargeContentInCopyS3FileToFileSystem(@TempDir Path tempDir) throws IOException {
        // Given
        String bucket = "test-bucket";
        String s3Key = "large-file";
        Path targetFile = tempDir.resolve("large-output.txt");
        
        // Create content larger than buffer size (1024 bytes)
        byte[] largeContent = new byte[3000];
        for (int i = 0; i < largeContent.length; i++) {
            largeContent[i] = (byte) (i % 256);
        }
        
        S3Object s3Object = mock(S3Object.class);
        S3ObjectInputStream inputStream = new S3ObjectInputStream(
                new ByteArrayInputStream(largeContent),
                null
        );
        
        when(s3Client.getObject(bucket, s3Key)).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(inputStream);

        // When
        service.copyS3FileToFileSystem(bucket, s3Key, targetFile.toString());

        // Then
        assertTrue(Files.exists(targetFile));
        byte[] writtenContent = Files.readAllBytes(targetFile);
        assertArrayEquals(largeContent, writtenContent);
    }
}
