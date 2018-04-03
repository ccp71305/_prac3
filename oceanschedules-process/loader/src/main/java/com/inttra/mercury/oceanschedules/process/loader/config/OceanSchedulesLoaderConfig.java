package com.inttra.mercury.oceanschedules.process.loader.config;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class OceanSchedulesLoaderConfig {
    private String esNode;
    private String esPort;
    private String esResource;
    private String esIndexAlias;
    private String esIndexBaseName;
    private Boolean esRequiresAuthorization;

    private String s3WorkspaceBucket;
    private String s3StagingPath;
    private String s3CurrentPath;
    private String s3PreviousPath;
    private String s3ConfigBucket;
    private String s3ServiceTranshipment;

}
