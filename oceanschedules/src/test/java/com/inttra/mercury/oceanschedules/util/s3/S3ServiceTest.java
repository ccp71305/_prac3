package com.inttra.mercury.oceanschedules.util.s3;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.CopyObjectResult;
import com.amazonaws.services.s3.model.DeleteObjectsRequest;
import com.amazonaws.services.s3.model.DeleteObjectsResult;
import com.amazonaws.services.s3.model.ListObjectsRequest;
import com.amazonaws.services.s3.model.ObjectListing;
import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.inttra.mercury.oceanschedules.util.AWSUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class S3ServiceTest {
    @Mock
    private AmazonS3 s3Client;

    private S3Service s3Service;

    private static final String TEST_BUCKET = "test-bucket";
    private static final String TEST_FOLDER = "test-folder";
    private static final String TEST_SOURCE_FILE = "source/file.txt";
    private static final String TEST_TARGET_FILE = "target/file.txt";
    
    @BeforeEach
    public void setUp() {
        s3Service = new S3Service(s3Client);
    }

    // ========== listSubFolders Tests ==========

    // ========== listSubFolders Tests ==========

    @Test
    public void testValidListSubFolders(@Mock ObjectListing objectListing) {
        String bucket = "bucket";
        String folder = "os/";
        List<String> commonPrefixes = Arrays.asList("SCAC1/", "SCAC2/");
        
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenReturn(objectListing);
        when(objectListing.getCommonPrefixes()).thenReturn(commonPrefixes);
        when(objectListing.isTruncated()).thenReturn(false);

        List<String> actualPrefixes = s3Service.listSubFolders(bucket, folder);
        
        assertNotNull(actualPrefixes);
        assertEquals(commonPrefixes.size(), actualPrefixes.size());
        assertTrue(actualPrefixes.contains("SCAC1/"));
        assertTrue(actualPrefixes.contains("SCAC2/"));
    }

    @Test
    public void testListSubFolders_WithoutTrailingSlash(@Mock ObjectListing objectListing) {
        String bucket = TEST_BUCKET;
        String folder = "test-folder";
        List<String> commonPrefixes = Arrays.asList("test-folder/sub1/");
        
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenReturn(objectListing);
        when(objectListing.getCommonPrefixes()).thenReturn(commonPrefixes);
        when(objectListing.isTruncated()).thenReturn(false);

        List<String> result = s3Service.listSubFolders(bucket, folder);
        
        assertNotNull(result);
        assertEquals(1, result.size());
        
        ArgumentCaptor<ListObjectsRequest> captor = ArgumentCaptor.forClass(ListObjectsRequest.class);
        verify(s3Client).listObjects(captor.capture());
        assertEquals("test-folder/", captor.getValue().getPrefix());
        assertEquals("/", captor.getValue().getDelimiter());
    }

    @Test
    public void testListSubFolders_WithTruncation(@Mock ObjectListing firstListing, @Mock ObjectListing secondListing) {
        String bucket = TEST_BUCKET;
        String folder = TEST_FOLDER;
        
        when(firstListing.getCommonPrefixes()).thenReturn(Arrays.asList("test-folder/sub1/"));
        when(firstListing.isTruncated()).thenReturn(true);
        
        when(secondListing.getCommonPrefixes()).thenReturn(Arrays.asList("test-folder/sub2/"));
        when(secondListing.isTruncated()).thenReturn(false);
        
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenReturn(firstListing);
        when(s3Client.listNextBatchOfObjects(firstListing)).thenReturn(secondListing);

        List<String> result = s3Service.listSubFolders(bucket, folder);
        
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(s3Client).listObjects(any(ListObjectsRequest.class));
        verify(s3Client).listNextBatchOfObjects(firstListing);
    }

    @Test
    public void testListSubFolders_ExceedsLimit(@Mock ObjectListing objectListing) {
        String bucket = TEST_BUCKET;
        String folder = TEST_FOLDER;
        
        List<String> largePrefixList = new ArrayList<>();
        for (int i = 0; i < 100001; i++) {
            largePrefixList.add("test-folder/sub" + i + "/");
        }
        when(objectListing.getCommonPrefixes()).thenReturn(largePrefixList);
        when(objectListing.isTruncated()).thenReturn(true);
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenReturn(objectListing);

        IndexOutOfBoundsException exception = assertThrows(IndexOutOfBoundsException.class, 
            () -> s3Service.listSubFolders(bucket, folder));
        assertTrue(exception.getMessage().contains("Retrieved too many S3 objects"));
    }

    @Test
    public void testOneRetryListSubFolders(@Mock ObjectListing objectListing) {
        String bucket = "bucket";
        String folder = "os/";
        List<String> commonPrefixes = Arrays.asList("SCAC1", "SCAC2");

        AmazonServiceException exception = new AmazonServiceException("Mocked error");
        exception.setStatusCode(429);
        
        when(s3Client.listObjects(any(ListObjectsRequest.class)))
                .thenThrow(exception)
                .thenReturn(objectListing);
        when(objectListing.getCommonPrefixes()).thenReturn(commonPrefixes);
        when(objectListing.isTruncated()).thenReturn(false);

        List<String> actualPrefixes = s3Service.listSubFolders(bucket, folder);
        assertEquals(commonPrefixes.size(), actualPrefixes.size());
        verify(s3Client, times(2)).listObjects(any(ListObjectsRequest.class));
    }

    @Test
    public void testRetryFailureListSubFolders(@Mock ObjectListing objectListing) {
        String bucket = "bucket";
        String folder = "os/";
        
        AmazonServiceException exception1 = new AmazonServiceException("Mocked error");
        exception1.setStatusCode(429);
        AmazonServiceException exception2 = new AmazonServiceException("Mocked error");
        exception2.setStatusCode(429);
        AmazonServiceException exception3 = new AmazonServiceException("Mocked error");
        exception3.setStatusCode(429);
        
        when(s3Client.listObjects(any(ListObjectsRequest.class)))
                .thenThrow(exception1)
                .thenThrow(exception2)
                .thenThrow(exception3);

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> {
            s3Service.listSubFolders(bucket, folder);
        });
        assertTrue(thrown.getMessage().contains("Reached maximum number of retires"));
        verify(s3Client, times(3)).listObjects(any(ListObjectsRequest.class));
    }

    @Test
    public void testFailedListSubFolders(@Mock ObjectListing objectListing) {
        String bucket = "bucket";
        String folder = "os/";
        
        AmazonServiceException exception = new AmazonServiceException("Mocked error");
        exception.setStatusCode(1);
        
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenThrow(exception);

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> {
            s3Service.listSubFolders(bucket, folder);
        });
        assertTrue(thrown.getMessage().contains("Unable to list objects for"));
        assertEquals(exception, thrown.getCause());
    }

    @Test
    public void testListSubFolders_EmptyResult(@Mock ObjectListing objectListing) {
        when(objectListing.getCommonPrefixes()).thenReturn(new ArrayList<>());
        when(objectListing.isTruncated()).thenReturn(false);
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenReturn(objectListing);

        List<String> result = s3Service.listSubFolders(TEST_BUCKET, TEST_FOLDER);
        
        assertNotNull(result);
        assertEquals(0, result.size());
    }

    // ========== deleteFolder Tests ==========

    @Test
    public void testDeleteFolder_Success(@Mock ObjectListing objectListing) {
        S3ObjectSummary summary1 = new S3ObjectSummary();
        summary1.setKey("test-folder/file1.txt");
        S3ObjectSummary summary2 = new S3ObjectSummary();
        summary2.setKey("test-folder/file2.txt");
        
        when(objectListing.getObjectSummaries()).thenReturn(Arrays.asList(summary1, summary2));
        when(objectListing.isTruncated()).thenReturn(false);
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenReturn(objectListing);
        
        DeleteObjectsResult deleteResult = new DeleteObjectsResult(
            Arrays.asList(
                new DeleteObjectsResult.DeletedObject(),
                new DeleteObjectsResult.DeletedObject()
            )
        );
        when(s3Client.deleteObjects(any(DeleteObjectsRequest.class))).thenReturn(deleteResult);

        int result = s3Service.deleteFolder(TEST_BUCKET, TEST_FOLDER);
        
        assertEquals(2, result);
        verify(s3Client).listObjects(any(ListObjectsRequest.class));
        verify(s3Client).deleteObjects(any(DeleteObjectsRequest.class));
    }

    @Test
    public void testDeleteFolder_WithTruncation(@Mock ObjectListing firstListing, @Mock ObjectListing secondListing) {
        S3ObjectSummary summary1 = new S3ObjectSummary();
        summary1.setKey("test-folder/file1.txt");
        S3ObjectSummary summary2 = new S3ObjectSummary();
        summary2.setKey("test-folder/file2.txt");
        
        when(firstListing.getObjectSummaries()).thenReturn(Arrays.asList(summary1));
        when(firstListing.isTruncated()).thenReturn(true);
        
        when(secondListing.getObjectSummaries()).thenReturn(Arrays.asList(summary2));
        when(secondListing.isTruncated()).thenReturn(false);
        
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenReturn(firstListing);
        when(s3Client.listNextBatchOfObjects(firstListing)).thenReturn(secondListing);
        
        DeleteObjectsResult deleteResult1 = new DeleteObjectsResult(
            Arrays.asList(new DeleteObjectsResult.DeletedObject())
        );
        DeleteObjectsResult deleteResult2 = new DeleteObjectsResult(
            Arrays.asList(new DeleteObjectsResult.DeletedObject())
        );
        when(s3Client.deleteObjects(any(DeleteObjectsRequest.class)))
            .thenReturn(deleteResult1)
            .thenReturn(deleteResult2);

        int result = s3Service.deleteFolder(TEST_BUCKET, TEST_FOLDER);
        
        assertEquals(2, result);
        verify(s3Client).listObjects(any(ListObjectsRequest.class));
        verify(s3Client).listNextBatchOfObjects(firstListing);
        verify(s3Client, times(2)).deleteObjects(any(DeleteObjectsRequest.class));
    }

    @Test
    public void testDeleteFolder_EmptyFolder(@Mock ObjectListing objectListing, @Mock DeleteObjectsResult deleteResult) {
        when(objectListing.getObjectSummaries()).thenReturn(new ArrayList<>());
        when(objectListing.isTruncated()).thenReturn(false);
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenReturn(objectListing);
        when(deleteResult.getDeletedObjects()).thenReturn(new ArrayList<>());
        when(s3Client.deleteObjects(any(DeleteObjectsRequest.class))).thenReturn(deleteResult);

        int result = s3Service.deleteFolder(TEST_BUCKET, TEST_FOLDER);
        
        assertEquals(0, result);
        verify(s3Client).listObjects(any(ListObjectsRequest.class));
        // No delete call should be made since there are no objects
    }

    @Test
    public void testDeleteFolder_ListRetryFailure() {
        AmazonServiceException exception = new AmazonServiceException("Retryable error");
        exception.setStatusCode(429);
        
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenThrow(exception);

        RuntimeException thrown = assertThrows(RuntimeException.class, 
            () -> s3Service.deleteFolder(TEST_BUCKET, TEST_FOLDER));
        assertTrue(thrown.getMessage().contains("Reached maximum number of retires"));
        verify(s3Client, times(3)).listObjects(any(ListObjectsRequest.class));
    }

    @Test
    public void testDeleteFolder_DeleteRetryFailure(@Mock ObjectListing objectListing) {
        S3ObjectSummary summary = new S3ObjectSummary();
        summary.setKey("test-folder/file1.txt");
        lenient().when(objectListing.getObjectSummaries()).thenReturn(Arrays.asList(summary));
        lenient().when(objectListing.isTruncated()).thenReturn(false);
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenReturn(objectListing);
        
        AmazonServiceException exception = new AmazonServiceException("Retryable error");
        exception.setStatusCode(429);
        when(s3Client.deleteObjects(any(DeleteObjectsRequest.class))).thenThrow(exception);

        RuntimeException thrown = assertThrows(RuntimeException.class, 
            () -> s3Service.deleteFolder(TEST_BUCKET, TEST_FOLDER));
        assertTrue(thrown.getMessage().contains("Reached maximum number of retires"));
        verify(s3Client, times(3)).deleteObjects(any(DeleteObjectsRequest.class));
    }

    @Test
    public void testDeleteFolder_NonRetryableException(@Mock ObjectListing objectListing) {
        AmazonServiceException exception = new AmazonServiceException("Non-retryable error");
        exception.setStatusCode(400);
        
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenThrow(exception);

        RuntimeException thrown = assertThrows(RuntimeException.class, 
            () -> s3Service.deleteFolder(TEST_BUCKET, TEST_FOLDER));
        assertTrue(thrown.getMessage().contains("Unable to list objects for delete"));
        assertEquals(exception, thrown.getCause());
        verify(s3Client, times(1)).listObjects(any(ListObjectsRequest.class));
    }

    @Test
    public void testDeleteFolder_LargeNumberOfFiles(@Mock ObjectListing objectListing) {
        List<S3ObjectSummary> summaries = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            S3ObjectSummary summary = new S3ObjectSummary();
            summary.setKey("test-folder/file" + i + ".txt");
            summaries.add(summary);
        }
        when(objectListing.getObjectSummaries()).thenReturn(summaries);
        when(objectListing.isTruncated()).thenReturn(false);
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenReturn(objectListing);
        
        List<DeleteObjectsResult.DeletedObject> deletedObjects = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            deletedObjects.add(new DeleteObjectsResult.DeletedObject());
        }
        DeleteObjectsResult deleteResult = new DeleteObjectsResult(deletedObjects);
        when(s3Client.deleteObjects(any(DeleteObjectsRequest.class))).thenReturn(deleteResult);

        int result = s3Service.deleteFolder(TEST_BUCKET, TEST_FOLDER);
        
        assertEquals(100, result);
        
        ArgumentCaptor<DeleteObjectsRequest> captor = ArgumentCaptor.forClass(DeleteObjectsRequest.class);
        verify(s3Client).deleteObjects(captor.capture());
        DeleteObjectsRequest request = captor.getValue();
        assertEquals(TEST_BUCKET, request.getBucketName());
        assertEquals(100, request.getKeys().size());
        assertFalse(request.getQuiet());
    }

    // ========== getS3Objects Tests ==========

    @Test
    public void testGetS3Objects_Success(@Mock ObjectListing objectListing) {
        S3ObjectSummary summary1 = new S3ObjectSummary();
        summary1.setKey("test-folder/file1.txt");
        S3ObjectSummary summary2 = new S3ObjectSummary();
        summary2.setKey("test-folder/file2.txt");
        
        when(objectListing.getObjectSummaries()).thenReturn(Arrays.asList(summary1, summary2));
        when(objectListing.isTruncated()).thenReturn(false);
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenReturn(objectListing);

        List<S3ObjectSummary> result = s3Service.getS3Objects(TEST_BUCKET, TEST_FOLDER);
        
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(s3Client).listObjects(any(ListObjectsRequest.class));
    }

    @Test
    public void testGetS3Objects_WithTruncation(@Mock ObjectListing firstListing, @Mock ObjectListing secondListing) {
        S3ObjectSummary summary1 = new S3ObjectSummary();
        summary1.setKey("test-folder/file1.txt");
        S3ObjectSummary summary2 = new S3ObjectSummary();
        summary2.setKey("test-folder/file2.txt");
        
        when(firstListing.getObjectSummaries()).thenReturn(Arrays.asList(summary1));
        when(firstListing.isTruncated()).thenReturn(true);
        
        when(secondListing.getObjectSummaries()).thenReturn(Arrays.asList(summary2));
        when(secondListing.isTruncated()).thenReturn(false);
        
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenReturn(firstListing);
        when(s3Client.listNextBatchOfObjects(firstListing)).thenReturn(secondListing);

        List<S3ObjectSummary> result = s3Service.getS3Objects(TEST_BUCKET, TEST_FOLDER);
        
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(s3Client).listObjects(any(ListObjectsRequest.class));
        verify(s3Client).listNextBatchOfObjects(firstListing);
    }

    @Test
    public void testGetS3ObjectsTooManyObjects(@Mock ObjectListing objectListing) {
        String bucket = "bucket";
        String folder = "os/";
        
        List<S3ObjectSummary> largeSummaryList = new ArrayList<>();
        for (int i = 0; i < 2000001; i++) {
            S3ObjectSummary summary = new S3ObjectSummary();
            summary.setKey("test-folder/file" + i + ".txt");
            largeSummaryList.add(summary);
        }
        when(objectListing.getObjectSummaries()).thenReturn(largeSummaryList);
        when(objectListing.isTruncated()).thenReturn(true);
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenReturn(objectListing);

        IndexOutOfBoundsException exception = assertThrows(IndexOutOfBoundsException.class, 
            () -> s3Service.getS3Objects(bucket, folder));
        assertTrue(exception.getMessage().contains("Retrieved too many S3 objects"));
    }

    @Test
    public void testGetS3Objects_SdkClientException() {
        SdkClientException exception = new SdkClientException("Error listing objects");
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenThrow(exception);

        RuntimeException thrown = assertThrows(RuntimeException.class, 
            () -> s3Service.getS3Objects(TEST_BUCKET, TEST_FOLDER));
        assertEquals(exception, thrown.getCause());
    }

    @Test
    public void testGetS3Objects_EmptyFolder(@Mock ObjectListing objectListing) {
        when(objectListing.getObjectSummaries()).thenReturn(new ArrayList<>());
        when(objectListing.isTruncated()).thenReturn(false);
        when(s3Client.listObjects(any(ListObjectsRequest.class))).thenReturn(objectListing);

        List<S3ObjectSummary> result = s3Service.getS3Objects(TEST_BUCKET, TEST_FOLDER);
        
        assertNotNull(result);
        assertEquals(0, result.size());
    }

    // ========== copyObject Tests ==========

    @Test
    public void testCopyObject_Success(@Mock CopyObjectResult copyResult) {
        when(s3Client.copyObject(TEST_BUCKET, TEST_SOURCE_FILE, TEST_BUCKET, TEST_TARGET_FILE)).thenReturn(copyResult);

        s3Service.copyObject(TEST_BUCKET, TEST_SOURCE_FILE, TEST_BUCKET, TEST_TARGET_FILE);
        
        verify(s3Client).copyObject(TEST_BUCKET, TEST_SOURCE_FILE, TEST_BUCKET, TEST_TARGET_FILE);
    }

    @Test
    public void testCopyObject_DifferentBuckets(@Mock CopyObjectResult copyResult) {
        String targetBucket = "target-bucket";
        when(s3Client.copyObject(TEST_BUCKET, TEST_SOURCE_FILE, targetBucket, TEST_TARGET_FILE)).thenReturn(copyResult);

        s3Service.copyObject(TEST_BUCKET, TEST_SOURCE_FILE, targetBucket, TEST_TARGET_FILE);
        
        verify(s3Client).copyObject(TEST_BUCKET, TEST_SOURCE_FILE, targetBucket, TEST_TARGET_FILE);
    }

    @Test
    public void testCopyObjectFailed(@Mock ObjectListing objectListing) {
        String sourceBucket = "bucket";
        String sourceFolder = "os/";
        String destBucket = "bucket";
        String destFolder = "purge/";
        
        AmazonServiceException exception = new AmazonServiceException("Mocked error");
        exception.setStatusCode(1);
        
        when(s3Client.copyObject(sourceBucket, sourceFolder, destBucket, destFolder))
                .thenThrow(exception);

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> {
            s3Service.copyObject(sourceBucket, sourceFolder, destBucket, destFolder);
        });
        assertEquals(exception, thrown.getCause());
    }

    @Test
    public void testCopyObject_SdkClientException() {
        SdkClientException exception = new SdkClientException("Error copying object");
        doThrow(exception).when(s3Client).copyObject(TEST_BUCKET, TEST_SOURCE_FILE, TEST_BUCKET, TEST_TARGET_FILE);

        RuntimeException thrown = assertThrows(RuntimeException.class, 
            () -> s3Service.copyObject(TEST_BUCKET, TEST_SOURCE_FILE, TEST_BUCKET, TEST_TARGET_FILE));
        assertEquals(exception, thrown.getCause());
    }

    // ========== Constant Tests ==========

    @Test
    public void testS3PathDelimiterConstant() {
        assertEquals("/", S3Service.S3_PATH_DELIMITER);
    }
}