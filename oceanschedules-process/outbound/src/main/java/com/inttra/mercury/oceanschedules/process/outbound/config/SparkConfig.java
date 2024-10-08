package com.inttra.mercury.oceanschedules.process.outbound.config;

import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;

@Getter
@Setter
public class SparkConfig implements Serializable {
    private String executorInstances;
    private String executorCores;

    private String dynamicAllocation;

    private String tempDir;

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

    private String outputPartitionCount;
}

