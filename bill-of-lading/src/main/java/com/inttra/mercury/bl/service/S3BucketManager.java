package com.inttra.mercury.bl.service;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.util.IOUtils;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.bl.model.EblDocument;
import com.inttra.mercury.util.JsonSupport;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.time.OffsetDateTime;
import java.util.UUID;

@Singleton
@Slf4j
public class S3BucketManager {

    private final AmazonS3 amazonS3;
    private final String s3ArchiveBucket;
    private final String S3_ARCHIVE_PREFIX;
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
        this.S3_ARCHIVE_PREFIX = "s3://" + s3ArchiveBucket + "/";
    }

    public String saveEblDocumentIntoS3(EblDocument eblDocument) {
        if (eblDocument.getHashKey() == null || eblDocument.getEblProviderCode() == null || eblDocument.getActionDateTime() == null) {
            throw new IllegalArgumentException("fields is required");
        }
        String s3Key = getS3Key(eblDocument);
        String fullUri = toS3FullURI(s3Key);
        String jsonStr = JsonSupport.toJson(eblDocument);
        amazonS3.putObject(s3ArchiveBucket, s3Key, jsonStr);
        log.info("Wrote s3 to uri: {}", fullUri);
        return fullUri;
    }

    private String getS3Key(EblDocument eblDocument) {
        OffsetDateTime actionDateTime = eblDocument.getActionDateTime();
        return FILE_PATH + "/" + eblDocument.getEblProviderCode().name()
                + "/" + eblDocument.getDocumentOwnerCompanyId()
                + "/" + actionDateTime.getYear() + "/" + actionDateTime.getMonth().getValue() + "/" + actionDateTime.getDayOfMonth() + "/" + actionDateTime.getHour()
                + "/" + eblDocument.getHashKey();
    }

    public byte[] getEblDocumentFromS3(String locationURI) throws IOException {
        log.info("Get s3 from uri: {}", locationURI);
        if (Strings.isNullOrEmpty(locationURI)) {
            throw new IllegalArgumentException("location uri can not be empty");
        }
        String s3Key = locationURI.replace(S3_ARCHIVE_PREFIX, "");
        S3Object s3Object = amazonS3.getObject(s3ArchiveBucket, s3Key);
        String jsonStr = read(s3Object.getObjectContent(), Charset.defaultCharset());
        EblDocument eblDocument  = JsonSupport.fromJson(jsonStr, EblDocument.class);
        return eblDocument.getDocument();
    }

    private String toS3FullURI(String s3Key) {
        if (s3Key == null) {
            return null;
        } else {
            return S3_ARCHIVE_PREFIX + s3Key;
        }
    }

    private String read(InputStream input, Charset charset) throws IOException {
        byte[] byteArray = IOUtils.toByteArray(input);
        return new String(byteArray, charset);
    }
}
