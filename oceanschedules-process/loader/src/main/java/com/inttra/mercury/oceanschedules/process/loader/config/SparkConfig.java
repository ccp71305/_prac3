package com.inttra.mercury.oceanschedules.process.loader.config;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Setter
@Getter
public class SparkConfig {
    @NotNull
    @Size(min = 1)
    private String debugMaxToStringFields;

    @NotNull
    @Size(min = 1)
    private String driverMaxResultSize;

    @NotNull
    @Size(min = 1)
    private String driverMemory;

    @NotNull
    @Size(min = 1)
    private String executorMemory;

    @NotNull
    @Size(min = 1)
    private String hadoopFsS3aAttemptsMaximum;

    @NotNull
    @Size(min = 1)
    private String hadoopFsS3aFastUpload;

    @NotNull
    @Size(min = 1)
    private String hadoopValidateOutputSpecs;

    @NotNull
    @Size(min = 1)
    private String kryoserializerBuffer;

    @NotNull
    @Size(min = 1)
    private String executorInstance;

    @NotNull
    @Size(min = 1)
    private String executorCores;

    @NotNull
    @Min(1)
    private Integer outputPartitionCount;

    @NotNull
    @Size(min = 1)
    private String localTempDir;
}
