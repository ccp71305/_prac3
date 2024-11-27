package com.inttra.mercury.visibility.common.service;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.services.s3.model.S3ObjectInputStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class S3WorkspaceServiceTest {
    @Mock
    private AmazonS3 s3Client;

    S3WorkspaceService s3WorkspaceService;

    @BeforeEach
    public void setup() {
        s3WorkspaceService = new S3WorkspaceService(s3Client);
    }

    @Test
    public void validPuContent() {
        String bucket = "bucket";
        String fileName = "fileName";
        String content = "content";
        PutObjectResult response = new PutObjectResult();
        when(s3Client.putObject(bucket, fileName, content)).thenReturn(response);
        PutObjectResult actualResponse = s3WorkspaceService.putObject(bucket, fileName, content);
        assertEquals(response, actualResponse);
    }

    @Test
    public void failedPuContent() {
        String bucket = "bucket";
        String fileName = "fileName";
        String content = "content";
        when(s3Client.putObject(bucket, fileName, content)).thenThrow(new SdkClientException("Mocked error"));
        assertThrows(SdkClientException.class, ()->s3WorkspaceService.putObject(bucket, fileName, content));
    }

    @Test
    public void validGetContent() throws Exception {
        S3Object s3object = Mockito.mock(S3Object.class);
        String bucket = "bucket";
        String fileName = "fileName";
        String content = "content";
        InputStream inputStream = new ByteArrayInputStream(content.getBytes());;
        S3ObjectInputStream s3InputStream = new S3ObjectInputStream(inputStream, null);
        when(s3Client.getObject(any())).thenReturn(s3object);
        when(s3object.getObjectContent()).thenReturn(s3InputStream);

        String actualResponse = s3WorkspaceService.getEncodedContent(bucket, fileName);
        assertEquals(content, actualResponse);
    }

    @Test
    public void failedGetContent() throws Exception {
        String bucket = "bucket";
        String fileName = "fileName";
        when(s3Client.getObject(any())).thenThrow(new AmazonServiceException("Mocked error"));
        assertThrows(AmazonServiceException.class, ()-> s3WorkspaceService.getEncodedContent(bucket, fileName));
    }
}