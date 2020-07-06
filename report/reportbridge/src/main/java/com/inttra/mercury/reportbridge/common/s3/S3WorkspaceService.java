package com.inttra.mercury.reportbridge.common.s3;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.GetObjectRequest;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.util.IOUtils;
import com.google.inject.Inject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;

public class S3WorkspaceService {

    private final AmazonS3 s3Client;

    @Inject
    public S3WorkspaceService(AmazonS3 s3Client) {
        this.s3Client = s3Client;
    }

    public String getContent(String bucket, String fileName, Charset charset) {
        try {
            S3Object s3object = s3Client.getObject(new GetObjectRequest(bucket, fileName));
            return read(s3object.getObjectContent(), charset);
        }
        catch (IOException iex) {
            throw new IllegalArgumentException(String.format("File not found in s3, FileName: %s, S3Bucket: %s", fileName, bucket), iex);
        }
    }

    private String read(InputStream input, Charset charset) throws IOException {
        byte[] byteArray = IOUtils.toByteArray(input);
        return new String(byteArray, charset);
    }

}
