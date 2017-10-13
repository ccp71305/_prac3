package os_loader_review.config;

import lombok.Data;
import lombok.NonNull;

/**
 *
 */
@Data
public class S3Config {

    private String s3BucketPath;
    private String s3ObjectName;
    private String fileStashLocation;

}
