package com.inttra.mercury.common.workspace;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.CopyObjectRequest;
import com.amazonaws.services.s3.model.GetObjectMetadataRequest;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectInputStream;
import com.inttra.mercury.common.messaging.RecoverableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class S3WorkspaceServiceTest {

    @Mock
    private AmazonS3 s3Client;

    @Mock
    private S3Object s3Object;

    @Mock
    private ObjectMetadata objectMetadata;

    private S3WorkspaceService service;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        service = new S3WorkspaceService(s3Client);
    }


    @Test
    void testCopyObject_Success() {
        String sourceBucket = "source-bucket";
        String sourceFileName = "source-file.txt";
        String targetBucket = "target-bucket";
        String targetFileName = "target-file.txt";

        service.copyObject(sourceBucket, sourceFileName, targetBucket, targetFileName);

        verify(s3Client).copyObject(sourceBucket, sourceFileName, targetBucket, targetFileName);
    }

    @Test
    void testCopyObject_ThrowsRecoverableException() {
        String sourceBucket = "source-bucket";
        String sourceFileName = "source-file.txt";
        String targetBucket = "target-bucket";
        String targetFileName = "target-file.txt";

        when(s3Client.copyObject(anyString(), anyString(), anyString(), anyString()))
                .thenThrow(new SdkClientException("S3 error"));

        assertThrows(RecoverableException.class,
                () -> service.copyObject(sourceBucket, sourceFileName, targetBucket, targetFileName));
    }

    @Test
    void testCopyObjectWithMetaDate_Success() {
        String sourceBucket = "source-bucket";
        String sourceFileName = "source-file.txt";
        String targetBucket = "target-bucket";
        String targetFileName = "target-file.txt";
        Map<String, String> metaDataMap = new HashMap<>();
        metaDataMap.put("key1", "value1");
        metaDataMap.put("key2", "value2");

        service.copyObjectWithMetaDate(sourceBucket, sourceFileName, targetBucket, targetFileName, metaDataMap);

        ArgumentCaptor<CopyObjectRequest> requestCaptor = ArgumentCaptor.forClass(CopyObjectRequest.class);
        verify(s3Client).copyObject(requestCaptor.capture());

        CopyObjectRequest capturedRequest = requestCaptor.getValue();
        assertEquals(sourceBucket, capturedRequest.getSourceBucketName());
        assertEquals(sourceFileName, capturedRequest.getSourceKey());
        assertEquals(targetBucket, capturedRequest.getDestinationBucketName());
        assertEquals(targetFileName, capturedRequest.getDestinationKey());
        assertNotNull(capturedRequest.getNewObjectMetadata());
        assertEquals(metaDataMap, capturedRequest.getNewObjectMetadata().getUserMetadata());
    }

    @Test
    void testCopyObjectWithMetaDate_ThrowsRecoverableException() {
        String sourceBucket = "source-bucket";
        String sourceFileName = "source-file.txt";
        String targetBucket = "target-bucket";
        String targetFileName = "target-file.txt";
        Map<String, String> metaDataMap = new HashMap<>();

        when(s3Client.copyObject(any(CopyObjectRequest.class)))
                .thenThrow(new SdkClientException("S3 error"));

        assertThrows(RecoverableException.class,
                () -> service.copyObjectWithMetaDate(sourceBucket, sourceFileName, targetBucket, targetFileName, metaDataMap));
    }

    @Test
    void testPutObjectString_Success() {
        String bucket = "test-bucket";
        String fileName = "test-file.txt";
        String content = "test content";
        PutObjectResult expectedResult = new PutObjectResult();

        when(s3Client.putObject(bucket, fileName, content)).thenReturn(expectedResult);

        PutObjectResult result = service.putObject(bucket, fileName, content);

        assertEquals(expectedResult, result);
        verify(s3Client).putObject(bucket, fileName, content);
    }

    @Test
    void testPutObjectString_ThrowsRecoverableException() {
        String bucket = "test-bucket";
        String fileName = "test-file.txt";
        String content = "test content";

        when(s3Client.putObject(anyString(), anyString(), anyString()))
                .thenThrow(new SdkClientException("S3 error"));

        assertThrows(RecoverableException.class,
                () -> service.putObject(bucket, fileName, content));
    }

    @Test
    void testPutObjectByteArray_Success() {
        String bucket = "test-bucket";
        String fileName = "test-file.txt";
        byte[] content = "test content".getBytes();
        PutObjectResult expectedResult = new PutObjectResult();

        when(s3Client.putObject(eq(bucket), eq(fileName), any(InputStream.class), any(ObjectMetadata.class)))
                .thenReturn(expectedResult);

        PutObjectResult result = service.putObject(bucket, fileName, content);

        assertEquals(expectedResult, result);
        ArgumentCaptor<ObjectMetadata> metadataCaptor = ArgumentCaptor.forClass(ObjectMetadata.class);
        verify(s3Client).putObject(eq(bucket), eq(fileName), any(InputStream.class), metadataCaptor.capture());
        assertEquals(content.length, metadataCaptor.getValue().getContentLength());
    }

    @Test
    void testPutObjectByteArray_ThrowsRecoverableException() {
        String bucket = "test-bucket";
        String fileName = "test-file.txt";
        byte[] content = "test content".getBytes();

        when(s3Client.putObject(anyString(), anyString(), any(InputStream.class), any(ObjectMetadata.class)))
                .thenThrow(new SdkClientException("S3 error"));

        assertThrows(RecoverableException.class,
                () -> service.putObject(bucket, fileName, content));
    }

    @Test
    void testPutObjectWithMetaData_Success() {
        String bucket = "test-bucket";
        String fileName = "test-file.txt";
        byte[] content = "test content".getBytes();
        Map<String, String> metaDataMap = new HashMap<>();
        metaDataMap.put("custom-key", "custom-value");
        PutObjectResult expectedResult = new PutObjectResult();

        when(s3Client.putObject(eq(bucket), eq(fileName), any(InputStream.class), any(ObjectMetadata.class)))
                .thenReturn(expectedResult);

        PutObjectResult result = service.putObjectWithMetaData(bucket, fileName, content, metaDataMap);

        assertEquals(expectedResult, result);
        ArgumentCaptor<ObjectMetadata> metadataCaptor = ArgumentCaptor.forClass(ObjectMetadata.class);
        verify(s3Client).putObject(eq(bucket), eq(fileName), any(InputStream.class), metadataCaptor.capture());
        assertEquals(content.length, metadataCaptor.getValue().getContentLength());
        assertEquals(metaDataMap, metadataCaptor.getValue().getUserMetadata());
    }

    @Test
    void testPutObjectWithMetaData_ThrowsRecoverableException() {
        String bucket = "test-bucket";
        String fileName = "test-file.txt";
        byte[] content = "test content".getBytes();
        Map<String, String> metaDataMap = new HashMap<>();

        when(s3Client.putObject(anyString(), anyString(), any(InputStream.class), any(ObjectMetadata.class)))
                .thenThrow(new SdkClientException("S3 error"));

        assertThrows(RecoverableException.class,
                () -> service.putObjectWithMetaData(bucket, fileName, content, metaDataMap));
    }

    @Test
    void testGetContent_Success() {
        String bucket = "test-bucket";
        String fileName = "test-file.txt";
        String expectedContent = "line1\nline2\nline3";
        InputStream inputStream = new ByteArrayInputStream(expectedContent.getBytes());

        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(new S3ObjectInputStream(inputStream, null));

        String result = service.getContent(bucket, fileName);

        assertEquals(expectedContent, result);
        verify(s3Client).getObject(any(GetObjectRequest.class));
    }

    @Test
    void testGetContent_ThrowsSdkClientException() {
        String bucket = "test-bucket";
        String fileName = "test-file.txt";

        when(s3Client.getObject(any(GetObjectRequest.class)))
                .thenThrow(new SdkClientException("S3 error"));

        assertThrows(RecoverableException.class,
                () -> service.getContent(bucket, fileName));
    }

    @Test
    void testGetContent_ThrowsIOException() {
        String bucket = "test-bucket";
        String fileName = "test-file.txt";
        InputStream faultyStream = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("Read error");
            }
        };

        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(new S3ObjectInputStream(faultyStream, null));

        // The stream processing throws UncheckedIOException before the catch block
        assertThrows(Exception.class,
                () -> service.getContent(bucket, fileName));
    }

    @Test
    void testGetContentWithCharset_Success() {
        String bucket = "test-bucket";
        String fileName = "test-file.txt";
        String expectedContent = "test content with special chars: äöü";
        byte[] contentBytes = expectedContent.getBytes(StandardCharsets.UTF_8);
        InputStream inputStream = new ByteArrayInputStream(contentBytes);

        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(new S3ObjectInputStream(inputStream, null));

        String result = service.getContent(bucket, fileName, StandardCharsets.UTF_8);

        assertEquals(expectedContent, result);
        verify(s3Client).getObject(any(GetObjectRequest.class));
    }

    @Test
    void testGetContentWithCharset_ThrowsSdkClientException() {
        String bucket = "test-bucket";
        String fileName = "test-file.txt";

        when(s3Client.getObject(any(GetObjectRequest.class)))
                .thenThrow(new SdkClientException("S3 error"));

        assertThrows(RecoverableException.class,
                () -> service.getContent(bucket, fileName, StandardCharsets.UTF_8));
    }

    @Test
    void testGetContentWithCharset_ThrowsIOException() {
        String bucket = "test-bucket";
        String fileName = "test-file.txt";
        InputStream faultyStream = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("Read error");
            }
        };

        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(new S3ObjectInputStream(faultyStream, null));

        // UnableToReadS3Object is caught and wrapped in RecoverableException
        assertThrows(RecoverableException.class,
                () -> service.getContent(bucket, fileName, StandardCharsets.UTF_8));
    }

    @Test
    void testGetS3ObjectWrapper_Success() {
        String bucket = "test-bucket";
        String fileName = "test-file.txt";
        String expectedContent = "test content";
        Map<String, String> userMetadata = new HashMap<>();
        userMetadata.put("key1", "value1");
        InputStream inputStream = new ByteArrayInputStream(expectedContent.getBytes());

        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(new S3ObjectInputStream(inputStream, null));
        when(s3Object.getObjectMetadata()).thenReturn(objectMetadata);
        when(objectMetadata.getUserMetadata()).thenReturn(userMetadata);

        S3ObjectWrapper result = service.getS3ObjectWrapper(bucket, fileName);

        assertNotNull(result);
        assertEquals(expectedContent, result.getContents());
        assertEquals(userMetadata, result.getUserMetaData());
    }

    @Test
    void testGetS3ObjectWrapper_ThrowsRecoverableException() {
        String bucket = "test-bucket";
        String fileName = "test-file.txt";

        when(s3Client.getObject(any(GetObjectRequest.class)))
                .thenThrow(new SdkClientException("S3 error"));

        assertThrows(RecoverableException.class,
                () -> service.getS3ObjectWrapper(bucket, fileName));
    }

    @Test
    void testGetS3InputStream_Success() {
        String bucket = "test-bucket";
        String fileName = "test-file.txt";
        InputStream expectedStream = new ByteArrayInputStream("test".getBytes());

        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(new S3ObjectInputStream(expectedStream, null));

        InputStream result = service.getS3InputStream(bucket, fileName);

        assertNotNull(result);
        verify(s3Client).getObject(any(GetObjectRequest.class));
    }

    @Test
    void testGetS3InputStream_ThrowsRecoverableException() {
        String bucket = "test-bucket";
        String fileName = "test-file.txt";

        when(s3Client.getObject(any(GetObjectRequest.class)))
                .thenThrow(new SdkClientException("S3 error"));

        assertThrows(RecoverableException.class,
                () -> service.getS3InputStream(bucket, fileName));
    }

    @Test
    void testGetMetaData_Success() {
        String bucket = "test-bucket";
        String fileName = "test-file.txt";
        Map<String, String> expectedMetadata = new HashMap<>();
        expectedMetadata.put("key1", "value1");
        expectedMetadata.put("key2", "value2");

        when(s3Client.getObjectMetadata(any(GetObjectMetadataRequest.class))).thenReturn(objectMetadata);
        when(objectMetadata.getUserMetadata()).thenReturn(expectedMetadata);

        Map<String, String> result = service.getMetaData(bucket, fileName);

        assertEquals(expectedMetadata, result);
        verify(s3Client).getObjectMetadata(any(GetObjectMetadataRequest.class));
    }

    @Test
    void testGetMetaData_ThrowsRecoverableException() {
        String bucket = "test-bucket";
        String fileName = "test-file.txt";

        when(s3Client.getObjectMetadata(any(GetObjectMetadataRequest.class)))
                .thenThrow(new SdkClientException("S3 error"));

        assertThrows(RecoverableException.class,
                () -> service.getMetaData(bucket, fileName));
    }

    @Test
    void testCopyS3FileToFileSystem_Success() throws Exception {
        String bucket = "test-bucket";
        String s3Key = "test-key.txt";
        String testContent = "test file content";
        File targetFile = tempDir.resolve("output.txt").toFile();
        InputStream inputStream = new ByteArrayInputStream(testContent.getBytes());

        when(s3Client.getObject(bucket, s3Key)).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(new S3ObjectInputStream(inputStream, null));

        service.copyS3FileToFileSystem(bucket, s3Key, targetFile.getAbsolutePath());

        assertTrue(targetFile.exists());

        // Verify file content
        try (FileInputStream fis = new FileInputStream(targetFile)) {
            byte[] readBuffer = new byte[testContent.getBytes().length];
            int bytesRead = fis.read(readBuffer);
            assertEquals(testContent.getBytes().length, bytesRead);
            assertEquals(testContent, new String(readBuffer));
        }
    }

    @Test
    void testCopyS3FileToFileSystem_ThrowsSdkClientException() {
        String bucket = "test-bucket";
        String s3Key = "test-key.txt";
        File targetFile = tempDir.resolve("output.txt").toFile();

        // The s3Client.getObject is called before the try-catch block, so SdkClientException is not wrapped
        when(s3Client.getObject(bucket, s3Key))
                .thenThrow(new SdkClientException("S3 error"));

        assertThrows(SdkClientException.class,
                () -> service.copyS3FileToFileSystem(bucket, s3Key, targetFile.getAbsolutePath()));
    }

    @Test
    void testCopyS3FileToFileSystem_ThrowsIOExceptionDuringWrite() {
        String bucket = "test-bucket";
        String s3Key = "test-key.txt";
        String invalidPath = "/invalid/path/that/does/not/exist/file.txt";
        InputStream inputStream = new ByteArrayInputStream("test".getBytes());

        when(s3Client.getObject(bucket, s3Key)).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(new S3ObjectInputStream(inputStream, null));

        assertThrows(RecoverableException.class,
                () -> service.copyS3FileToFileSystem(bucket, s3Key, invalidPath));
    }
}

