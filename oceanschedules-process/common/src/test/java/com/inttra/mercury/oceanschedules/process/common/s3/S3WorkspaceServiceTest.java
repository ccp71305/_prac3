package com.inttra.mercury.oceanschedules.process.common.s3;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.CopyObjectRequest;
import com.amazonaws.services.s3.model.DeleteObjectRequest;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.ListObjectsRequest;
import com.amazonaws.services.s3.model.ObjectListing;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.PutObjectRequest;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectInputStream;
import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.inttra.mercury.oceanschedules.process.common.exception.RecoverableException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class S3WorkspaceServiceTest {

    @Mock
    private AmazonS3 s3Client;

    @Mock
    private S3Object s3Object;

    @Mock
    private S3ObjectInputStream s3ObjectInputStream;

    @Mock
    private ObjectListing objectListing;

    private S3WorkspaceService s3WorkspaceService;

    private static final String SOURCE_BUCKET = "source-bucket";
    private static final String TARGET_BUCKET = "target-bucket";
    private static final String SOURCE_FILE = "source/file.txt";
    private static final String TARGET_FILE = "target/file.txt";
    private static final String BUCKET = "test-bucket";
    private static final String FILE_NAME = "test-file.txt";
    private static final String CONTENT = "Test content";
    private static final String FOLDER = "test-folder";

    @Before
    public void setUp() {
        s3WorkspaceService = new S3WorkspaceService(s3Client);
    }

    // ===== Constructor Tests =====

    @Test
    public void testConstructor_InitializesCorrectly() {
        // Arrange & Act
        S3WorkspaceService service = new S3WorkspaceService(s3Client);

        // Assert
        assertNotNull(service);
    }

    @Test
    public void testImplementsWorkspaceServiceInterface() {
        // Assert
        assertTrue(s3WorkspaceService instanceof WorkspaceService);
    }

    // ===== copyObject Tests =====

    @Test
    public void testCopyObject_Success() {
        // Arrange
        // No exception expected from s3Client.copyObject

        // Act
        s3WorkspaceService.copyObject(SOURCE_BUCKET, SOURCE_FILE, TARGET_BUCKET, TARGET_FILE);

        // Assert
        verify(s3Client, times(1)).copyObject(SOURCE_BUCKET, SOURCE_FILE, TARGET_BUCKET, TARGET_FILE);
    }

    @Test
    public void testCopyObject_VerifiesParameters() {
        // Arrange
        ArgumentCaptor<String> sourceBucketCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> sourceFileCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> targetBucketCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> targetFileCaptor = ArgumentCaptor.forClass(String.class);

        // Act
        s3WorkspaceService.copyObject(SOURCE_BUCKET, SOURCE_FILE, TARGET_BUCKET, TARGET_FILE);

        // Assert
        verify(s3Client).copyObject(
            sourceBucketCaptor.capture(),
            sourceFileCaptor.capture(),
            targetBucketCaptor.capture(),
            targetFileCaptor.capture()
        );
        assertEquals(SOURCE_BUCKET, sourceBucketCaptor.getValue());
        assertEquals(SOURCE_FILE, sourceFileCaptor.getValue());
        assertEquals(TARGET_BUCKET, targetBucketCaptor.getValue());
        assertEquals(TARGET_FILE, targetFileCaptor.getValue());
    }

    @Test(expected = RecoverableException.class)
    public void testCopyObject_SdkClientException_ThrowsRecoverableException() {
        // Arrange
        when(s3Client.copyObject(anyString(), anyString(), anyString(), anyString()))
            .thenThrow(new SdkClientException("S3 error"));

        // Act
        s3WorkspaceService.copyObject(SOURCE_BUCKET, SOURCE_FILE, TARGET_BUCKET, TARGET_FILE);

        // Assert - exception expected
    }

    @Test
    public void testCopyObject_SameBucket() {
        // Act
        s3WorkspaceService.copyObject(BUCKET, SOURCE_FILE, BUCKET, TARGET_FILE);

        // Assert
        verify(s3Client).copyObject(BUCKET, SOURCE_FILE, BUCKET, TARGET_FILE);
    }

    // ===== putObject(String bucket, String fileName, String content) Tests =====

    @Test
    public void testPutObject_WithStringContent_Success() {
        // Arrange
        PutObjectResult expectedResult = new PutObjectResult();
        when(s3Client.putObject(BUCKET, FILE_NAME, CONTENT)).thenReturn(expectedResult);

        // Act
        PutObjectResult result = s3WorkspaceService.putObject(BUCKET, FILE_NAME, CONTENT);

        // Assert
        assertNotNull(result);
        assertEquals(expectedResult, result);
        verify(s3Client, times(1)).putObject(BUCKET, FILE_NAME, CONTENT);
    }

    @Test
    public void testPutObject_WithStringContent_EmptyContent() {
        // Arrange
        String emptyContent = "";
        PutObjectResult expectedResult = new PutObjectResult();
        when(s3Client.putObject(BUCKET, FILE_NAME, emptyContent)).thenReturn(expectedResult);

        // Act
        PutObjectResult result = s3WorkspaceService.putObject(BUCKET, FILE_NAME, emptyContent);

        // Assert
        assertNotNull(result);
        verify(s3Client).putObject(BUCKET, FILE_NAME, emptyContent);
    }

    @Test(expected = RecoverableException.class)
    public void testPutObject_WithStringContent_SdkClientException_ThrowsRecoverableException() {
        // Arrange
        when(s3Client.putObject(anyString(), anyString(), anyString()))
            .thenThrow(new SdkClientException("S3 error"));

        // Act
        s3WorkspaceService.putObject(BUCKET, FILE_NAME, CONTENT);

        // Assert - exception expected
    }

    // ===== putObject(String bucket, String fileName, File sourceFile) Tests =====

    @Test
    public void testPutObject_WithFile_Success() {
        // Arrange
        File mockFile = mock(File.class);
        PutObjectResult expectedResult = new PutObjectResult();
        when(s3Client.putObject(any(PutObjectRequest.class))).thenReturn(expectedResult);

        // Act
        PutObjectResult result = s3WorkspaceService.putObject(BUCKET, FILE_NAME, mockFile);

        // Assert
        assertNotNull(result);
        assertEquals(expectedResult, result);
        verify(s3Client, times(1)).putObject(any(PutObjectRequest.class));
    }

    @Test
    public void testPutObject_WithFile_VerifiesPutObjectRequest() {
        // Arrange
        File mockFile = mock(File.class);
        PutObjectResult expectedResult = new PutObjectResult();
        ArgumentCaptor<PutObjectRequest> requestCaptor = ArgumentCaptor.forClass(PutObjectRequest.class);
        when(s3Client.putObject(any(PutObjectRequest.class))).thenReturn(expectedResult);

        // Act
        s3WorkspaceService.putObject(BUCKET, FILE_NAME, mockFile);

        // Assert
        verify(s3Client).putObject(requestCaptor.capture());
        PutObjectRequest capturedRequest = requestCaptor.getValue();
        assertEquals(BUCKET, capturedRequest.getBucketName());
        assertEquals(FILE_NAME, capturedRequest.getKey());
        assertEquals(mockFile, capturedRequest.getFile());
    }

    @Test(expected = RecoverableException.class)
    public void testPutObject_WithFile_SdkClientException_ThrowsRecoverableException() {
        // Arrange
        File mockFile = mock(File.class);
        when(s3Client.putObject(any(PutObjectRequest.class)))
            .thenThrow(new SdkClientException("S3 error"));

        // Act
        s3WorkspaceService.putObject(BUCKET, FILE_NAME, mockFile);

        // Assert - exception expected
    }

    // ===== putObject(String bucket, String fileName, File sourceFile, ObjectMetadata metadata) Tests =====

    @Test
    public void testPutObject_WithFileAndMetadata_Success() {
        // Arrange
        File mockFile = mock(File.class);
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentType("application/json");
        PutObjectResult expectedResult = new PutObjectResult();
        when(s3Client.putObject(any(PutObjectRequest.class))).thenReturn(expectedResult);

        // Act
        PutObjectResult result = s3WorkspaceService.putObject(BUCKET, FILE_NAME, mockFile, metadata);

        // Assert
        assertNotNull(result);
        assertEquals(expectedResult, result);
        verify(s3Client, times(1)).putObject(any(PutObjectRequest.class));
    }

    @Test
    public void testPutObject_WithFileAndMetadata_VerifiesMetadata() {
        // Arrange
        File mockFile = mock(File.class);
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentType("text/plain");
        metadata.setContentLength(1024L);
        PutObjectResult expectedResult = new PutObjectResult();
        ArgumentCaptor<PutObjectRequest> requestCaptor = ArgumentCaptor.forClass(PutObjectRequest.class);
        when(s3Client.putObject(any(PutObjectRequest.class))).thenReturn(expectedResult);

        // Act
        s3WorkspaceService.putObject(BUCKET, FILE_NAME, mockFile, metadata);

        // Assert
        verify(s3Client).putObject(requestCaptor.capture());
        PutObjectRequest capturedRequest = requestCaptor.getValue();
        assertEquals(BUCKET, capturedRequest.getBucketName());
        assertEquals(FILE_NAME, capturedRequest.getKey());
        assertEquals(mockFile, capturedRequest.getFile());
        assertEquals(metadata, capturedRequest.getMetadata());
    }

    @Test(expected = RecoverableException.class)
    public void testPutObject_WithFileAndMetadata_SdkClientException_ThrowsRecoverableException() {
        // Arrange
        File mockFile = mock(File.class);
        ObjectMetadata metadata = new ObjectMetadata();
        when(s3Client.putObject(any(PutObjectRequest.class)))
            .thenThrow(new SdkClientException("S3 error"));

        // Act
        s3WorkspaceService.putObject(BUCKET, FILE_NAME, mockFile, metadata);

        // Assert - exception expected
    }

    // ===== getContent Tests =====

    @Test
    public void testGetContent_Success() throws IOException {
        // Arrange
        String expectedContent = "Line 1\nLine 2\nLine 3";
        ByteArrayInputStream inputStream = new ByteArrayInputStream(expectedContent.getBytes());
        S3ObjectInputStream s3InputStream = new S3ObjectInputStream(inputStream, null);
        
        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(s3InputStream);

        // Act
        String result = s3WorkspaceService.getContent(BUCKET, FILE_NAME);

        // Assert
        assertEquals(expectedContent, result);
        verify(s3Client, times(1)).getObject(any(GetObjectRequest.class));
    }

    @Test
    public void testGetContent_EmptyFile() throws IOException {
        // Arrange
        ByteArrayInputStream inputStream = new ByteArrayInputStream("".getBytes());
        S3ObjectInputStream s3InputStream = new S3ObjectInputStream(inputStream, null);
        
        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(s3InputStream);

        // Act
        String result = s3WorkspaceService.getContent(BUCKET, FILE_NAME);

        // Assert
        assertEquals("", result);
    }

    @Test
    public void testGetContent_VerifiesGetObjectRequest() {
        // Arrange
        ByteArrayInputStream inputStream = new ByteArrayInputStream(CONTENT.getBytes());
        S3ObjectInputStream s3InputStream = new S3ObjectInputStream(inputStream, null);
        ArgumentCaptor<GetObjectRequest> requestCaptor = ArgumentCaptor.forClass(GetObjectRequest.class);
        
        when(s3Client.getObject(any(GetObjectRequest.class))).thenReturn(s3Object);
        when(s3Object.getObjectContent()).thenReturn(s3InputStream);

        // Act
        s3WorkspaceService.getContent(BUCKET, FILE_NAME);

        // Assert
        verify(s3Client).getObject(requestCaptor.capture());
        GetObjectRequest capturedRequest = requestCaptor.getValue();
        assertEquals(BUCKET, capturedRequest.getBucketName());
        assertEquals(FILE_NAME, capturedRequest.getKey());
    }

    @Test(expected = RecoverableException.class)
    public void testGetContent_SdkClientException_ThrowsRecoverableException() {
        // Arrange
        when(s3Client.getObject(any(GetObjectRequest.class)))
            .thenThrow(new SdkClientException("S3 error"));

        // Act
        s3WorkspaceService.getContent(BUCKET, FILE_NAME);

        // Assert - exception expected
    }

    // ===== deleteObject Tests =====

    @Test
    public void testDeleteObject_Success() {
        // Act
        s3WorkspaceService.deleteObject(BUCKET, FILE_NAME);

        // Assert
        verify(s3Client, times(1)).deleteObject(any(DeleteObjectRequest.class));
    }

    @Test
    public void testDeleteObject_VerifiesDeleteObjectRequest() {
        // Arrange
        ArgumentCaptor<DeleteObjectRequest> requestCaptor = ArgumentCaptor.forClass(DeleteObjectRequest.class);

        // Act
        s3WorkspaceService.deleteObject(BUCKET, FILE_NAME);

        // Assert
        verify(s3Client).deleteObject(requestCaptor.capture());
        DeleteObjectRequest capturedRequest = requestCaptor.getValue();
        assertEquals(BUCKET, capturedRequest.getBucketName());
        assertEquals(FILE_NAME, capturedRequest.getKey());
    }

    @Test(expected = RecoverableException.class)
    public void testDeleteObject_SdkClientException_ThrowsRecoverableException() {
        // Arrange
        doThrow(new SdkClientException("S3 error"))
            .when(s3Client).deleteObject(any(DeleteObjectRequest.class));

        // Act
        s3WorkspaceService.deleteObject(BUCKET, FILE_NAME);

        // Assert - exception expected
    }

    // ===== getObjectListing Tests =====

    @Test
    public void testGetObjectListing_WithDelimiter_Success() {
        // Arrange
        String delimiter = "/";
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenReturn(objectListing);

        // Act
        ObjectListing result = s3WorkspaceService.getObjectListing(BUCKET, FOLDER, delimiter);

        // Assert
        assertNotNull(result);
        assertEquals(objectListing, result);
        verify(s3Client, times(1)).listObjects(any(ListObjectsRequest.class));
    }

    @Test
    public void testGetObjectListing_WithDelimiter_VerifiesRequest() {
        // Arrange
        String delimiter = "/";
        ArgumentCaptor<ListObjectsRequest> requestCaptor = ArgumentCaptor.forClass(ListObjectsRequest.class);
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenReturn(objectListing);

        // Act
        s3WorkspaceService.getObjectListing(BUCKET, FOLDER, delimiter);

        // Assert
        verify(s3Client).listObjects(requestCaptor.capture());
        ListObjectsRequest capturedRequest = requestCaptor.getValue();
        assertEquals(BUCKET, capturedRequest.getBucketName());
        assertEquals(FOLDER, capturedRequest.getPrefix());
        assertEquals(delimiter, capturedRequest.getDelimiter());
    }

    @Test
    public void testGetObjectListing_WithoutDelimiter_Success() {
        // Arrange
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenReturn(objectListing);

        // Act
        ObjectListing result = s3WorkspaceService.getObjectListing(BUCKET, FOLDER, null);

        // Assert
        assertNotNull(result);
        assertEquals(objectListing, result);
    }

    @Test
    public void testGetObjectListing_WithoutDelimiter_VerifiesRequest() {
        // Arrange
        ArgumentCaptor<ListObjectsRequest> requestCaptor = ArgumentCaptor.forClass(ListObjectsRequest.class);
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenReturn(objectListing);

        // Act
        s3WorkspaceService.getObjectListing(BUCKET, FOLDER, null);

        // Assert
        verify(s3Client).listObjects(requestCaptor.capture());
        ListObjectsRequest capturedRequest = requestCaptor.getValue();
        assertEquals(BUCKET, capturedRequest.getBucketName());
        assertEquals(FOLDER, capturedRequest.getPrefix());
        assertNull(capturedRequest.getDelimiter());
    }

    @Test(expected = RecoverableException.class)
    public void testGetObjectListing_SdkClientException_ThrowsRecoverableException() {
        // Arrange
        when(s3Client.listObjects(any(ListObjectsRequest.class)))
            .thenThrow(new SdkClientException("S3 error"));

        // Act
        s3WorkspaceService.getObjectListing(BUCKET, FOLDER, "/");

        // Assert - exception expected
    }

    // ===== listSubFolders Tests =====

    @Test
    public void testListSubFolders_Success() {
        // Arrange
        List<String> commonPrefixes = Arrays.asList("folder1/", "folder2/", "folder3/");
        when(objectListing.getCommonPrefixes()).thenReturn(commonPrefixes);
        when(objectListing.isTruncated()).thenReturn(false);
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenReturn(objectListing);

        // Act
        List<String> result = s3WorkspaceService.listSubFolders(BUCKET, FOLDER);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.containsAll(commonPrefixes));
    }

    @Test
    public void testListSubFolders_WithTrailingSlash() {
        // Arrange
        String folderWithSlash = FOLDER + "/";
        List<String> commonPrefixes = Arrays.asList("folder1/");
        when(objectListing.getCommonPrefixes()).thenReturn(commonPrefixes);
        when(objectListing.isTruncated()).thenReturn(false);
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenReturn(objectListing);

        // Act
        List<String> result = s3WorkspaceService.listSubFolders(BUCKET, folderWithSlash);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    public void testListSubFolders_WithoutTrailingSlash_AddsDelimiter() {
        // Arrange
        String folderWithoutSlash = "test-folder";
        ArgumentCaptor<ListObjectsRequest> requestCaptor = ArgumentCaptor.forClass(ListObjectsRequest.class);
        when(objectListing.getCommonPrefixes()).thenReturn(Arrays.asList());
        when(objectListing.isTruncated()).thenReturn(false);
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenReturn(objectListing);

        // Act
        s3WorkspaceService.listSubFolders(BUCKET, folderWithoutSlash);

        // Assert
        verify(s3Client).listObjects(requestCaptor.capture());
        assertEquals("test-folder/", requestCaptor.getValue().getPrefix());
    }

    @Test
    public void testListSubFolders_Truncated_MultiplePages() {
        // Arrange
        List<String> page1Prefixes = Arrays.asList("folder1/", "folder2/");
        List<String> page2Prefixes = Arrays.asList("folder3/", "folder4/");
        
        ObjectListing firstListing = mock(ObjectListing.class);
        ObjectListing secondListing = mock(ObjectListing.class);
        
        when(firstListing.getCommonPrefixes()).thenReturn(page1Prefixes);
        when(firstListing.isTruncated()).thenReturn(true);
        
        when(secondListing.getCommonPrefixes()).thenReturn(page2Prefixes);
        when(secondListing.isTruncated()).thenReturn(false);
        
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenReturn(firstListing);
        when(s3Client.listNextBatchOfObjects(firstListing)).thenReturn(secondListing);

        // Act
        List<String> result = s3WorkspaceService.listSubFolders(BUCKET, FOLDER);

        // Assert
        assertEquals(4, result.size());
        verify(s3Client, times(1)).listNextBatchOfObjects(firstListing);
    }

    @Test
    public void testListSubFolders_EmptyResult() {
        // Arrange
        when(objectListing.getCommonPrefixes()).thenReturn(Arrays.asList());
        when(objectListing.isTruncated()).thenReturn(false);
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenReturn(objectListing);

        // Act
        List<String> result = s3WorkspaceService.listSubFolders(BUCKET, FOLDER);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test(expected = RecoverableException.class)
    public void testListSubFolders_SdkClientException_ThrowsRecoverableException() {
        // Arrange
        when(s3Client.listObjects(any(ListObjectsRequest.class)))
            .thenThrow(new SdkClientException("S3 error"));

        // Act
        s3WorkspaceService.listSubFolders(BUCKET, FOLDER);

        // Assert - exception expected
    }

    // ===== getS3Objects Tests =====

    @Test
    public void testGetS3Objects_Success() {
        // Arrange
        S3ObjectSummary summary1 = new S3ObjectSummary();
        summary1.setKey("file1.txt");
        S3ObjectSummary summary2 = new S3ObjectSummary();
        summary2.setKey("file2.txt");
        List<S3ObjectSummary> summaries = Arrays.asList(summary1, summary2);
        
        when(objectListing.getObjectSummaries()).thenReturn(summaries);
        when(objectListing.isTruncated()).thenReturn(false);
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenReturn(objectListing);

        // Act
        List<S3ObjectSummary> result = s3WorkspaceService.getS3Objects(BUCKET, FOLDER);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    public void testGetS3Objects_Truncated_MultiplePages() {
        // Arrange
        S3ObjectSummary summary1 = new S3ObjectSummary();
        summary1.setKey("file1.txt");
        S3ObjectSummary summary2 = new S3ObjectSummary();
        summary2.setKey("file2.txt");
        
        ObjectListing firstListing = mock(ObjectListing.class);
        ObjectListing secondListing = mock(ObjectListing.class);
        
        when(firstListing.getObjectSummaries()).thenReturn(Arrays.asList(summary1));
        when(firstListing.isTruncated()).thenReturn(true);
        
        when(secondListing.getObjectSummaries()).thenReturn(Arrays.asList(summary2));
        when(secondListing.isTruncated()).thenReturn(false);
        
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenReturn(firstListing);
        when(s3Client.listNextBatchOfObjects(firstListing)).thenReturn(secondListing);

        // Act
        List<S3ObjectSummary> result = s3WorkspaceService.getS3Objects(BUCKET, FOLDER);

        // Assert
        assertEquals(2, result.size());
        verify(s3Client, times(1)).listNextBatchOfObjects(firstListing);
    }

    @Test
    public void testGetS3Objects_EmptyResult() {
        // Arrange
        when(objectListing.getObjectSummaries()).thenReturn(Arrays.asList());
        when(objectListing.isTruncated()).thenReturn(false);
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenReturn(objectListing);

        // Act
        List<S3ObjectSummary> result = s3WorkspaceService.getS3Objects(BUCKET, FOLDER);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test(expected = RecoverableException.class)
    public void testGetS3Objects_SdkClientException_ThrowsRecoverableException() {
        // Arrange
        when(s3Client.listObjects(any(ListObjectsRequest.class)))
            .thenThrow(new SdkClientException("S3 error"));

        // Act
        s3WorkspaceService.getS3Objects(BUCKET, FOLDER);

        // Assert - exception expected
    }

    // ===== createMultiPartUploader Tests =====

    @Test
    public void testCreateMultiPartUploader_Success() {
        // Act
        MultiPartUploader result = s3WorkspaceService.createMultiPartUploader(BUCKET, FILE_NAME);

        // Assert
        assertNotNull(result);
    }

    // ===== getNextObjectListingBatch Tests =====

    @Test
    public void testGetNextObjectListingBatch_Success() {
        // Arrange
        ObjectListing nextListing = mock(ObjectListing.class);
        when(s3Client.listNextBatchOfObjects(objectListing)).thenReturn(nextListing);

        // Act
        ObjectListing result = s3WorkspaceService.getNextObjectListingBatch(objectListing);

        // Assert
        assertNotNull(result);
        assertEquals(nextListing, result);
        verify(s3Client, times(1)).listNextBatchOfObjects(objectListing);
    }

    @Test
    public void testGetNextObjectListingBatch_NullInput_ReturnsNull() {
        // Act
        ObjectListing result = s3WorkspaceService.getNextObjectListingBatch(null);

        // Assert
        assertNull(result);
        verify(s3Client, never()).listNextBatchOfObjects(any(ObjectListing.class));
    }

    // ===== Constant Tests =====

    @Test
    public void testS3PathDelimiterConstant() {
        // Assert
        assertEquals("/", S3WorkspaceService.S3_PATH_DELIMITER);
    }
}
