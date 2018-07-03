package com.inttra.mercury.oceanschedules.process.osInitialLoad.config;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class SparkConfig implements Serializable {
    private String executorInstances;
    private String executorCores;
    private String executorMemory;
    private String driverMemory;
    private String driverMaxResultSize;
    private String autoBroadcastJoinThreshold;
    private String dynamicAllocation;
    private String networkTimeout;
    private String heartbeatInterval;
    private String yarnResourceMemory;
    private String yarnResourceCores;
    private String yarnVmemCheck;
}

