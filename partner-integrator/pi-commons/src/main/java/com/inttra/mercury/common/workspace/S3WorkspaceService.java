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
import com.amazonaws.util.IOUtils;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.common.messaging.RecoverableException;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.Map;
import java.util.stream.Collectors;

@Singleton
public class S3WorkspaceService implements WorkspaceService {

    private final AmazonS3 s3Client;

    @Inject
    public S3WorkspaceService(AmazonS3 s3Client) {
        this.s3Client = s3Client;
    }

    /**
     * Copy the file from one bucket to another
     *
     * @param sourceBucket
     * @param sourceFileName
     * @param targetBucket
     * @param targetFileName
     */
    @Override
    public void copyObject(String sourceBucket, String sourceFileName,
                           String targetBucket, String targetFileName) {
        try {
            s3Client.copyObject(sourceBucket, sourceFileName,
                    targetBucket,
                    targetFileName);
        } catch (SdkClientException ex) {
            throw new RecoverableException(ex);
        }
    }

    @Override
    public void copyObjectWithMetaDate(String sourceBucket, String sourceFileName,
                                       String targetBucket, String targetFileName,
                                       Map<String, String> metaDataMap) {
        try {
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setUserMetadata(metaDataMap);
            CopyObjectRequest request = new CopyObjectRequest(sourceBucket, sourceFileName,
                    targetBucket,
                    targetFileName)
                    .withNewObjectMetadata(metadata);
            s3Client.copyObject(request);
        } catch (SdkClientException ex) {
            throw new RecoverableException(ex);
        }
    }

    /**
     * Create a file in a bucket
     *
     * @param bucket
     * @param fileName
     * @param content
     */
    @Override
    public PutObjectResult putObject(String bucket, String fileName, String content) {
        try {
            return s3Client.putObject(bucket, fileName, content);
        } catch (SdkClientException ex) {
            throw new RecoverableException(ex);
        }
    }

    /**
     * Create a file in a bucket
     *
     * @param bucket
     * @param fileName
     * @param content
     */
    @Override
    public PutObjectResult putObject(String bucket, String fileName, byte[] content) {
        try {
            InputStream contentStream = new ByteArrayInputStream(content);
            ObjectMetadata objectMetadata = new ObjectMetadata();
            long contentLength = Long.valueOf(content.length);
            objectMetadata.setContentLength(contentLength);
            return s3Client.putObject(bucket, fileName, contentStream, objectMetadata);
        } catch (SdkClientException ex) {
            throw new RecoverableException(ex);
        }
    }

    @Override
    public PutObjectResult putObjectWithMetaData(String bucket, String fileName, byte[] content, Map<String, String> metaDataMap) {
        try {
            InputStream contentStream = new ByteArrayInputStream(content);
            ObjectMetadata objectMetadata = new ObjectMetadata();
            long contentLength = Long.valueOf(content.length);
            objectMetadata.setContentLength(contentLength);
            objectMetadata.setUserMetadata(metaDataMap);
            return s3Client.putObject(bucket, fileName, contentStream, objectMetadata);
        } catch (SdkClientException ex) {
            throw new RecoverableException(ex);
        }
    }

    /**
     * Get content of the file in a bucket
     *
     * @param bucket
     * @param fileName
     * @return
     * @throws Exception
     */
    @Override
    public String getContent(String bucket, String fileName) {
        try {
            S3Object s3object = s3Client.getObject(new GetObjectRequest(bucket, fileName));
            return read(s3object.getObjectContent());
        } catch (SdkClientException | UnableToReadS3Object ex) {
            throw new RecoverableException(ex);
        }
    }

    /**
     * Get content of the file in a bucket
     *
     * @param bucket
     * @param fileName
     * @param charset
     * @return
     * @throws Exception
     */
    @Override
    public String getContent(String bucket, String fileName, Charset charset) {
        try {
            S3Object s3object = s3Client.getObject(new GetObjectRequest(bucket, fileName));
            return read(s3object.getObjectContent(), charset);
        } catch (SdkClientException | UnableToReadS3Object ex) {
            throw new RecoverableException(ex);
        }
    }

    @Override
    public S3ObjectWrapper getS3ObjectWrapper(String bucket, String fileName) {
        try {
            S3Object s3object = s3Client.getObject(new GetObjectRequest(bucket, fileName));
            return new S3ObjectWrapper(read(s3object.getObjectContent()), s3object.getObjectMetadata().getUserMetadata());
        } catch (SdkClientException | UnableToReadS3Object ex) {
            throw new RecoverableException(ex);
        }
    }

    @Override
    public InputStream getS3InputStream(String bucket, String fileName) {
        try {
            S3Object s3object = s3Client.getObject(new GetObjectRequest(bucket, fileName));
            return s3object.getObjectContent();
        } catch (SdkClientException | UnableToReadS3Object ex) {
            throw new RecoverableException(ex);
        }
    }

    @Override
    public Map<String, String> getMetaData(String bucket, String fileName) {
        try {
            ObjectMetadata s3object = s3Client.getObjectMetadata(new GetObjectMetadataRequest(bucket, fileName));
            return s3object.getUserMetadata();
        } catch (SdkClientException | UnableToReadS3Object ex) {
            throw new RecoverableException(ex);
        }
    }

    @Override
    public void copyS3FileToFileSystem(String bucket, String s3Key, String fileName) {
        S3Object o = s3Client.getObject(bucket, s3Key);
        try (
                final S3ObjectInputStream s3is = o.getObjectContent();
                final FileOutputStream fos = new FileOutputStream(new File(fileName));
        ) {
            byte[] read_buf = new byte[1024];
            int read_len = 0;
            while ((read_len = s3is.read(read_buf)) > 0) {
                try {
                    fos.write(read_buf, 0, read_len);
                } catch (SdkClientException | IOException ex) {
                    throw new RecoverableException(ex);
                }
            }
        } catch (SdkClientException | IOException ex) {
            throw new RecoverableException(ex);
        }
    }

    private String read(InputStream input) {
        try (BufferedReader buffer = new BufferedReader(new InputStreamReader(input))) {
            return buffer.lines().collect(Collectors.joining("\n"));
        } catch (IOException e) {
            throw new UnableToReadS3Object("Unable to read S3 object due to unexpected I/O error", e);
        }
    }

    private String read(InputStream input, Charset charset) {
        try {
            byte[] byteArray = IOUtils.toByteArray(input);
            return new String(byteArray, charset);
        } catch (IOException e) {
            throw new UnableToReadS3Object("Unable to read S3 object due to unexpected I/O error", e);
        }
    }
}