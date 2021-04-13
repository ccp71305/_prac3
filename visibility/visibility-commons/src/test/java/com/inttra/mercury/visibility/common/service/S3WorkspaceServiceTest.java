package com.inttra.mercury.visibility.common.service;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectInputStream;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

public class S3WorkspaceServiceTest {
    @Mocked
    private AmazonS3 s3Client;

    S3WorkspaceService s3WorkspaceService;

    @Before
    public void setup() {
        s3WorkspaceService = new S3WorkspaceService(s3Client);
    }

    @Test
    public void validPuContent() {
        String bucket = "bucket";
        String fileName = "fileName";
        String content = "content";
        PutObjectResult response = new PutObjectResult();
        new Expectations() {{
            s3Client.putObject(bucket, fileName, content);
            result = response;
        }};

        PutObjectResult actualResponse = s3WorkspaceService.putObject(bucket, fileName, content);
        assertEquals(response, actualResponse);

    }

    @Test(expected = SdkClientException.class)
    public void failedPuContent() {
        String bucket = "bucket";
        String fileName = "fileName";
        String content = "content";
        new Expectations() {{
            s3Client.putObject(bucket, fileName, content);
            result = new SdkClientException("Mocked error");
        }};

        s3WorkspaceService.putObject(bucket, fileName, content);
        fail("Should have thrown an exception");

    }

    @Test
    public void validGetContent(@Mocked S3Object s3object) throws Exception {
        String bucket = "bucket";
        String fileName = "fileName";
        String content = "content";
        InputStream inputStream = new ByteArrayInputStream(content.getBytes());;
        S3ObjectInputStream s3InputStream = new S3ObjectInputStream(inputStream, null);
        new Expectations() {{
            s3Client.getObject((GetObjectRequest)any);
            result = s3object;

            s3object.getObjectContent();
            result = s3InputStream;
        }};

        String actualResponse = s3WorkspaceService.getEncodedContent(bucket, fileName);
        assertEquals(content, actualResponse);
    }

    @Test(expected = AmazonServiceException.class)
    public void failedGetContent() throws Exception {
        String bucket = "bucket";
        String fileName = "fileName";
        new Expectations() {{
            s3Client.getObject((GetObjectRequest)any);
            result = new AmazonServiceException("Mocked error");
        }};

        s3WorkspaceService.getEncodedContent(bucket, fileName);
        fail("Should have thrown an exception");
    }
}