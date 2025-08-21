package com.inttra.mercury.txtracking.report;

import com.amazonaws.util.IOUtils;
import com.google.inject.Inject;
import com.inttra.mercury.cloudsdk.storage.api.StorageClient;
import com.inttra.mercury.cloudsdk.storage.api.StorageObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;

public class S3QueryService {

    private final StorageClient s3Client;
    

    @Inject
    public S3QueryService(StorageClient s3Client) {
        this.s3Client = s3Client;
    }

    public String getQuery(String bucket, String reportName) {
        StorageObject obj = s3Client.getObject(bucket, reportName);
        return read(obj.getContent(), Charset.defaultCharset());
    }

    public String getHeadings(String bucket, String reportName) {
        StorageObject obj = s3Client.getObject(bucket, reportName);
        return read(obj.getContent(), Charset.defaultCharset());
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
