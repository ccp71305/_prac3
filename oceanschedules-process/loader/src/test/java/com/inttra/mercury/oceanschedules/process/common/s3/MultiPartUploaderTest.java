package com.inttra.mercury.oceanschedules.process.common.s3;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.InitiateMultipartUploadRequest;
import com.amazonaws.services.s3.model.InitiateMultipartUploadResult;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class MultiPartUploaderTest {
    @Mock
    AmazonS3 s3Client;

    @Mock
    InitiateMultipartUploadResult initResult;

    private String bucket = "bucket";
    private String objectName = "objectName";

    @InjectMocks
    private MultiPartUploader multiPartUploader;

    private String errorMessage = "Mocked error";

    @Before
    public void setUp() throws Exception {
        multiPartUploader = new MultiPartUploader(bucket, objectName);
        MockitoAnnotations.initMocks(this);
    }
    @Test
    public void getBucket() {
        assertEquals(bucket, multiPartUploader.getBucket());
    }

    @Test
    public void getObjectName() {
        assertEquals(objectName, multiPartUploader.getObjectName());
    }

    @Test
    public void failedInitializeRequest() {
        when(s3Client.initiateMultipartUpload(any(InitiateMultipartUploadRequest.class)))
                .thenThrow(new Exception(errorMessage));
        multiPartUploader.initializeRequest();
        assertEquals(initResult, multiPartUploader.getInitResponse());
    }

    @Test
    public void getInitResponse() {
        when(s3Client.initiateMultipartUpload(any(InitiateMultipartUploadRequest.class)))
                .thenReturn(initResult);
        multiPartUploader.initializeRequest();
        assertEquals(initResult, multiPartUploader.getInitResponse());
    }

    @Test
    public void getTotalParts() {
    }

    @Test
    public void getPartETags() {
    }

    @Test
    public void getTotalContentSize() {
    }

    @Test
    public void initializeRequest() {
    }

    @Test
    public void uploadContent() {
    }

    @Test
    public void completeUpload() {
    }

    @Test
    public void abortUpload() {
    }
}