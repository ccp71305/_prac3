package com.inttra.mercury.bl.persistence;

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
import java.time.format.DateTimeFormatter;

@Singleton
@Slf4j
public class S3BucketManager {

    private final AmazonS3 amazonS3;
    private final String eblJsonS3BucketName;
    private final String EBL_DOCUMENTS_S3_BUCKET_PREFIX;
    private final String eblEtlS3BucketName;
    private final String EBL_ETL_S3_BUCKET_PREFIX;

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
    private static final String ARCHIVE_FILE_TYPE = "document";

    @Inject
    public S3BucketManager(AmazonS3 amazonS3,
                           @Named("eblJsonS3ArchiveBucket") String eblJsonS3BucketName,
                           @Named("eblEtlS3ArchiveBucket") String eblEtlS3BucketName) {
        this.amazonS3 = amazonS3;
        this.eblJsonS3BucketName = eblJsonS3BucketName;
        this.EBL_DOCUMENTS_S3_BUCKET_PREFIX = "s3://" + eblJsonS3BucketName + "/";
        this.eblEtlS3BucketName = eblEtlS3BucketName;
        this.EBL_ETL_S3_BUCKET_PREFIX = "s3://" + eblEtlS3BucketName + "/";
    }

    public String saveEblDocument(EblDocument eblDocument) {
        String s3Key = getS3Key(eblDocument);
        String documentEncoded = new String(eblDocument.getDocument());
        amazonS3.putObject(eblJsonS3BucketName, s3Key, documentEncoded);

        String fullUri = toS3FullURI(s3Key);
        log.info("Wrote s3 to uri: {}", fullUri);
        return fullUri;
    }

    public void saveEblJsonForEtlJob(EblDocument eblDocument) {
        OffsetDateTime actionDateTime = eblDocument.getActionDateTime();
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd/HH/");
        String s3Key = dateTimeFormatter.format(actionDateTime) + eblDocument.getHashKey() + ".json";
        // remove document before saving json for etl job
        eblDocument.setDocument(null);
        String jsonStr = JsonSupport.toJson(eblDocument);
        amazonS3.putObject(eblEtlS3BucketName, s3Key, jsonStr);
        log.info("Wrote s3 to uri: {}", EBL_ETL_S3_BUCKET_PREFIX + s3Key);
    }

    /**
     * EX: s3://json/bucketname/WAVE_BL/2023/5/20/8ca45ebc-c893-4577-ba8b-a57eb7a18a6b
     * UUID will be same as dynamodb hashkey
     */
    private String getS3Key(EblDocument eblDocument) {
        if (eblDocument.getHashKey() == null || eblDocument.getEblProviderCode() == null || eblDocument.getActionDateTime() == null) {
            throw new IllegalStateException("Required fields to generate s3key are empty");
        }
        String creationDateStr = DateTimeFormatter.ofPattern("yyyy-MM-dd").format(eblDocument.getAudit().getCreatedDateUtc());
        return ARCHIVE_FILE_TYPE
                + "/" + eblDocument.getEblProviderCode().name()
                + "/" + eblDocument.getDocumentOwnerCompanyId()
                + "/" + creationDateStr
                + "/" + eblDocument.getHashKey();
    }

    public byte[] getEblDocumentFromS3(String locationURI) throws IOException {
        log.info("Get s3 from uri: {}", locationURI);
        if (Strings.isNullOrEmpty(locationURI)) {
            throw new IllegalArgumentException("location uri can not be empty");
        }
        String s3Key = locationURI.replace(EBL_DOCUMENTS_S3_BUCKET_PREFIX, "");
        S3Object s3Object = amazonS3.getObject(eblJsonS3BucketName, s3Key);
        String jsonStr = read(s3Object.getObjectContent(), Charset.defaultCharset());
        if (s3Key.startsWith(ARCHIVE_FILE_TYPE)) {
            return jsonStr.getBytes();
        } else {
            EblDocument eblDocument = JsonSupport.fromJson(jsonStr, EblDocument.class);
            return eblDocument.getDocument();
        }
    }

    private String toS3FullURI(String s3Key) {
        if (s3Key == null) {
            return null;
        } else {
            return EBL_DOCUMENTS_S3_BUCKET_PREFIX + s3Key;
        }
    }

    private String read(InputStream input, Charset charset) throws IOException {
        byte[] byteArray = IOUtils.toByteArray(input);
        return new String(byteArray, charset);
    }
}
