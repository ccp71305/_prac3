package com.inttra.mercury.oceanschedules.process.staging.tasks;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.common.spark.SparkConfigDefaultValues;
import com.inttra.mercury.oceanschedules.process.common.spark.SparkConfigKeys;
import com.inttra.mercury.oceanschedules.process.staging.config.OceanSchedulesLoaderConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Encoders;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.types.StructType;
import org.apache.spark.storage.StorageLevel;

import java.util.Collections;
import java.util.List;

@Slf4j
public class DeltaProcessor {
    private static final String S3A_PREFIX = "s3a://";
    private static final String SPARK_APP_NAME = "osDeltaProcessor";
    private static final StructType SPARK_PORT_PAIR_STRUCT = Encoders.bean(SparkPortPairSchedule.class).schema();
    private static final StorageLevel STORAGE_LEVEL = StorageLevel.MEMORY_AND_DISK_SER();

    private static final String PREVIOUS_VIEW = "previousPortPair";
    private static final String CURRENT_VIEW = "currentPortPair";

    private final OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;
    private final S3WorkspaceService s3WorkspaceService;

    @Inject
    public DeltaProcessor(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig,
                         S3WorkspaceService s3WorkspaceService) {
        this.oceanSchedulesLoaderConfig = oceanSchedulesLoaderConfig;
        this.s3WorkspaceService = s3WorkspaceService;
    }

    /**
     * Compare previously generated port-pairs to most recent port-pairs
     * and save result in most recent delta files
     *
     * @param scac - Scac code of the carrier to be processed
     * @throws Exception - Exception is thrown on error
     */
    public void process(String scac, String processDate) {
        try {
            if (Strings.isNullOrEmpty(scac)) {
                throw new IllegalArgumentException("SCAC code cannot be null or empty");
            }
            log.info("OS Delta - Started");
            String s3WorkspaceBucket = oceanSchedulesLoaderConfig.getS3Config().getS3WorkspaceBucket();

            String currentFolder = oceanSchedulesLoaderConfig.getS3Config().getS3CurrentPath();
            List<String> carrierCurrentFolders = getLastTwoPreviouslyProcessedPortPairFolders(s3WorkspaceBucket, currentFolder, scac);
            if (carrierCurrentFolders == null || carrierCurrentFolders.size() < 2) {
                log.info("OS Delta - Completed Successfully (not enough folders to process)");
                return;
            }
            if (Strings.isNullOrEmpty(carrierCurrentFolders.get(0)) ||
                    Strings.isNullOrEmpty(carrierCurrentFolders.get(1))) {
                throw new IllegalArgumentException("Current folder names cannot be null");
            }

            String deltaFolder = oceanSchedulesLoaderConfig.getS3Config().getS3DeltaPath();
            String carrierDeltaFolder = concatenateByS3PathDelimiter(deltaFolder, scac);
            compareCurrent(s3WorkspaceBucket, carrierCurrentFolders, deltaFolder, scac, processDate);

            log.info("OS Delta - Completed Successfully");
        } catch (Exception e) {
            log.error("OS Delta - Failed");
            throw e;
        }
    }

    private String concatenateByS3PathDelimiter(String folder, String filename) {
        String path = folder;
        if (!path.endsWith(S3WorkspaceService.S3_PATH_DELIMITER)) {
            path += S3WorkspaceService.S3_PATH_DELIMITER;
        }
        path += filename;
        return path;
    }

    private List<String> getLastTwoPreviouslyProcessedPortPairFolders(String bucket, String currentFolder, String scac) {
        String carrierCurrentFolder = concatenateByS3PathDelimiter(currentFolder, scac);
        List<String> subFolders = s3WorkspaceService.listSubFolders(bucket, carrierCurrentFolder);
        if (subFolders == null || subFolders.size() < 2) {
            String s3Location = S3A_PREFIX + concatenateByS3PathDelimiter(bucket, carrierCurrentFolder);
            log.warn("Could not find last 2 previously processed folders in S3 Path {}", s3Location);
            return null;
        }
        Collections.sort(subFolders);
        int size = subFolders.size();
        return subFolders.subList(size - 2, size);
    }

    // Create Spark Session Configuration
    private SparkConf createSparkConf(String scac) {
        String appName = SPARK_APP_NAME + "_" + scac;
        SparkConf conf = new SparkConf()
                .setAppName(appName)
                .setMaster(SparkConfigDefaultValues.SPARK_MASTER.getDefaultValue());

        conf.set(SparkConfigKeys.SPARK_DRIVER_MAXRESULTSIZE.getKey(), oceanSchedulesLoaderConfig.getSparkConfig().getDriverMaxResultSize());
        conf.set(SparkConfigKeys.SPARK_DRIVER_MEMORY.getKey(), oceanSchedulesLoaderConfig.getSparkConfig().getDriverMemory());
        conf.set(SparkConfigKeys.SPARK_EXECUTOR_MEMORY.getKey(), oceanSchedulesLoaderConfig.getSparkConfig().getExecutorMemory());
        conf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_ATTEMPTS_MAXIMUM.getKey(), oceanSchedulesLoaderConfig.getSparkConfig().getHadoopFsS3aAttemptsMaximum());
        conf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_FAST_UPLOAD.getKey(), oceanSchedulesLoaderConfig.getSparkConfig().getHadoopFsS3aFastUpload());
        conf.set(SparkConfigKeys.SPARK_HADOOP_VALIDATEOUTPUTSPECS.getKey(), oceanSchedulesLoaderConfig.getSparkConfig().getHadoopValidateOutputSpecs());
        conf.set(SparkConfigKeys.SPARK_KRYOSERIALIZER_BUFFER.getKey(), oceanSchedulesLoaderConfig.getSparkConfig().getKryoserializerBuffer());
        conf.set(SparkConfigKeys.SPARK_EXECUTOR_INSTANCE.getKey(), oceanSchedulesLoaderConfig.getSparkConfig().getExecutorInstance());
        conf.set(SparkConfigKeys.SPARK_EXECUTOR_CORES.getKey(), oceanSchedulesLoaderConfig.getSparkConfig().getExecutorCores());
        if (!Strings.isNullOrEmpty(oceanSchedulesLoaderConfig.getSparkConfig().getTempDir())) {
            conf.set(SparkConfigKeys.SPARK_LOCAL_TEMP.getKey(), oceanSchedulesLoaderConfig.getSparkConfig().getTempDir());
        }

        // Non yaml configurable
        conf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_CONNECTION_MAX.getKey(), SparkConfigDefaultValues.SPARK_HADOOP_FS_S3A_CONNECTION_MAX.getDefaultValue());
        conf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_AWS_CREDENTIALS_PROVIDER.getKey(), SparkConfigDefaultValues.SPARK_HADOOP_FS_S3A_AWS_CREDENTIALS_PROVIDER.
                getDefaultValue());
        conf.set(SparkConfigKeys.SPARK_SERIALIZER.getKey(), SparkConfigDefaultValues.SPARK_SERIALIZER.getDefaultValue());
        conf.registerKryoClasses(new Class[]{PortPairSchedule.class});
        return conf;
    }


    // Using Spark naming convention for S3 Path
    private String createSparkPath(String sourceBucket, String carrierSourceFolder) {
        String path = S3A_PREFIX + concatenateByS3PathDelimiter(sourceBucket, carrierSourceFolder);
        return concatenateByS3PathDelimiter(path, "*") + S3WorkspaceService.S3_PATH_DELIMITER;
    }

    // Get port pairs from S3 folder
    private Dataset<Row> getPortPairsFromFolder(SparkSession sparkSession, String sourceBucket, String sourceFolder, String viewName) {
        String s3Folder = createSparkPath(sourceBucket, sourceFolder);
        Dataset<Row> portPairs = sparkSession.read().schema(SPARK_PORT_PAIR_STRUCT).json(s3Folder);
        portPairs.persist(STORAGE_LEVEL);
        portPairs.createOrReplaceTempView(viewName);
        log.info(String.format("Port Pair Count %d loaded from folder %s", portPairs.count(), s3Folder));
        return portPairs;
    }

    private void compareCurrent(String bucket, List<String> carrierCurrentFolders, String deltaFolder, String scac, String processDate) {
        SparkConf conf = createSparkConf(scac);
        try (JavaSparkContext jsc = new JavaSparkContext(conf)) {
            try (SparkSession sparkSession = SparkSession.builder().sparkContext(jsc.sc()).getOrCreate()) {

                // Load previously processed port-pairs
                Dataset<Row> previousPortPairs = getPortPairsFromFolder(sparkSession, bucket, carrierCurrentFolders.get(0), PREVIOUS_VIEW);

                // Load current port-pairs
                Dataset<Row> currentPortPairs = getPortPairsFromFolder(sparkSession, bucket, carrierCurrentFolders.get(1), CURRENT_VIEW);


            }
        }

    }

}
