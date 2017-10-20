package com.inttra.mercury.oceanschedulesloader.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * This class defines attributes used for S3 buckets, S3 objects
 * and the locations to store them as files
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class S3Config {
    private String s3BucketPath;
    private String s3OSCarrierDataObjectName;
    private String osCarrierDataFileStashLocation;
    private String s3ServiceTranshipmentObjectName;
    private String serviceTranshipmentFileStashLocation;
    private String s3CarrierExcludeObjectName;
    private String carrierExcludeFileStashLocation;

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
                osCarrierDataFileStashLocation == null ||
                osCarrierDataFileStashLocation.trim().isEmpty() ||
                s3ServiceTranshipmentObjectName == null ||
                s3ServiceTranshipmentObjectName.trim().isEmpty() ||
                serviceTranshipmentFileStashLocation == null ||
                serviceTranshipmentFileStashLocation.trim().isEmpty() ||
                s3CarrierExcludeObjectName == null ||
                s3CarrierExcludeObjectName.trim().isEmpty() ||
                carrierExcludeFileStashLocation == null ||
                carrierExcludeFileStashLocation.trim().isEmpty();
    }
}
