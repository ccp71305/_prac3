package com.inttra.mercury.bl.service;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.util.IOUtils;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.UUID;

@Singleton
@Slf4j
public class S3BucketManager {

    private final AmazonS3 amazonS3;
    private final String s3ArchiveBucket;
    private static final String FILE_PATH = "file";

    /**
     * TODO: ETL job
     * lambda will listen to below jobs that trigger from PUT object.
     * Check if possible to trigger on etl subfolder only.
     *
     * arn:aws:sns:us-east-1:642960533737:inttra2_qa_sns_ebldocuments
     * arn:aws:sns:us-east-1:642960533737:inttra2_cv_sns_ebldocuments
     * arn:aws:sns:us-east-1:642960533737:inttra2_pr_sns_ebldocuments
     *
     * https://sqs.us-east-1.amazonaws.com/642960533737/inttra2_qa_sqs_ebldocuments
     * https://sqs.us-east-1.amazonaws.com/642960533737/inttra2_cv_sqs_ebldocuments
     * https://sqs.us-east-1.amazonaws.com/642960533737/inttra2_pr_sqs_ebldocuments
     */
    private static final String ETL_PATH = "etl";

    @Inject
    public S3BucketManager(AmazonS3 amazonS3, @Named("s3ArchiveBucket") String s3ArchiveBucket) {
        this.amazonS3 = amazonS3;
        this.s3ArchiveBucket = s3ArchiveBucket;
    }

    public String saveEblDocumentIntoS3(EblDocument eblDocument) {
        String uuid = UUID.randomUUID().toString();
        String s3Key = FILE_PATH + "/" + eblDocument.getEblProviderCode().name() + "/" + eblDocument.getDocumentOwnerCompanyId() + "/" + uuid;
        String jsonStr = JsonSupport.toJson(eblDocument);
        amazonS3.putObject(s3ArchiveBucket, s3Key, jsonStr);
        log.info("Wrote s3 to location: {}/{}", s3ArchiveBucket, s3Key);
        return s3Key;
    }

    public byte[] getEblDocumentFromS3(String s3Key) throws IOException {
        log.info("Get s3 from location: {}/{}", s3ArchiveBucket, s3Key);
        S3Object s3Object = amazonS3.getObject(s3ArchiveBucket, s3Key);
        String jsonStr = read(s3Object.getObjectContent(), Charset.defaultCharset());
        EblDocument eblDocument  = JsonSupport.fromJson(jsonStr, EblDocument.class);
        return eblDocument.getDocument();
    }

    public String toS3FullURI(String s3Key) {
        if (s3Key == null) {
            return null;
        } else {
            return "s3://" + s3ArchiveBucket + "/" + s3Key;
        }
    }

    private String read(InputStream input, Charset charset) throws IOException {
        byte[] byteArray = IOUtils.toByteArray(input);
        return new String(byteArray, charset);
    }
}
