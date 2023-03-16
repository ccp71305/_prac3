package com.inttra.mercury.oceanschedules.util.s3;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.ListObjectsRequest;
import com.amazonaws.services.s3.model.ObjectListing;
import com.amazonaws.services.s3.model.S3ObjectSummary;
import mockit.Expectations;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;

public class S3ServiceTest {
    @Mocked
    private AmazonS3 s3Client;

    private S3Service s3Service;
    @Before
    public void setUp() {
        s3Service = new S3Service(s3Client);
    }

    @Test
    public void testValidListSubFolders(@Mocked ObjectListing objectListing) {
        String bucket = "bucket";
        String folder = "os/";
        List<String> commonPrefixes = Arrays.asList("SCAC1", "SCAC2");
        new Expectations() {{
            s3Client.listObjects((ListObjectsRequest)any);
            result = objectListing;

            objectListing.getCommonPrefixes();
            result = commonPrefixes;
        }};

        List<String> actualPrefixes = s3Service.listSubFolders(bucket, folder);
        assertEquals(commonPrefixes.size(), actualPrefixes.size());
    }

    @Test
    public void testOneRetryListSubFolders(@Mocked ObjectListing objectListing) {

        new MockUp<AmazonServiceException>() {
            @Mock
            int getStatusCode() {
                return 429;
            }
        };

        String bucket = "bucket";
        String folder = "os/";
        List<String> commonPrefixes = Arrays.asList("SCAC1", "SCAC2");

        new Expectations() {{
            s3Client.listObjects((ListObjectsRequest)any);
            result = new AmazonServiceException("Mocked error");
            result = objectListing;

            objectListing.getCommonPrefixes();
            result = commonPrefixes;
        }};

        List<String> actualPrefixes = s3Service.listSubFolders(bucket, folder);
        assertEquals(commonPrefixes.size(), actualPrefixes.size());
    }

    @Test(expected = RuntimeException.class)
    public void testRetryFailureListSubFolders(@Mocked ObjectListing objectListing) {

        new MockUp<AmazonServiceException>() {
            @Mock
            int getStatusCode() {
                return 429;
            }
        };

        String bucket = "bucket";
        String folder = "os/";
        new Expectations() {{
            s3Client.listObjects((ListObjectsRequest)any);
            result = new AmazonServiceException("Mocked error");
            result = new AmazonServiceException("Mocked error");
            result = new AmazonServiceException("Mocked error");
            result = new AmazonServiceException("Mocked error");

        }};

        s3Service.listSubFolders(bucket, folder);
    }

    @Test(expected = RuntimeException.class)
    public void testFailedListSubFolders(@Mocked ObjectListing objectListing) {

        new MockUp<AmazonServiceException>() {
            @Mock
            int getStatusCode() {
                return 1;
            }
        };

        String bucket = "bucket";
        String folder = "os/";
        new Expectations() {{
            s3Client.listObjects((ListObjectsRequest)any);
            result = new AmazonServiceException("Mocked error");
        }};

        s3Service.listSubFolders(bucket, folder);
    }

    @Test(expected = RuntimeException.class)
    public void testGetS3ObjectsTooManyObjects(@Mocked ObjectListing objectListing) {

        new MockUp<AmazonServiceException>() {
            @Mock
            int getStatusCode() {
                return 1;
            }
        };

        new MockUp<Set<S3ObjectSummary>>() {
            @Mock
            int szie() {
                return 2000000;
            }
        };

        String bucket = "bucket";
        String folder = "os/";
        new Expectations() {{
            s3Client.listObjects((ListObjectsRequest)any);
            result = new AmazonServiceException("Mocked error");
        }};

        List<S3ObjectSummary> objList = s3Service.getS3Objects(bucket, folder);
    }

    @Test(expected = RuntimeException.class)
    public void testCopyObjectFailed(@Mocked ObjectListing objectListing) {

        new MockUp<AmazonServiceException>() {
            @Mock
            int getStatusCode() {
                return 1;
            }
        };

        String sourceBucket = "bucket";
        String sourceFolder = "os/";
        String destBucket = "bucket";
        String destFolder = "purge/";
        new Expectations() {{
            s3Client.copyObject(sourceBucket, sourceFolder,
                    destBucket,
                    destFolder);
            result = new AmazonServiceException("Mocked error");
        }};

        s3Service.copyObject(sourceBucket, sourceFolder,
                destBucket,
                destFolder);
    }
}