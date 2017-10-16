package os_loader_review.config;

import lombok.Data;

/**
 * This class defines S3 buckets and objects
 * and the locations to store them as files
 */
@Data
public class S3Config {
    private String s3BucketPath;
    private String s3OSCarrierDataObjectName;
    private String osCarrierDataFileStashLocation;
    private String s3ServiceTranshipmentObjectName;
    private String serviceTranshipmentFileStashLocation;
}
