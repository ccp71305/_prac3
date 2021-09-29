package com.inttra.mercury.txtracking.report;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.util.IOUtils;
import com.google.inject.Inject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;

public class S3QueryService {

    private final AmazonS3 s3Client;

    @Inject
    public S3QueryService(AmazonS3 s3Client) {
        this.s3Client = s3Client;
    }

    public String getQuery(String bucket, String reportName) {
        S3Object obj = s3Client.getObject(bucket, reportName);
        return read(obj.getObjectContent(), Charset.defaultCharset());
    }

    public String getHeadings(String bucket, String reportName) {
        S3Object obj = s3Client.getObject(bucket, reportName);
        return read(obj.getObjectContent(), Charset.defaultCharset());
    }

    private String read(InputStream input, Charset charset) {
        try {
            byte[] byteArray = IOUtils.toByteArray(input);
            return new String(byteArray, charset);
        } catch (IOException e) {
            throw new RuntimeException("Unable to read S3 object due to unexpected I/O error", e);
        }
    }

    public void writeReport(String bucket, String reportName, String content) {
        s3Client.putObject(bucket, reportName, content);
    }
}
