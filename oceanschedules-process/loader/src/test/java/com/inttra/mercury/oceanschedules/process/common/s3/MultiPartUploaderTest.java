package com.inttra.mercury.oceanschedules.process.common.s3;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.AbortMultipartUploadRequest;
import com.amazonaws.services.s3.model.CompleteMultipartUploadRequest;
import com.amazonaws.services.s3.model.CompleteMultipartUploadResult;
import com.amazonaws.services.s3.model.InitiateMultipartUploadRequest;
import com.amazonaws.services.s3.model.InitiateMultipartUploadResult;
import com.amazonaws.services.s3.model.PartETag;
import com.amazonaws.services.s3.model.UploadPartRequest;
import com.amazonaws.services.s3.model.UploadPartResult;
import com.inttra.mercury.oceanschedules.process.common.externalwrapper.exception.UnrecoverableAWSException;
import com.inttra.mercury.oceanschedules.process.common.listener.Listener;
import com.inttra.mercury.oceanschedules.process.common.listener.support.ListenerManager;
import com.inttra.mercury.oceanschedules.process.loader.OceanSchedulesLoader;
import mockit.Deencapsulation;
import mockit.MockUp;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import javax.ws.rs.ProcessingException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class MultiPartUploaderTest {
    @Mock
    AmazonS3 s3Client;

    @Mock
    InitiateMultipartUploadResult initResult;

    private String bucket = "bucket";
    private String objectName = "objectName";

    private MultiPartUploader multiPartUploader;

    private String errorMessage = "Mocked error";

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        multiPartUploader = MultiPartUploader.create(s3Client, bucket, objectName);
    }

    /**
     * Test getBucket method
     */
    @Test
    public void getBucket() {
        assertEquals(bucket, multiPartUploader.getBucket());
    }

    /**
     * Test getObjectName method
     */
    @Test
    public void getObjectName() {
        assertEquals(objectName, multiPartUploader.getObjectName());
    }

    /**
     * Test failure with initializeRequest method
     */
    @Test(expected = UnrecoverableAWSException.class)
    public void failedInitializeRequest() {
        when(s3Client.initiateMultipartUpload(any(InitiateMultipartUploadRequest.class)))
                .thenThrow(new AmazonServiceException(errorMessage));
        multiPartUploader.initializeRequest();
    }

    /**
     * Test valid initializeRequest method
     */
    @Test
    public void validInitializeRequest() {
        when(s3Client.initiateMultipartUpload(any(InitiateMultipartUploadRequest.class)))
                .thenReturn(initResult);
        multiPartUploader.initializeRequest();
        assertEquals(initResult, multiPartUploader.getInitResponse());
    }

    /**
     * Test failed getNextPartAsStream -
     * This scenario should not be possible but ...
     * Tests the condition where the currentPosition pointer is beyond the end
     * of the length of the string content.
     * A StringIndexOutOfBoundsException is expected to be handled by the caller
     */
    @Test(expected = StringIndexOutOfBoundsException.class)
    public void failedGetNextPartAsStream() throws IOException {
        String content = "content";
        long currentPosition = 100;
        long partSize = content.length();
        InputStream inputStream = Deencapsulation.invoke(multiPartUploader,
                "getNextPartAsStream",
                content, currentPosition, partSize);

        StringBuilder sb = new StringBuilder();
        byte[] buf = new byte[8192];
        for (; ; ) {
            int nread = inputStream.read(buf, 0, buf.length);
            if (nread <= 0) {
                break;
            }
            sb.append(new String(buf, 0, nread));
        }
        inputStream.close();
    }

    /**
     * Test valid getNextPartAsStream -
     */
    @Test
    public void validGetNextPartAsStream() throws IOException {
        String content = "content";
        long currentPosition = 0;
        long partSize = content.length();
        InputStream inputStream = Deencapsulation.invoke(multiPartUploader,
                "getNextPartAsStream",
                content, currentPosition, partSize);

        StringBuilder sb = new StringBuilder();
        byte[] buf = new byte[8192];
        for (; ; ) {
            int nread = inputStream.read(buf, 0, buf.length);
            if (nread <= 0) {
                break;
            }
            sb.append(new String(buf, 0, nread));
        }
        inputStream.close();
        assertTrue(content.equalsIgnoreCase(sb.toString()));
    }

    /**
     * Test valid getNextPartAsStream - part of long line
     */
    @Test
    public void validPartialGetNextPartAsStream() throws IOException {
        String content = "content ahfkahfdakh askdhakhda kashdkahdakshda kajhdkahdakshd";
        long currentPosition = 0;
        long partSize = 7;
        InputStream inputStream = Deencapsulation.invoke(multiPartUploader,
                "getNextPartAsStream",
                content, currentPosition, partSize);

        StringBuilder sb = new StringBuilder();
        byte[] buf = new byte[8192];
        for (; ; ) {
            int nread = inputStream.read(buf, 0, buf.length);
            if (nread <= 0) {
                break;
            }
            sb.append(new String(buf, 0, nread));
        }
        inputStream.close();
        assertTrue(content.substring(0, 7).equalsIgnoreCase(sb.toString()));
    }

    /**
     * Test uploadContent - null content
     */
    @Test(expected = IllegalArgumentException.class)
    public void nullContentForUploadContent()  {
        InputStream inputStream = Deencapsulation.invoke(multiPartUploader,
                "uploadContent",
                String.class);
    }

    /**
     * Test uploadContent - null initResponse
     */
    @Test(expected = ProcessingException.class)
    public void nullInitResponseForUploadContent()  {
        InputStream inputStream = Deencapsulation.invoke(multiPartUploader,
                "uploadContent",
                "a");
    }

    /**
     * Test failed uploadContent - S3 exception
     */
    @Test(expected = UnrecoverableAWSException.class)
    public void s3exceptionForUploadContent(@Mocked InitiateMultipartUploadResult result)  {

        AmazonS3 s3 = new MockUp<AmazonS3>() {
            @mockit.Mock
            public UploadPartResult uploadPart(UploadPartRequest request) {
                throw new AmazonServiceException(errorMessage);
            }
        }.getMockInstance();

        MultiPartUploader mpu = MultiPartUploader.create(s3, bucket, objectName);
        Deencapsulation.setField(mpu,
                "initResponse",
                result);

        Deencapsulation.invoke(mpu,
                "uploadContent",
                "some text");
    }

    /**
     * Test valid uploadContent
     */
    @Test
    public void validUploadContent(@Mocked PartETag partETag)  {

        String uploadId = "id";
        String contents = "this is a test";
        InitiateMultipartUploadResult initResult = new MockUp<InitiateMultipartUploadResult>() {
            @mockit.Mock
            public String getUploadId() {
                return uploadId;
            }
        }.getMockInstance();

        UploadPartResult updateResult = new MockUp<UploadPartResult>() {
            @mockit.Mock
            public PartETag getPartETag() {
                return partETag;
            }
        }.getMockInstance();

        AmazonS3 s3 = new MockUp<AmazonS3>() {
            @mockit.Mock
            public UploadPartResult uploadPart(UploadPartRequest request) {
                return updateResult;
            }
        }.getMockInstance();

        MultiPartUploader mpu = MultiPartUploader.create(s3, bucket, objectName);
        Deencapsulation.setField(mpu,
                "initResponse",
                initResult);

        Deencapsulation.invoke(mpu,
                "uploadContent",
                contents);

        long totalContentSize = Deencapsulation.getField(mpu,
                "totalContentSize");
        assertEquals(totalContentSize, contents.length());
    }

    /**
     * Test failed completeUpload - did not initialize upload
     */
    @Test
    public void nullInitResultForCompleteUpload()  {
        try {
            Deencapsulation.invoke(multiPartUploader,
                    "completeUpload");
        } catch (Exception e) {
            assertTrue(e.getMessage().contains("Must execute initializeRequest()"));
        }
    }

    /**
     * Test failed completeUpload - did not upload and parts
     */
    @Test()
    public void nullPartsListForCompleteUpload()  {
        Deencapsulation.setField(multiPartUploader,
                "initResponse",
                initResult);

        try {
            Deencapsulation.invoke(multiPartUploader,
                    "completeUpload");
        } catch (Exception e) {
            assertTrue(e.getMessage().contains("No parts were uploaded"));
        }
    }

    /**
     * Test failed completeUpload - S3 exception
     */
    @Test(expected = UnrecoverableAWSException.class)
    public void s3exceptionForCompleteUpload(@Mocked PartETag partETag)  {

        InitiateMultipartUploadResult initResult = new MockUp<InitiateMultipartUploadResult>() {
            @mockit.Mock
            public String getUploadId() {
                return "A";
            }
        }.getMockInstance();

        List<PartETag> partsList = new ArrayList<>();
        partsList.add(partETag);

        AmazonS3 s3 = new MockUp<AmazonS3>() {
            @mockit.Mock
            public CompleteMultipartUploadResult completeMultipartUpload(CompleteMultipartUploadRequest request) {
                throw new AmazonServiceException(errorMessage);
            }
        }.getMockInstance();

        MultiPartUploader mpu = MultiPartUploader.create(s3, bucket, objectName);
        Deencapsulation.setField(mpu,
                "initResponse",
                initResult);

        Deencapsulation.setField(mpu,
                "partETags",
                partsList);

        Deencapsulation.invoke(mpu,
                "completeUpload");
    }

    /**
     * Test valid completeUpload
     */
    @Test
    public void validCompleteUpload(@Mocked PartETag partETag)  {
        InitiateMultipartUploadResult initResult = new MockUp<InitiateMultipartUploadResult>() {
            @mockit.Mock
            public String getUploadId() {
                return "A";
            }
        }.getMockInstance();

        List<PartETag> partsList = new ArrayList<>();
        partsList.add(partETag);

        AmazonS3 s3 = new MockUp<AmazonS3>() {
            @mockit.Mock
            public CompleteMultipartUploadResult completeMultipartUpload(CompleteMultipartUploadRequest request) {
                return null;
            }
        }.getMockInstance();

        MultiPartUploader mpu = MultiPartUploader.create(s3, bucket, objectName);
        Deencapsulation.setField(mpu,
                "initResponse",
                initResult);

        Deencapsulation.setField(mpu,
                "partETags",
                partsList);

        Deencapsulation.invoke(mpu,
                "completeUpload");
    }

    /**
     * Test failed abortUpload - did not initialize upload
     */
    @Test
    public void nullInitResultForAbortUpload()  {
        try {
            Deencapsulation.invoke(multiPartUploader,
                    "completeUpload");
        } catch (Exception e) {
            assertTrue(e.getMessage().contains("Must execute initializeRequest()"));
        }
    }

    /**
     * Test failed abortUpload - S3 exception
     */
    @Test(expected = UnrecoverableAWSException.class)
    public void s3exceptionForAbortUpload()  {

        InitiateMultipartUploadResult initResult = new MockUp<InitiateMultipartUploadResult>() {
            @mockit.Mock
            public String getUploadId() {
                return "A";
            }
        }.getMockInstance();

        AmazonS3 s3 = new MockUp<AmazonS3>() {
            @mockit.Mock
            public void abortMultipartUpload(AbortMultipartUploadRequest request) {
                throw new AmazonServiceException(errorMessage);
            }
        }.getMockInstance();

        MultiPartUploader mpu = MultiPartUploader.create(s3, bucket, objectName);
        Deencapsulation.setField(mpu,
                "initResponse",
                initResult);

        Deencapsulation.invoke(mpu,
                "abortUpload");
    }

    /**
     * Test valid abortUpload
     */
    @Test
    public void validAbortUpload()  {
        InitiateMultipartUploadResult initResult = new MockUp<InitiateMultipartUploadResult>() {
            @mockit.Mock
            public String getUploadId() {
                return "A";
            }
        }.getMockInstance();

        AmazonS3 s3 = new MockUp<AmazonS3>() {
            @mockit.Mock
            public void abortMultipartUpload(AbortMultipartUploadRequest request) {
                return;
            }
        }.getMockInstance();

        MultiPartUploader mpu = MultiPartUploader.create(s3, bucket, objectName);
        Deencapsulation.setField(mpu,
                "initResponse",
                initResult);

        Deencapsulation.invoke(mpu,
                "abortUpload");
    }
}