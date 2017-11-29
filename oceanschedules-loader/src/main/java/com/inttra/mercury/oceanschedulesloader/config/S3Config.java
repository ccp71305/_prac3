package com.inttra.mercury.oceanschedulesloader.config;

import lombok.Data;

import java.io.Serializable;

/**
 * This class defines attributes used for S3 buckets, S3 objects
 * and the locations to store them as files
 */
@Data
public class S3Config implements Serializable {
    private String s3BucketPath;
    private String s3OSCarrierDataObjectName;
    private String fileStashLocation;
    private String s3ConfigBucketPath;
    private String s3ServiceTranshipmentObjectName;
    private String s3CarrierExcludeObjectName;
    private String s3TranshipmentObjectName;

    /**
     * Check that each field is not null and has a non-empty value
     * @return True = one or more fields are missing a value or null
     * False = all fields are valid
     */
    public  boolean isInvalid() {
        return s3BucketPath == null ||
                s3BucketPath.trim().isEmpty() ||
                s3OSCarrierDataObjectName == null ||
                s3OSCarrierDataObjectName.trim().isEmpty() ||
                fileStashLocation == null ||
                fileStashLocation.trim().isEmpty() ||
                s3ConfigBucketPath == null ||
                s3ConfigBucketPath.trim().isEmpty() ||
                s3ServiceTranshipmentObjectName == null ||
                s3ServiceTranshipmentObjectName.trim().isEmpty() ||
                s3CarrierExcludeObjectName == null ||
                s3CarrierExcludeObjectName.trim().isEmpty() ||
                s3TranshipmentObjectName == null ||
                s3TranshipmentObjectName.trim().isEmpty();
    }
}
