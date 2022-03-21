package com.inttra.mercury.oceanschedules.process.loader;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.inttra.mercury.oceanschedules.process.common.config.BaseAWSConfig;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.EventHandlerConfig;
import com.inttra.mercury.oceanschedules.process.loader.config.ElasticSearchConfig;
import com.inttra.mercury.oceanschedules.process.loader.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedules.process.loader.config.S3Config;
import com.inttra.mercury.oceanschedules.process.loader.config.SparkConfig;
import com.inttra.mercury.oceanschedules.process.loader.model.ElasticSearchOSRecord;
import com.inttra.mercury.oceanschedules.process.loader.model.ServicesTransshipmentPort;
import java.util.List;
import java.util.Map;

public class ModelHelper {

    public final static ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

    public static ServicesTransshipmentPort createServicesTransshipmentPort(String carrierId,
                                                                            String leg1Service,
                                                                            String leg2Service,
                                                                            String unLocCode) {
        ServicesTransshipmentPort servicesTransshipmentPort = new ServicesTransshipmentPort();
        servicesTransshipmentPort.setCarrierId(carrierId);
        servicesTransshipmentPort.setLeg1ServiceName(leg1Service);
        servicesTransshipmentPort.setLeg2ServiceName(leg2Service);
        servicesTransshipmentPort.setTransshipmentPortUncode(unLocCode);
        return servicesTransshipmentPort;
    }

    public static ElasticSearchOSRecord createElasticSearchOSRecord(String stringValue, List< Map<String, Object>> legs) {
        ElasticSearchOSRecord elasticSearchOSRecord = new ElasticSearchOSRecord();
        elasticSearchOSRecord.setSCHEDULE_ID(stringValue);
        elasticSearchOSRecord.setCARRIER_ID(stringValue);
        elasticSearchOSRecord.setCOMPANY_NAME(stringValue);
        elasticSearchOSRecord.setVESSEL_NAME(stringValue);
        elasticSearchOSRecord.setVOYAGE_NUMBER(stringValue);
        elasticSearchOSRecord.setLLOYDS_NUMBER(stringValue);
        elasticSearchOSRecord.setLOAD_PORT_ID(stringValue);
        elasticSearchOSRecord.setLOAD_PORT_DESCRIPTION(stringValue);
        elasticSearchOSRecord.setLOAD_PORT_UN_CODE(stringValue);
        elasticSearchOSRecord.setLOAD_DEPARTURE_DATE(stringValue);
        elasticSearchOSRecord.setDESTINATION_PORT_ID(stringValue);
        elasticSearchOSRecord.setDESTINATION_PORT_DESCRIPTION(stringValue);
        elasticSearchOSRecord.setDESTINATION_PORT_UN_CODE(stringValue);
        elasticSearchOSRecord.setDESTINATION_ARRIVAL_DATE(stringValue);
        elasticSearchOSRecord.setSERVICE_NAME(stringValue);
        elasticSearchOSRecord.setLEGS(legs);
        return elasticSearchOSRecord;
    }

    public static OceanSchedulesLoaderConfig createOceanSchedulesLoaderConfig() {
        OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig = new OceanSchedulesLoaderConfig();
        BaseAWSConfig awsConfig = new BaseAWSConfig();
        awsConfig.setComponentName("a");
        awsConfig.setExitOnEmptyQueue(true);
        awsConfig.setInQueueUrl("sqs");
        awsConfig.setSnsTopicArn("sns");
        awsConfig.setWaitTimeSeconds(1);
        awsConfig.setMaxNumberOfMessages(1);

        ElasticSearchConfig elasticSearchConfig = new ElasticSearchConfig();
        elasticSearchConfig.setEndpointUrl("url");
        elasticSearchConfig.setRegion("region");

        S3Config s3Config = new S3Config();
        s3Config.setS3ConfigBucket("bucket1");
        s3Config.setS3WorkspaceBucket("bucket2");
        s3Config.setS3StagingPath("path1");
        s3Config.setS3CurrentPath("path2");
        s3Config.setS3LoaderPath("path3");
        s3Config.setS3DeltaPath("path4");
        s3Config.setS3ServiceTranshipment("path5");
        s3Config.setS3LogPath("path6");

        SparkConfig sparkConfig = new SparkConfig();
        sparkConfig.setDebugMaxToStringFields("200");
        sparkConfig.setDriverMaxResultSize("1");
        sparkConfig.setDriverMemory("1");
        sparkConfig.setExecutorMemory("1");
        sparkConfig.setHadoopFsS3aAttemptsMaximum("1");
        sparkConfig.setHadoopFsS3aFastUpload("true");
        sparkConfig.setHadoopValidateOutputSpecs("true");
        sparkConfig.setKryoserializerBuffer("1");
        sparkConfig.setExecutorInstance("1");
        sparkConfig.setExecutorCores("1");
        sparkConfig.setOutputPartitionCount(1);
        sparkConfig.setLocalTempDir("path");

        EventHandlerConfig eventHandlerConfig = new EventHandlerConfig();
        eventHandlerConfig.setErrorQueueUrl("url");

        oceanSchedulesLoaderConfig.setAwsConfig(awsConfig);
        oceanSchedulesLoaderConfig.setEsConfig(elasticSearchConfig);
        oceanSchedulesLoaderConfig.setS3Config(s3Config);
        oceanSchedulesLoaderConfig.setSparkConfig(sparkConfig);
        oceanSchedulesLoaderConfig.setEventHandlerConfig(eventHandlerConfig);

        return oceanSchedulesLoaderConfig;
    }

}
