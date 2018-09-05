package com.inttra.mercury.shipment.loader.config;

import lombok.Data;

import java.io.Serializable;

@Data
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
