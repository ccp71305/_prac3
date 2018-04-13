package com.inttra.mercury.oceanschedules.process.loader.config;

import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.NotEmpty;

@Setter
@Getter
public class S3Config {

    @NotEmpty
    private String s3WorkspaceBucket;
    @NotEmpty
    private String s3StagingPath;
    @NotEmpty
    private String s3CurrentPath;
    @NotEmpty
    private String s3DeltaPath;
    @NotEmpty
    private String s3ConfigBucket;
    @NotEmpty
    private String s3ServiceTranshipment;

}
