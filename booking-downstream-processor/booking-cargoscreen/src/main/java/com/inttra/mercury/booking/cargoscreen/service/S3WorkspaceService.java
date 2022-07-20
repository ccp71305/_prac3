package com.inttra.mercury.booking.cargoscreen.service;

import com.amazonaws.AmazonServiceException;
import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.util.IOUtils;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

@Slf4j
@Singleton
public class S3WorkspaceService {

    private final AmazonS3 s3Client;

    @Inject
    public S3WorkspaceService(AmazonS3 s3Client) {
        this.s3Client = s3Client;
    }

    /**
     * Create a file in a bucket
     *
     * @param bucket - The name of the bucket to place the new object in.
     * @param fileName - The name (key) of the object to create.
     * @param content - String content to be stored in object
     * @throws AmazonServiceException - Service could not handle valid request
     * @throws SdkClientException - All other errors with request or service
     */
    public PutObjectResult putObject(String bucket, String fileName, String content) throws AmazonServiceException, SdkClientException {
        return s3Client.putObject(bucket, fileName, content);
    }

    /**
     * Get content of the file in a bucket, using ISO_8859_1 charset
     *
     * @param bucket - The name of the bucket to place the new object in.
     * @param fileName - The name (key) of the object to retrieve
     * @return String - Content of object using ISO_8859_1 charset
     * @throws AmazonServiceException - Service could not handle valid request
     * @throws SdkClientException - All other errors with request or service
     * @throws IOException - IO error while retrieving contents of S3 object
     */
    public String getEncodedContent(String bucket, String fileName) throws AmazonServiceException, SdkClientException, IOException {
        return getContent(bucket, fileName, StandardCharsets.ISO_8859_1);
    }

    /**
     * Get content of the file in a bucket, using given charset
     *
     * @param bucket - The name of the bucket to place the new object in.
     * @param fileName - The name (key) of the object to retrieve
     * @return String - Content of S3 object in charset format
     * @throws AmazonServiceException - Service could not handle valid request
     * @throws SdkClientException - All other errors with request or service
     * @throws IOException - IO error while retrieving contents of S3 object
     */
    public String getContent(String bucket, String fileName, Charset charset) throws IOException {
        S3Object s3object = s3Client.getObject(new GetObjectRequest(bucket, fileName));
        return read(s3object.getObjectContent(), charset);
    }

    private String read(InputStream input, Charset charset) throws IOException {
        byte[] byteArray = IOUtils.toByteArray(input);
        return new String(byteArray, charset);
    }

}
