package com.inttra.mercury.oceanschedules.process.staging.config;

import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Setter
@Getter
public class S3Config {

    @NotNull
    @Size(min = 1)
    private String s3WorkspaceBucket;

    @NotNull
    @Size(min = 1)
    private String s3StagingPath;

    @NotNull
    @Size(min = 1)
    private String s3CurrentPath;

    @NotNull
    @Size(min = 1)
    private String s3StagingTempPath;

    @NotNull
    @Size(min = 1)
    private String s3StagingArchivePath;

    @NotNull
    @Size(min = 1)
    private String s3DeltaPath;

    @NotNull
    @Size(min = 1)
    private String s3ConfigBucket;

    @NotNull
    @Size(min = 1)
    private String s3ServiceTranshipment;

    @NotNull
    @Size(min = 1)
    private String s3LogPath;

}
