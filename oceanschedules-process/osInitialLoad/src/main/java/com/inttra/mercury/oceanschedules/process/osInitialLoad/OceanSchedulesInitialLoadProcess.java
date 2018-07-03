package com.inttra.mercury.oceanschedules.process.osInitialLoad;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.osInitialLoad.config.OceanSchedulesInitialLoadConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.SparkConf;
import org.apache.spark.SparkContext;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;

import java.io.Serializable;

import static org.apache.spark.sql.functions.col;

@Slf4j
public class OceanSchedulesInitialLoadProcess implements Serializable {
    private SparkConf sparkConf;
    private OceanSchedulesInitialLoadConfig oceanSchedulesInitialLoadConfig;

    @Inject
    public OceanSchedulesInitialLoadProcess(OceanSchedulesInitialLoadConfig oceanSchedulesInitialLoadConfig) {
        this.oceanSchedulesInitialLoadConfig = oceanSchedulesInitialLoadConfig;

        sparkConf = new SparkConf().setAppName("OsInitialLoad").setMaster("yarn");
        sparkConf.set("spark.executor.instances", oceanSchedulesInitialLoadConfig.getSparkConfig().getExecutorInstances());
        sparkConf.set("spark.executor.cores", oceanSchedulesInitialLoadConfig.getSparkConfig().getExecutorCores());
        sparkConf.set("spark.executor.memory", oceanSchedulesInitialLoadConfig.getSparkConfig().getExecutorMemory());
        sparkConf.set("spark.driver.memory", oceanSchedulesInitialLoadConfig.getSparkConfig().getDriverMemory());
        sparkConf.set("spark.driver.maxResultSize", oceanSchedulesInitialLoadConfig.getSparkConfig().getDriverMaxResultSize());
        sparkConf.set("spark.sql.autoBroadcastJoinThreshold", oceanSchedulesInitialLoadConfig.getSparkConfig().getAutoBroadcastJoinThreshold());
        sparkConf.set("spark.dynamicAllocation.enabled", oceanSchedulesInitialLoadConfig.getSparkConfig().getDynamicAllocation());
        sparkConf.set("spark.network.timeout", oceanSchedulesInitialLoadConfig.getSparkConfig().getNetworkTimeout());
        sparkConf.set("spark.executor.heartbeatInterval", oceanSchedulesInitialLoadConfig.getSparkConfig().getHeartbeatInterval());
        sparkConf.set("yarn.nodemanager.resource.memory-mb", oceanSchedulesInitialLoadConfig.getSparkConfig().getYarnResourceMemory());
        sparkConf.set("yarn.nodemanager.resource.cpu-vcores", oceanSchedulesInitialLoadConfig.getSparkConfig().getYarnResourceCores());
        sparkConf.set("yarn.nodemanager.vmem-check-enabled", oceanSchedulesInitialLoadConfig.getSparkConfig().getYarnVmemCheck());
    }

    public void loadOsData() {


        JavaSparkContext jsc = JavaSparkContext.fromSparkContext(SparkContext.getOrCreate(sparkConf));
        SparkSession spark = SparkSession.builder().sparkContext(jsc.sc()).getOrCreate();
        log.info("Process Started");
    }
}
