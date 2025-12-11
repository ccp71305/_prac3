package com.inttra.mercury.selfservicereportsengine.engine.utils;

import com.inttra.mercury.cloudsdk.storage.api.StorageClient;
import com.inttra.mercury.cloudsdk.storage.api.StorageObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import software.amazon.awssdk.core.exception.SdkClientException;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class S3ServiceTest {

    @Mock
    private StorageClient mockS3Client;

    @Mock
    private StorageObject mockStorageObject;

    private S3Service s3Service;
    
    private AutoCloseable closeable;

    @Before
    public void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
        s3Service = new S3Service(mockS3Client);
    }

    @After
    public void tearDown() throws Exception {
        closeable.close();
    }

    @Test
    public void testConstructor() {
        // Test that constructor properly initializes the service
        StorageClient testClient = mock(StorageClient.class);
        S3Service service = new S3Service(testClient);
        
        assertNotNull(service);
        // We can't directly access the private field, but we can verify behavior
    }

    @Test
    public void testGetFile_Success() {
        // Test successful file retrieval
        String bucket = "test-bucket";
        String fileKey = "test-file.txt";
        byte[] testContent = "Test file content".getBytes();
        InputStream expectedInputStream = new ByteArrayInputStream(testContent);

        when(mockS3Client.getObject(bucket, fileKey)).thenReturn(mockStorageObject);
        when(mockStorageObject.getContent()).thenReturn(expectedInputStream);

        InputStream result = s3Service.getFile(bucket, fileKey);

        assertNotNull(result);
        assertEquals(expectedInputStream, result);
        verify(mockS3Client, times(1)).getObject(bucket, fileKey);
        verify(mockStorageObject, times(1)).getContent();
    }

    @Test
    public void testGetFile_SuccessWithDifferentBucketAndKey() {
        // Test with different bucket and file key
        String bucket = "production-bucket";
        String fileKey = "documents/report.pdf";
        byte[] testContent = "PDF content".getBytes();
        InputStream expectedInputStream = new ByteArrayInputStream(testContent);

        when(mockS3Client.getObject(bucket, fileKey)).thenReturn(mockStorageObject);
        when(mockStorageObject.getContent()).thenReturn(expectedInputStream);

        InputStream result = s3Service.getFile(bucket, fileKey);

        assertNotNull(result);
        assertEquals(expectedInputStream, result);
        verify(mockS3Client, times(1)).getObject(bucket, fileKey);
        verify(mockStorageObject, times(1)).getContent();
    }

    @Test
    public void testGetFile_SuccessWithEmptyFile() {
        // Test with empty file
        String bucket = "empty-bucket";
        String fileKey = "empty-file.txt";
        InputStream expectedInputStream = new ByteArrayInputStream(new byte[0]);

        when(mockS3Client.getObject(bucket, fileKey)).thenReturn(mockStorageObject);
        when(mockStorageObject.getContent()).thenReturn(expectedInputStream);

        InputStream result = s3Service.getFile(bucket, fileKey);

        assertNotNull(result);
        assertEquals(expectedInputStream, result);
        verify(mockS3Client, times(1)).getObject(bucket, fileKey);
        verify(mockStorageObject, times(1)).getContent();
    }

    @Test
    public void testGetFile_SuccessWithLargeFile() {
        // Test with larger file content
        String bucket = "large-files-bucket";
        String fileKey = "data/large-dataset.csv";
        byte[] testContent = new byte[1024 * 1024]; // 1MB
        InputStream expectedInputStream = new ByteArrayInputStream(testContent);

        when(mockS3Client.getObject(bucket, fileKey)).thenReturn(mockStorageObject);
        when(mockStorageObject.getContent()).thenReturn(expectedInputStream);

        InputStream result = s3Service.getFile(bucket, fileKey);

        assertNotNull(result);
        assertEquals(expectedInputStream, result);
        verify(mockS3Client, times(1)).getObject(bucket, fileKey);
        verify(mockStorageObject, times(1)).getContent();
    }

    @Test(expected = RuntimeException.class)
    public void testGetFile_SdkClientException() {
        // Test SdkClientException handling
        String bucket = "test-bucket";
        String fileKey = "non-existent-file.txt";

        when(mockS3Client.getObject(bucket, fileKey))
                .thenThrow(SdkClientException.builder().message("Access denied").build());

        try {
            s3Service.getFile(bucket, fileKey);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            assertEquals("Error while fetching file from S3 bucket test-bucket - File - non-existent-file.txt ", 
                    e.getMessage());
            verify(mockS3Client, times(1)).getObject(bucket, fileKey);
            verify(mockStorageObject, never()).getContent();
            throw e; // Re-throw for @Test(expected = RuntimeException.class)
        }
    }

    @Test(expected = RuntimeException.class)
    public void testGetFile_SdkClientExceptionWithDifferentMessage() {
        // Test SdkClientException with different error message
        String bucket = "restricted-bucket";
        String fileKey = "confidential/secret.doc";

        when(mockS3Client.getObject(bucket, fileKey))
                .thenThrow(SdkClientException.builder().message("Network timeout").build());

        try {
            s3Service.getFile(bucket, fileKey);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            assertEquals("Error while fetching file from S3 bucket restricted-bucket - File - confidential/secret.doc ", 
                    e.getMessage());
            verify(mockS3Client, times(1)).getObject(bucket, fileKey);
            verify(mockStorageObject, never()).getContent();
            throw e; // Re-throw for @Test(expected = RuntimeException.class)
        }
    }

    @Test(expected = RuntimeException.class)
    public void testGetFile_SdkClientExceptionFileNotFound() {
        // Test SdkClientException for file not found scenario
        String bucket = "my-bucket";
        String fileKey = "missing/file.json";

        when(mockS3Client.getObject(bucket, fileKey))
                .thenThrow(SdkClientException.builder().message("The specified key does not exist").build());

        try {
            s3Service.getFile(bucket, fileKey);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            assertEquals("Error while fetching file from S3 bucket my-bucket - File - missing/file.json ", 
                    e.getMessage());
            verify(mockS3Client, times(1)).getObject(bucket, fileKey);
            verify(mockStorageObject, never()).getContent();
            throw e; // Re-throw for @Test(expected = RuntimeException.class)
        }
    }

    @Test
    public void testGetFile_SuccessWithSpecialCharacters() {
        // Test with special characters in bucket and file key
        String bucket = "test-bucket-123";
        String fileKey = "files/test file with spaces & special chars.txt";
        byte[] testContent = "Special content".getBytes();
        InputStream expectedInputStream = new ByteArrayInputStream(testContent);

        when(mockS3Client.getObject(bucket, fileKey)).thenReturn(mockStorageObject);
        when(mockStorageObject.getContent()).thenReturn(expectedInputStream);

        InputStream result = s3Service.getFile(bucket, fileKey);

        assertNotNull(result);
        assertEquals(expectedInputStream, result);
        verify(mockS3Client, times(1)).getObject(bucket, fileKey);
        verify(mockStorageObject, times(1)).getContent();
    }

    @Test
    public void testGetFile_SuccessWithNestedPath() {
        // Test with deeply nested file path
        String bucket = "documents";
        String fileKey = "year/2023/month/12/day/04/reports/daily-report.xlsx";
        byte[] testContent = "Excel file content".getBytes();
        InputStream expectedInputStream = new ByteArrayInputStream(testContent);

        when(mockS3Client.getObject(bucket, fileKey)).thenReturn(mockStorageObject);
        when(mockStorageObject.getContent()).thenReturn(expectedInputStream);

        InputStream result = s3Service.getFile(bucket, fileKey);

        assertNotNull(result);
        assertEquals(expectedInputStream, result);
        verify(mockS3Client, times(1)).getObject(bucket, fileKey);
        verify(mockStorageObject, times(1)).getContent();
    }

    @Test(expected = RuntimeException.class)
    public void testGetFile_SdkClientExceptionWithNullMessage() {
        // Test SdkClientException with null message
        String bucket = "error-bucket";
        String fileKey = "error-file.txt";

        when(mockS3Client.getObject(bucket, fileKey))
                .thenThrow(SdkClientException.builder().message(null).build());

        try {
            s3Service.getFile(bucket, fileKey);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            assertEquals("Error while fetching file from S3 bucket error-bucket - File - error-file.txt ", 
                    e.getMessage());
            verify(mockS3Client, times(1)).getObject(bucket, fileKey);
            verify(mockStorageObject, never()).getContent();
            throw e; // Re-throw for @Test(expected = RuntimeException.class)
        }
    }

    @Test
    public void testGetFile_MultipleSuccessiveCalls() {
        // Test multiple successive calls to ensure no state issues
        String bucket = "multi-test-bucket";
        String fileKey1 = "file1.txt";
        String fileKey2 = "file2.txt";
        
        byte[] testContent1 = "Content 1".getBytes();
        byte[] testContent2 = "Content 2".getBytes();
        InputStream expectedInputStream1 = new ByteArrayInputStream(testContent1);
        InputStream expectedInputStream2 = new ByteArrayInputStream(testContent2);

        StorageObject mockStorageObject2 = mock(StorageObject.class);

        when(mockS3Client.getObject(bucket, fileKey1)).thenReturn(mockStorageObject);
        when(mockS3Client.getObject(bucket, fileKey2)).thenReturn(mockStorageObject2);
        when(mockStorageObject.getContent()).thenReturn(expectedInputStream1);
        when(mockStorageObject2.getContent()).thenReturn(expectedInputStream2);

        InputStream result1 = s3Service.getFile(bucket, fileKey1);
        InputStream result2 = s3Service.getFile(bucket, fileKey2);

        assertNotNull(result1);
        assertNotNull(result2);
        assertEquals(expectedInputStream1, result1);
        assertEquals(expectedInputStream2, result2);
        
        verify(mockS3Client, times(1)).getObject(bucket, fileKey1);
        verify(mockS3Client, times(1)).getObject(bucket, fileKey2);
        verify(mockStorageObject, times(1)).getContent();
        verify(mockStorageObject2, times(1)).getContent();
    }

    @Test
    public void testGetFile_VerifyExceptionMessageFormat() {
        // Test to verify the exact format of the exception message
        String bucket = "format-test-bucket";
        String fileKey = "format-test-file.log";

        when(mockS3Client.getObject(bucket, fileKey))
                .thenThrow(SdkClientException.builder().message("Test exception").build());

        try {
            s3Service.getFile(bucket, fileKey);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            // Verify exact message format including spacing
            String expectedMessage = "Error while fetching file from S3 bucket format-test-bucket - File - format-test-file.log ";
            assertEquals(expectedMessage, e.getMessage());
            
            // Verify message contains all expected components
            assertTrue(e.getMessage().contains("Error while fetching file from S3 bucket"));
            assertTrue(e.getMessage().contains(bucket));
            assertTrue(e.getMessage().contains("File"));
            assertTrue(e.getMessage().contains(fileKey));
            assertTrue(e.getMessage().endsWith(" ")); // Ends with space
        }
    }

    @Test(expected = RuntimeException.class)
    public void testGetFile_SdkClientExceptionCausedByAnotherException() {
        // Test SdkClientException that wraps another exception
        String bucket = "wrapped-exception-bucket";
        String fileKey = "wrapped-exception-file.txt";

        SdkClientException wrappedException = SdkClientException.builder()
                .message("Wrapped exception")
                .cause(new IllegalStateException("Inner cause"))
                .build();
        when(mockS3Client.getObject(bucket, fileKey)).thenThrow(wrappedException);

        try {
            s3Service.getFile(bucket, fileKey);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            assertEquals("Error while fetching file from S3 bucket wrapped-exception-bucket - File - wrapped-exception-file.txt ", 
                    e.getMessage());
            verify(mockS3Client, times(1)).getObject(bucket, fileKey);
            verify(mockStorageObject, never()).getContent();
            throw e; // Re-throw for @Test(expected = RuntimeException.class)
        }
    }

    @Test
    public void testGetFile_SuccessWithNullInputStream() {
        // Test scenario where StorageObject returns null InputStream
        String bucket = "null-stream-bucket";
        String fileKey = "null-stream-file.txt";

        when(mockS3Client.getObject(bucket, fileKey)).thenReturn(mockStorageObject);
        when(mockStorageObject.getContent()).thenReturn(null);

        InputStream result = s3Service.getFile(bucket, fileKey);

        assertNull(result);
        verify(mockS3Client, times(1)).getObject(bucket, fileKey);
        verify(mockStorageObject, times(1)).getContent();
    }
}