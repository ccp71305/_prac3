package com.inttra.mercury.oceanschedules.process.staging.tasks;

import com.amazonaws.services.s3.model.S3ObjectSummary;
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
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Encoders;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SaveMode;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.types.StructType;
import org.apache.spark.storage.StorageLevel;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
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

    private static final String DELTA_VIEW = "deltaPortPair";
    private static final String DELTA_SQL = "select " +
            "   shortenedScheduleId, " +
            "   hashString, " +
            "   interchangeTimestamp, " +
            "   actionType, " +
            "   documentTimestamp, " +
            "   scacCode, " +
            "   networkParticipantId, " +
            "   carrierId, " +
            "   companyName, " +
            "   conveyanceReferenceNumber, " +
            "   vesselOwner, " +
            "   lloydsNumber, " +
            "   vesselName, " +
            "   voyageNumber, " +
            "   alternateVoyageNumber, " +
            "   serviceName, " +
            "   loadPortType, " +
            "   loadPortUnLocCode, " +
            "   loadPortLocationId, " +
            "   loadPortName, " +
            "   loadPortDepartureDate, " +
            "   loadPortActualDepartureIndicator, " +
            "   loadPortArrivalDate, " +
            "   loadPortActualArrivalIndicator, " +
            "   destinationPortType, " +
            "   destinationPortUnLocCode, " +
            "   destinationPortLocationId, " +
            "   destinationPortName, " +
            "   destinationPortDepartureDate, " +
            "   destinationPortActualDepartureIndicator, " +
            "   destinationPortArrivalDate, " +
            "   destinationPortActualArrivalIndicator, " +
            "   validLloydsNumber, " +
            "   allowsRORO, " +
            "   allowsBreakbulk, " +
            "   case when curkey = prvkey then 'U' " +
            "          when curkey > prvkey then 'I' " +
            "          when prvkey > curkey then 'D' " +
            "   end deltaFlag " +
            "from ( " +
            "  select  " +
            "     sum(case when vers = 1 then 1 else 0 end) over(partition by carrierId, vesselName, voyageNumber, loadPortLocationId, destinationPortLocationId, loadPortDepartureDate, destinationPortArrivalDate, lloydsNumber, loadPortType, destinationPortType) curdata, " +
            "     sum(case when vers = 2 then 1 else 0 end) over(partition by carrierId, vesselName, voyageNumber, loadPortLocationId, destinationPortLocationId, loadPortDepartureDate, destinationPortArrivalDate, lloydsNumber, loadPortType, destinationPortType) prvdata, " +
            "     sum(case when vers = 1 then 1 else 0 end) over(partition by hashString) curkey, " +
            "     sum(case when vers = 2 then 1 else 0 end) over(partition by hashString) prvkey, " +
            "     row_number() over(partition by hashString order by vers) rnum, " +
            "     subq.* " +
            "  from ( " +
            "    select 1 as vers, c.* from currentPortPair c " +
            "    union all " +
            "    select 2 as vers, p.* from previousPortPair p " +
            "  ) subq " +
            ") delta " +
            "where curdata <> prvdata " +
            "and rnum = 1 ";

    private final OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;
    private final S3WorkspaceService s3WorkspaceService;
    private final static String BACK_SLASH = "/";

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
     */
    public void process(String scac, String processDate) {
        try {
            if (Strings.isNullOrEmpty(scac)) {
                throw new IllegalArgumentException("SCAC code cannot be null or empty");
            }
            log.info("OS Delta - Started");
            String s3WorkspaceBucket = oceanSchedulesLoaderConfig.getS3Config().getS3WorkspaceBucket();

            String currentFolder = oceanSchedulesLoaderConfig.getS3Config().getS3CurrentPath();
            List<String> carrierCurrentFolders = getCarrierCurrentAndPreviousFolder(s3WorkspaceBucket, currentFolder, scac, processDate);
            if (carrierCurrentFolders == null) {
                log.info("OS Delta - Completed Successfully - no files generated");
                return;
            }

            String deltaFolder = oceanSchedulesLoaderConfig.getS3Config().getS3DeltaPath();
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

    // Create Spark Session Configuration
    private SparkConf createSparkConf(String scac) {
        String appName = SPARK_APP_NAME + "_" + scac;
        SparkConf conf = new SparkConf()
                .setAppName(appName)
                .setMaster(SparkConfigDefaultValues.SPARK_MASTER.getDefaultValue());

        conf.set(SparkConfigKeys.SPARK_DRIVER_MAXRESULTSIZE.getKey(), oceanSchedulesLoaderConfig.getSparkConfig().getDriverMaxResultSize());
        conf.set(SparkConfigKeys.SPARK_DRIVER_MEMORY.getKey(), oceanSchedulesLoaderConfig.getSparkConfig().getDriverMemory());
        conf.set(SparkConfigKeys.SPARK_EXECUTOR_MEMORY.getKey(), oceanSchedulesLoaderConfig.getSparkConfig().getExecutorMemory());
        conf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_FAST_UPLOAD.getKey(), oceanSchedulesLoaderConfig.getSparkConfig().getHadoopFsS3aFastUpload());
        conf.set(SparkConfigKeys.SPARK_HADOOP_VALIDATEOUTPUTSPECS.getKey(), oceanSchedulesLoaderConfig.getSparkConfig().getHadoopValidateOutputSpecs());
        conf.set(SparkConfigKeys.SPARK_KRYOSERIALIZER_BUFFER.getKey(), oceanSchedulesLoaderConfig.getSparkConfig().getKryoserializerBuffer());
        conf.set(SparkConfigKeys.SPARK_EXECUTOR_INSTANCE.getKey(), oceanSchedulesLoaderConfig.getSparkConfig().getExecutorInstance());
        conf.set(SparkConfigKeys.SPARK_EXECUTOR_CORES.getKey(), oceanSchedulesLoaderConfig.getSparkConfig().getExecutorCores());
        if (!Strings.isNullOrEmpty(oceanSchedulesLoaderConfig.getSparkConfig().getTempDir())) {
            conf.set(SparkConfigKeys.SPARK_LOCAL_TEMP.getKey(), oceanSchedulesLoaderConfig.getSparkConfig().getTempDir());
        }

        // Non yaml configurable
        conf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_AWS_CREDENTIALS_PROVIDER.getKey(), SparkConfigDefaultValues.SPARK_HADOOP_FS_S3A_AWS_CREDENTIALS_PROVIDER.getDefaultValue());
        conf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_CONNECTION_MAX.getKey(), SparkConfigDefaultValues.SPARK_HADOOP_FS_S3A_CONNECTION_MAX.getDefaultValue());
        conf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_THREADS_MAX.getKey(), SparkConfigDefaultValues.SPARK_HADOOP_FS_S3A_THREADS_MAX.getDefaultValue());
        conf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_ATTEMPTS_MAXIMUM.getKey(), SparkConfigDefaultValues.SPARK_HADOOP_FS_S3A_ATTEMPTS_MAXIMUM.getDefaultValue());
        conf.set(SparkConfigKeys.SPARK_SERIALIZER.getKey(), SparkConfigDefaultValues.SPARK_SERIALIZER.getDefaultValue());
        conf.set("spark.sql.jsonGenerator.ignoreNullFields", "false");
        conf.registerKryoClasses(new Class[]{PortPairSchedule.class});
        return conf;
    }


    // Create Spark path using naming convention for S3
    private String createSparkPath(String sourceBucket, String carrierSourceFolder) {
        return S3A_PREFIX + concatenateByS3PathDelimiter(sourceBucket, carrierSourceFolder);
    }

    // Using Spark naming convention for S3 Path
    private String createSparkSearchPath(String sourceBucket, String carrierSourceFolder) {
        String path = createSparkPath(sourceBucket, carrierSourceFolder);
        return concatenateByS3PathDelimiter(path, "*") + S3WorkspaceService.S3_PATH_DELIMITER;
    }

    // Get port pairs from S3 folder
    private Dataset<Row> getPortPairsFromFolder(SparkSession sparkSession, String sourceBucket, String sourceFolder, String viewName) {
        String s3Folder = createSparkSearchPath(sourceBucket, sourceFolder);
        Dataset<Row> portPairs = sparkSession.read().schema(SPARK_PORT_PAIR_STRUCT).json(s3Folder);
        portPairs.persist(STORAGE_LEVEL);
        portPairs.createOrReplaceTempView(viewName);
        log.info(String.format("Port Pair Count %d loaded from folder %s", portPairs.count(), s3Folder));
        return portPairs;
    }

    // Create dataset from SQL
    private Dataset<Row> createDatasetFromSQL(SparkSession sparkSession, String sqlCode, String viewName) {
        Dataset<Row> dataset = sparkSession.sql(sqlCode);
        dataset.persist(STORAGE_LEVEL);
        dataset.createOrReplaceTempView(viewName);
        log.info(String.format("%s view has %s Port Pairs", viewName, dataset.count()));
        dataset.count();
        return dataset;
    }


    // save delta file to S3
    private void saveToS3(Dataset<Row> deltaDataset,
                          String destinationBucket,
                          String deltaFolder,
                          String scac,
                          String processDate) {

        String localFilename = concatenateByS3PathDelimiter(oceanSchedulesLoaderConfig.getSparkConfig().getTempDir(), deltaFolder);
        localFilename = concatenateByS3PathDelimiter(localFilename, scac);
        localFilename = concatenateByS3PathDelimiter(localFilename, processDate);
        localFilename += S3WorkspaceService.S3_PATH_DELIMITER;
        log.info("Exporting to local folder: {}", localFilename);

        int partitionCount = oceanSchedulesLoaderConfig.getSparkConfig().getOutputPartitionCount();
        Dataset exportDataset = deltaDataset.repartition(partitionCount);
        exportDataset.write().mode(SaveMode.Overwrite).format("json").save(localFilename);

        String s3Folder = buildAndClearS3Folder(destinationBucket, deltaFolder, scac, processDate);

        File exportFolder = new File(localFilename);
        File[] parts = exportFolder.listFiles();
        if (parts != null) {
            log.info("Uploading local files to S3");
            for (File part: parts) {
                // skip files ending with .crc
                if (part.getName().endsWith(".crc")) {
                    continue;
                }
                String s3FileName = concatenateByS3PathDelimiter(s3Folder, part.getName().replaceAll("(part-[0-9]+)-?.*", "$1"));
                s3WorkspaceService.putObject(destinationBucket, s3FileName, part);
            }
            log.info("Deleting local files");
            for (File part : parts) {
                try {
                    part.delete();
                } catch (Exception e) {
                    log.warn("Could not delete file {}", part, e);
                }
            }
        }
        log.info("Saved to S3 successfully");

    }

    private void compareCurrent(String bucket, List<String> carrierCurrentFolders, String deltaFolder, String scac, String processDate) {
        SparkConf conf = createSparkConf(scac);
        try (JavaSparkContext jsc = new JavaSparkContext(conf)) {
            try (SparkSession sparkSession = SparkSession.builder().sparkContext(jsc.sc()).getOrCreate()) {

                // Load current port-pairs
                Dataset<Row> currentPortPairs = getPortPairsFromFolder(sparkSession, bucket, carrierCurrentFolders.get(0), CURRENT_VIEW);

                Dataset<Row> previousPortPairs;
                if (carrierCurrentFolders.size() < 2) {
                    // Create view with empty data set.
                    previousPortPairs = sparkSession.createDataFrame(new ArrayList<>(), SPARK_PORT_PAIR_STRUCT);
                    previousPortPairs.persist(STORAGE_LEVEL);
                    previousPortPairs.createOrReplaceTempView(PREVIOUS_VIEW);
                    log.info("Empty previous dataset created");
                } else {
                    // Load previously processed port-pairs
                    previousPortPairs = getPortPairsFromFolder(sparkSession, bucket, carrierCurrentFolders.get(1), PREVIOUS_VIEW);
                }

                // Delta port-pairs
                Dataset<Row> deltaPortPairs = createDatasetFromSQL(sparkSession, DELTA_SQL, DELTA_VIEW);

                // Save output to S3
                if (deltaPortPairs.count() != 0) {
                    saveToS3(deltaPortPairs, bucket, deltaFolder, scac, processDate);
                } else {
                    log.info("No Delta files created because no difference found");
                }
            }
        }
    }

    private List<String> getCarrierCurrentAndPreviousFolder(String bucket, String currentFolder, String scac, String processDate) {
        String carrierCurrentFolder = concatenateByS3PathDelimiter(currentFolder, scac);
        String s3CarrierLocation = createSparkPath(bucket, carrierCurrentFolder);
        List<String> subFolders = s3WorkspaceService.listSubFolders(bucket, carrierCurrentFolder);
        if (subFolders == null || subFolders.isEmpty()) {
            log.warn("Could not find any sub folders in S3 Path {}", s3CarrierLocation);
            return null;
        }

        int subFolderSize = subFolders.size();
        Collections.sort(subFolders);
        String currentProcessDateSubFolder = subFolders.get(subFolderSize - 1);
        String[] subFolderSplit = currentProcessDateSubFolder.split(BACK_SLASH);
        String latestProcessDate = subFolderSplit[subFolderSplit.length - 1];
        if (!latestProcessDate.equalsIgnoreCase(processDate)) {
            log.warn("Could not find process date {} in carrier folder {} ", processDate, currentProcessDateSubFolder);
            return null;
        }
        log.info("Found carrier current folder {}", createSparkPath(bucket, currentProcessDateSubFolder));
        List<String> carrierFolders = new ArrayList<>();
        carrierFolders.add(currentProcessDateSubFolder);

        if (subFolderSize < 2) {
            log.warn("Could not find previous folder in S3 path {}", s3CarrierLocation);
        } else {
            carrierFolders.add(subFolders.get(subFolderSize - 2));
        }
        return carrierFolders;
    }

    /**
     * Short description:
     * Derive S3 folder which will contain the delta files
     * Delete any objects in that folder
     *
     * Long Description:
     * Dataset.write saves partitions which have data.
     * If a partition has no data, it is not writen to the file system.
     * Only those partitions written to the filesystem will be uploaded to S3
     *
     * If processing delta files more than once a day
     * and if the dataset is small enough not to have 10 partitions,
     * there is chance of "leaking" partitions between executions.
     *
     * Assume the first delta execution creates part-0000 to part-0005
     * Assume the second delta execution only creates part-0000 to part-0004
     *
     * In the second execution, part-0000 to part-0004 will be uploaded to S3
     * correctly overwriting the existing objects in the S3 folder.
     * However, part-0005 will incorrectly remain in te S3 folder since it
     * was not written to the filesystem during the second execution
     *
     * To prevent this "leakage", all objects in the S3 folder
     * will be deleted prior to any uploads.
     *
     * @param destinationBucket - Destination bucket name
     * @param deltaFolder - Delta folder location
     * @param scac - Carrier SCAC Code
     * @param processDate - Current processing date (typically current system date)
     * @return String representing the S3 folder path -  deltaFolder/scac/processDate/
     */
    private String buildAndClearS3Folder(String destinationBucket, String deltaFolder, String scac, String processDate) {
        String s3Folder = concatenateByS3PathDelimiter(deltaFolder, scac);
        s3Folder = concatenateByS3PathDelimiter(s3Folder, processDate);
        List<S3ObjectSummary> s3Objects = s3WorkspaceService.getS3Objects(destinationBucket, s3Folder);
        if(s3Objects != null) {
            s3Objects.parallelStream().forEach(summary -> s3WorkspaceService.deleteObject(summary.getBucketName(), summary.getKey()));
        }
        return s3Folder;
    }

}
