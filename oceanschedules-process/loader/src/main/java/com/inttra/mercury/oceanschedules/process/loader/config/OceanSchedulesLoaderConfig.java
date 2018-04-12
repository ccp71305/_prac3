package com.inttra.mercury.oceanschedules.process.loader.config;

import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.NotEmpty;


@Setter
@Getter
public class OceanSchedulesLoaderConfig extends ApplicationConfiguration {
    @NotEmpty
    private String esNode;
    @NotEmpty
    private String esPort;
    @NotEmpty
    private String esResource;
    @NotEmpty
    private String esIndexAlias;
    @NotEmpty
    private String esIndexBaseName;
    @NotEmpty
    private Boolean esRequiresAuthorization;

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

    @NotEmpty
    private String inQueueUrl;
    private int waitTimeSeconds;
    private int maxNumberOfMessages;
}
