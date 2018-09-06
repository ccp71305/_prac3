package com.inttra.mercury.oceanschedules.service.s3;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.ListObjectsRequest;
import com.amazonaws.services.s3.model.ObjectListing;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.FormatList;
import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.List;

import static com.inttra.mercury.oceanschedules.service.s3.S3Service.S3_PATH_DELIMITER;
import static org.junit.Assert.assertEquals;

@RunWith(JMockit.class)
public class S3ServiceTest {
    @Mocked
    private AmazonS3 s3Client;

    private S3Service s3Service;
    @Before
    public void setUp() {
        s3Service = new S3Service(s3Client);
    }

    @Test
    public void testAddPrefixDelimiter() {
        String prefix = "bucket";
        String expected = prefix + S3_PATH_DELIMITER;
        String actual = Deencapsulation.invoke(s3Service, "addPrefixDelimiter", new Class[]{String.class}, prefix);
        assertEquals(expected, actual);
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
}