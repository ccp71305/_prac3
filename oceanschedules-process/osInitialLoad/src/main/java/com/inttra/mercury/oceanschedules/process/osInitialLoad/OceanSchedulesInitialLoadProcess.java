package com.inttra.mercury.oceanschedules.process.osInitialLoad;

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

        /*Spark Code*/
        Dataset<Row> udlBookingDataFrame = spark.read().option("delimiter", "|").csv();
        Dataset<Row> truncatedUdlBookingDataFrame = udlBookingDataFrame.select(col("_c0"), col("_c1"), col("_c11"),
                col("_c13"), col("_c18"), col("_c27"),
                col("_c33"), col("_c41"), col("_c52"),
                col("_c59"), col("_c60"), col("_c67"),
                col("_c131"));
        Dataset<Row> finalUdlBookingDataFrame = truncatedUdlBookingDataFrame.toDF("udl_booking_id", "original_booking_id", "version_date",
                "source_created_date", "status_desc", "booking_type",
                "carrier_reference", "move_type_desc", "plor_geo",
                "plor_etd", "plod_geo", "plod_eta",
                "carrier_company_id");

        finalUdlBookingDataFrame.persist();
        finalUdlBookingDataFrame.createOrReplaceTempView("udl_booking");
        finalUdlBookingDataFrame.show(1);
    }
}
