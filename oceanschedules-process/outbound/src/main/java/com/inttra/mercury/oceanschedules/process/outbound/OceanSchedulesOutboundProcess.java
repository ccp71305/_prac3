package com.inttra.mercury.oceanschedules.process.outbound;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.GeographyService;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.SparkConf;
import org.apache.spark.SparkContext;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.sql.SparkSession;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class OceanSchedulesOutboundProcess implements Serializable {
    private SparkConf sparkConf;
    private OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration;
    private NetworkParticipantServiceImpl networkParticipantServiceImpl;
    private S3WorkspaceService s3WorkspaceService;
    private final static Map<String, NetworkParticipant> networkParticipantByCarrierId = new HashMap<>();
    private final static String CARRIER_VO = "Carrier_VO";
    private final static String CARRIER_ID = "carrierId";
    private final static String SCAC_CODE = "scacCode";
    private final static String S3Prefix = "s3://";
    private final static String FILE_DELIMITER = ";";

    @Inject
    public OceanSchedulesOutboundProcess(OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration,
                                            NetworkParticipantServiceImpl networkParticipantServiceImpl,
                                            S3WorkspaceService s3WorkspaceService) {
        this.oceanSchedulesOutboundProcessorConfiguration = oceanSchedulesOutboundProcessorConfiguration;
        this.networkParticipantServiceImpl = networkParticipantServiceImpl;
        this.s3WorkspaceService = s3WorkspaceService;

        sparkConf = new SparkConf().setAppName("OsOutboundProcess").setMaster("yarn");
        sparkConf.set("spark.executor.instances", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getExecutorInstances());
        sparkConf.set("spark.executor.cores", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getExecutorCores());
        sparkConf.set("spark.executor.memory", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getExecutorMemory());
        sparkConf.set("spark.driver.memory", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getDriverMemory());
        sparkConf.set("spark.driver.maxResultSize", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getDriverMaxResultSize());
        sparkConf.set("spark.dynamicAllocation.enabled", oceanSchedulesOutboundProcessorConfiguration.getSparkConfig().getDynamicAllocation());

    }
    public void loadOsData(String scac){
        String fileName = oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3Bucket() + "/" + oceanSchedulesOutboundProcessorConfiguration.getS3Config().getS3File();
        JavaSparkContext jsc = JavaSparkContext.fromSparkContext(SparkContext.getOrCreate(sparkConf));
        SparkSession spark = SparkSession.builder().sparkContext(jsc.sc()).getOrCreate();
        log.info("Process Started");
    }
}
