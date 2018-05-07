package com.inttra.mercury.oceanschedules.process.loader.config;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class SparkConfig {
    private String debugMaxToStringFields;
    private String driverMaxResultSize;
    private String driverMemory;
    private String executorMemory;
    private String hadoopFsS3aAttemptsMaximum;
    private String hadoopFsS3aFastUpload;
    private String hadoopValidateOutputSpecs;
    private String kryoserializerBuffer;
    private String executorInstance;
    private String executorCores;
    private Integer outputPartitionCount;
}
