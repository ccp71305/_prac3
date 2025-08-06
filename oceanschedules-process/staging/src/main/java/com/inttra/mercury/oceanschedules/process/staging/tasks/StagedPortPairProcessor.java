package com.inttra.mercury.oceanschedules.process.staging.tasks;

import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.SharedUtil;
import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.common.spark.SparkConfigDefaultValues;
import com.inttra.mercury.oceanschedules.process.common.spark.SparkConfigKeys;
import com.inttra.mercury.oceanschedules.process.staging.config.OceanSchedulesStagingConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.api.java.function.MapFunction;
import org.apache.spark.api.java.function.MapPartitionsFunction;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Encoders;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.types.StructField;
import org.apache.spark.sql.types.StructType;
import org.apache.spark.storage.StorageLevel;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.apache.spark.sql.functions.current_timestamp;
import static org.apache.spark.sql.functions.date_format;
import static org.apache.spark.sql.functions.not;

/**
 * This class will manage the processing of staged port pairs
 * - Move files (copy and delete) from staging folder to loader folder
 * - Using SPARK, consume port pairs from loader and current folder (S3)
 * - Apply business validation to produce business valid port pairs
 * - Export port pairs to current folder (S3)
 */
@Slf4j
public class StagedPortPairProcessor {
    private enum STAGING_FILE_STATUS {
        FOUND_FILES_IN_STAGING,
        FOUND_FILES_IN_STAGING_TEMP,
        NO_FILES_FOUND
    }
    private static final String FILE_NAME_SUFFIX = "most_recent_port_pair";
    private static final String S3A_PREFIX = "s3a://";
    private static final String REISSUE_ACTION_TYPE = "Reissue";
    private static final String DELETE_ACTION_TYPE = "Cancellation";
    private static final String SPARK_APP_NAME = "osStageProcessor";
    private static final StorageLevel STORAGE_LEVEL = StorageLevel.MEMORY_AND_DISK_SER();

    private static final String NEW_STAGED_PORT_PAIR_VIEW = "newStagingPortPairs";

    private static final String SQL_MAX_DATE_PER_CRN =
            " select conveyanceReferenceNumber, max(interchangeTimestamp) maxDate " +
                    " from " + NEW_STAGED_PORT_PAIR_VIEW + " group by conveyanceReferenceNumber";
    private static final String STAGED_MAX_DATE_PER_CRN_VIEW = "crnMaxDates";

    private static final String SQL_NEWEST_STAGED_PORT_PAIR =
            " select stage.* from " + NEW_STAGED_PORT_PAIR_VIEW + " stage, " + STAGED_MAX_DATE_PER_CRN_VIEW + " md " +
                    " where stage.conveyanceReferenceNumber = md.conveyanceReferenceNumber " +
                    " and stage.interchangeTimestamp >= md.maxDate";
    private static final String STAGED_PORT_PAIR_VIEW = "stagedPortPairs";

    private static final String PREVIOUS_PORT_PAIR_VIEW = "previousPortPair";
    private static final String SQL_MAX_DATE_OF_PREVIOUS_PORT_PAIR =
            " select max(interchangeTimestamp) maxDate " +
                    " from " + PREVIOUS_PORT_PAIR_VIEW;
    private static final String PREVIOUS_PORT_PAIR_MAX_DATE_VIEW = "previousPortPairMaxDate";

    private static final String SQL_STAGED_PORT_PAIR_NEWER_THEN_PREVIOUS_PORT_PAIR =
            " select spp.* from " + STAGED_PORT_PAIR_VIEW + " spp, " + PREVIOUS_PORT_PAIR_MAX_DATE_VIEW + " ppMax " +
                    " where spp.interchangeTimestamp >= ppMax.maxDate ";
    private static final String CLEANED_STAGED_PORT_PAIR_VIEW = "cleanedStagedPortPair";

    private static final String SQL_GET_STAGED_ADD_UPD_DEL =
            " select distinct conveyanceReferenceNumber from " + CLEANED_STAGED_PORT_PAIR_VIEW + " sp " +
                    " where sp.actionType <> '" + REISSUE_ACTION_TYPE + "'";
    private static final String STAGED_ADD_UPD_DEL_VIEW = "stagedAddUpDel";

    private static final String SQL_PREVIOUS_PORT_PAIR_WITHOUT_ADD_UPD_DEL =
            " select ps.* from " + PREVIOUS_PORT_PAIR_VIEW + " ps " +
                    " left outer join " + STAGED_ADD_UPD_DEL_VIEW + " staged " +
                    " on ps.conveyanceReferenceNumber = staged.conveyanceReferenceNumber " +
                    " where staged.conveyanceReferenceNumber is null ";
    private static final String CLEANED_PREVIOUS_PORT_PAIR_VIEW = "cleanedPreviousPortPair";

    private static final String PORT_PAIR_VIEW = "portPairs";
    private static final String MAX_DATES_VIEW = "maxDates";

    private static final String SQL_GET_MAX_REPROCESS_DATE = " select scacCode, max(TO_DATE(interchangeTimestamp)) maxDate " +
            " from " + PORT_PAIR_VIEW +
            " where actionType = '" + REISSUE_ACTION_TYPE + "' " +
            " group by scacCode";
    private static final String SQL_REMOVE_OLD_DATA = " select pp.* " +
            " from " + PORT_PAIR_VIEW + " pp, " + MAX_DATES_VIEW + " md" +
            " where TO_DATE(pp.interchangeTimestamp) >= md.maxDate and pp.scacCode = md.scacCode";
    private static final String USABLE_PORT_PAIR_VIEW = "usablePortPairs";

    private static final String SQL_REMOVE_INVALID_LOCATIONS = " select * " +
            " from " + USABLE_PORT_PAIR_VIEW +
            " where loadPortLocationId is not null " +
            " and destinationPortLocationId is not null";
    private static final String VALID_LOCATIONS_VIEW = "validLocations";

    private static final String SQL_REMOVE_INVALID_DATE_RANGES = " select * " +
            " from " + VALID_LOCATIONS_VIEW +
            " where datediff(destinationPortArrivalDate, loadPortDepartureDate) <= 90" +
            " and destinationPortArrivalDate > date_add(current_date(), -7)";
    private static final String VALID_DATES_VIEW = "validDates";

    private static final String SQL_REMOVE_MATCHING_LOCATIONS = " select * " +
            " from " + VALID_DATES_VIEW +
            " where loadPortUnLocCode != destinationPortUnLocCode";
    private static final String VALID_PORTS_VIEW = "validPorts";

    private static final String SQL_APPLY_BUSINESS_RULES =
            "select cs.* " +
                    ", row_number() over(partition by scacCode, vesselName, voyageNumber, loadPortUnLocCode, destinationPortUnLocCode order by dupnum, voynum, arrnum, depnum, interchangeTimestamp DESC,(destinationPortArrivalDate - loadPortDepartureDate), destinationPortArrivalDate) dupnum2 " +
                    "from ( " +
                    "  select cs.* " +
                    "  , row_number() over(partition by scacCode, vesselName, voyageNumber, loadPortUnLocCode, destinationPortArrivalDate, destinationPortUnLocCode order by dupnum, voynum, arrnum, loadPortDepartureDate desc) depnum " +
                    "  from ( " +
                    "    select cs.* " +
                    "    , row_number() over(partition by scacCode, vesselName, voyageNumber, loadPortUnLocCode, loadPortDepartureDate, destinationPortUnLocCode order by dupnum, voynum, destinationPortArrivalDate) arrnum " +
                    "    from ( " +
                    "      select cs.* " +
                    "      , row_number() over(partition by scacCode, vesselName, loadPortUnLocCode, loadPortDepartureDate, destinationPortUnLocCode, destinationPortArrivalDate order by dupnum, interchangeTimestamp) voynum " +
                    "      from ( " +
                    "        select css.* " +
                    "        , row_number() over(partition by scacCode, vesselName, voyageNumber, loadPortUnLocCode, destinationPortUnLocCode, loadPortDepartureDate, destinationPortArrivalDate order by interchangeTimestamp) dupnum " +
                    "        , count(1) over(partition by scacCode, vesselName, loadPortUnLocCode, loadPortDepartureDate, destinationPortUnLocCode, destinationPortArrivalDate) voyidx " +
                    "        , count(1) over(partition by scacCode, vesselName, voyageNumber, loadPortUnLocCode, destinationPortUnLocCode, loadPortDepartureDate, destinationPortArrivalDate) dupidx " +
                    "        from " + VALID_PORTS_VIEW + " css " +
                    "      ) cs " +
                    "    ) cs " +
                    "  ) cs " +
                    ") cs ";
    private static final String CATEGORIZED_PORTS_VIEW = "categorizedPortPairs";

    private static final String SQL_GET_VALID_PORT_PAIRS = " select * " +
            " from " + CATEGORIZED_PORTS_VIEW +
            " where dupnum = 1 " +
            " and voynum = 1 " +
            " and arrnum = 1 " +
            " and depnum = 1 " +
            " and dupnum2 = 1";
    private static final String FINAL_VALID_PORT_PAIRS_VIEW = "finalValidPortPairs";

    private static final String SQL_DUPLICATE_VOYAGE =
            " select carrierId, conveyanceReferenceNumber, vesselName, voyageNumber, loadPortUnLocCode, destinationPortUnLocCode " +
                    " from " + CATEGORIZED_PORTS_VIEW +
                    " where voynum > 1";

    private static final String SQL_DUPLICATE_ARRIVAL_DATE =
            " select carrierId, conveyanceReferenceNumber, vesselName, voyageNumber, loadPortUnLocCode, destinationPortUnLocCode " +
                    " from " + CATEGORIZED_PORTS_VIEW +
                    " where arrnum > 1";

    private static final String SQL_DUPLICATE_DEPARTURE_DATE =
            " select carrierId, conveyanceReferenceNumber, vesselName, voyageNumber, loadPortUnLocCode, destinationPortUnLocCode " +
                    " from " + CATEGORIZED_PORTS_VIEW +
                    " where depnum > 1";

    private static final String SQL_DUPLICATE_PORT_PAIR =
            " select carrierId, conveyanceReferenceNumber, vesselName, voyageNumber, loadPortUnLocCode, destinationPortUnLocCode " +
                    " from " + CATEGORIZED_PORTS_VIEW +
                    " where dupnum2 > 1";

    private static final StructType SPARK_PORT_PAIR_STRUCT = Encoders.bean(SparkPortPairSchedule.class).schema();
    private static final StructField[] PORT_PAIR_STRUCT_FIELDS = Encoders.bean(PortPairSchedule.class).schema().fields();

    private static final MapPartitionsFunction<Row, String> mapPartitionToSparkPortPairSchedule = (MapPartitionsFunction<Row, String>) rows -> {
        List<String> text = new ArrayList<>();
        ObjectMapper mapper = ObjectMapperUtil.getDefaultMapper();
        while (rows.hasNext()) {
            Row row = rows.next();
            Map<String, Object> portPairMap = new HashMap<>();
            for (StructField field : PORT_PAIR_STRUCT_FIELDS) {
                portPairMap.put(field.name(), row.getAs(field.name()));
            }
            text.add(mapper.writeValueAsString(portPairMap));
        }
        return text.iterator();
    };
    private final OceanSchedulesStagingConfig oceanSchedulesStagingConfig;
    private final S3WorkspaceService s3WorkspaceService;

    @Inject
    public StagedPortPairProcessor(OceanSchedulesStagingConfig oceanSchedulesStagingConfig,
                                   S3WorkspaceService s3WorkspaceService) {
        this.oceanSchedulesStagingConfig = oceanSchedulesStagingConfig;
        this.s3WorkspaceService = s3WorkspaceService;
    }

    /**
     * Start processing IB OS staged files for given carrier
     *
     * @param scac - Scac code of the carrier to be processed
     * @throws Exception - Exception is thrown on error
     */
    public void process(String scac, String processDate) throws Exception {
        try {
            if (Strings.isNullOrEmpty(scac)) {
                throw new IllegalArgumentException("SCAC code cannot be null or empty");
            }
            log.info("OS Staging - Started");
            final String s3WorkspaceBucket = oceanSchedulesStagingConfig.getS3Config().getS3WorkspaceBucket();
            final String stagingFolder = oceanSchedulesStagingConfig.getS3Config().getS3StagingPath();
            final String stagingTempFolder = oceanSchedulesStagingConfig.getS3Config().getS3StagingTempPath();
            final String stagingArchiveFolder = oceanSchedulesStagingConfig.getS3Config().getS3StagingArchivePath();
            final String currentFolder = oceanSchedulesStagingConfig.getS3Config().getS3CurrentPath();

            final String carrierStagingFolder = concatenateByS3PathDelimiter(stagingFolder, scac);
            final String carrierStagingTempFolder = concatenateByS3PathDelimiter(stagingTempFolder, scac);
            final String carrierStagingArchiveFolder = concatenateByS3PathDelimiter(stagingArchiveFolder, scac);
            final String carrierCurrentFolder = concatenateByS3PathDelimiter(currentFolder, scac);

            switch (findInputFiles(s3WorkspaceBucket, carrierStagingFolder, carrierStagingTempFolder)) {
                case NO_FILES_FOUND:
                    log.info("OS Staging - Completed Successfully (no files to process)");
                    return;
                case FOUND_FILES_IN_STAGING_TEMP:
                    log.info("Input files found in {}. No need to move files", carrierStagingTempFolder);
                    break;
                case FOUND_FILES_IN_STAGING:
                    moveFiles(s3WorkspaceBucket, carrierStagingFolder, s3WorkspaceBucket, carrierStagingTempFolder);
                    break;
            }

            validateAndSavePortPairs(s3WorkspaceBucket, carrierStagingTempFolder, s3WorkspaceBucket, carrierCurrentFolder, scac, processDate);

            moveFiles(s3WorkspaceBucket, carrierStagingTempFolder, s3WorkspaceBucket, carrierStagingArchiveFolder);

            log.info("OS Staging - Completed Successfully");
        } catch (Exception e) {
            log.error("OS Staging - Failed");
            throw e;
        }
    }

    private void validateAndSavePortPairs(String sourceBucket,
                                          String s3CarrierSourceFolder,
                                          String destinationBucket,
                                          String s3CarrierDestinationFolder,
                                          String scac,
                                          String processDate) {
        SparkConf conf = createSparkConf(scac);
        try (JavaSparkContext jsc = new JavaSparkContext(conf)) {
            try (SparkSession sparkSession = SparkSession.builder().sparkContext(jsc.sc()).getOrCreate()) {

                // Assumes files are in JSON format
                Dataset<Row> portPairs = createDatasetFromCarrierFiles(sparkSession, sourceBucket, s3CarrierSourceFolder, destinationBucket,
                        s3CarrierDestinationFolder);

                Dataset<Row> maxDates = createDatasetFromSQL(sparkSession, SQL_GET_MAX_REPROCESS_DATE, MAX_DATES_VIEW);

                // Get port pairs to be used in this process.
                Dataset<Row> usablePortPairs = createUsablePortPairDataset(sparkSession, maxDates, portPairs);

                // Get port pairs with valid location ID (not null)
                Dataset<Row> validLocations = createDatasetFromSQL(sparkSession, SQL_REMOVE_INVALID_LOCATIONS, VALID_LOCATIONS_VIEW);
                logDifferenceCount(usablePortPairs, validLocations, "Count of port pairs with invalid locations");

                // Get port pairs within valid date range
                Dataset<Row> validDateRange = createDatasetFromSQL(sparkSession, SQL_REMOVE_INVALID_DATE_RANGES, VALID_DATES_VIEW);
                logDifferenceCount(validLocations, validDateRange, "Count of port pairs with invalid date range (transit time > 90) or destinationPortArrivalDate is before current date -7 days");

                // Get port pairs that do not have the same origin and destination
                Dataset<Row> validOriginDeparture = createDatasetFromSQL(sparkSession, SQL_REMOVE_MATCHING_LOCATIONS, VALID_PORTS_VIEW);
                logDifferenceCount(validDateRange, validOriginDeparture, "Count of port pairs with matching origin and destination locations");

                //change of structure
                Dataset<Row> appliedBusinessRules = createDatasetFromSQL(sparkSession, SQL_APPLY_BUSINESS_RULES, CATEGORIZED_PORTS_VIEW);

                Dataset<Row> valid_pp = createDatasetFromSQL(sparkSession, SQL_GET_VALID_PORT_PAIRS, FINAL_VALID_PORT_PAIRS_VIEW);
                logDifferenceCount(appliedBusinessRules, valid_pp, "Count of port pairs failing business rules validations");

                //make queries to print why each port pair failed
                logInvalidPortPairs(sparkSession);

                long countOfValidPortPair = valid_pp.count();
                log.info(String.format("Found %d valid port pairs", countOfValidPortPair));

                saveToS3(valid_pp, destinationBucket, s3CarrierDestinationFolder, processDate);
            }
        }
    }

    private SparkConf createSparkConf(String scac) {
        String appName = SPARK_APP_NAME + "_" + scac;
        SparkConf conf = new SparkConf()
                .setAppName(appName)
                .setMaster(SparkConfigDefaultValues.SPARK_MASTER.getDefaultValue());

        //conf.set(SparkConfigKeys.SPARK_DEBUG_MAXTOSTRINGFIELDS.getKey(), oceanSchedulesLoaderConfig.getSparkConfig().getDebugMaxToStringFields());
        conf.set(SparkConfigKeys.SPARK_DRIVER_MAXRESULTSIZE.getKey(), oceanSchedulesStagingConfig.getSparkConfig().getDriverMaxResultSize());
        conf.set(SparkConfigKeys.SPARK_DRIVER_MEMORY.getKey(), oceanSchedulesStagingConfig.getSparkConfig().getDriverMemory());
        conf.set(SparkConfigKeys.SPARK_EXECUTOR_MEMORY.getKey(), oceanSchedulesStagingConfig.getSparkConfig().getExecutorMemory());
        conf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_FAST_UPLOAD.getKey(), oceanSchedulesStagingConfig.getSparkConfig().getHadoopFsS3aFastUpload());
        conf.set(SparkConfigKeys.SPARK_HADOOP_VALIDATEOUTPUTSPECS.getKey(), oceanSchedulesStagingConfig.getSparkConfig().getHadoopValidateOutputSpecs());
        conf.set(SparkConfigKeys.SPARK_KRYOSERIALIZER_BUFFER.getKey(), oceanSchedulesStagingConfig.getSparkConfig().getKryoserializerBuffer());
        conf.set(SparkConfigKeys.SPARK_EXECUTOR_INSTANCE.getKey(), oceanSchedulesStagingConfig.getSparkConfig().getExecutorInstance());
        conf.set(SparkConfigKeys.SPARK_EXECUTOR_CORES.getKey(), oceanSchedulesStagingConfig.getSparkConfig().getExecutorCores());
        if (!Strings.isNullOrEmpty(oceanSchedulesStagingConfig.getSparkConfig().getTempDir())) {
            conf.set(SparkConfigKeys.SPARK_LOCAL_TEMP.getKey(), oceanSchedulesStagingConfig.getSparkConfig().getTempDir());
        }

        // Non yaml configurable
        conf.set("spark.hadoop.mapreduce.fileoutputcommitter.algorithm.version","2");
        conf.set("spark.hadoop.mapreduce.fileoutputcommitter.cleanup-failures.ignored","true");
        conf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_AWS_CREDENTIALS_PROVIDER.getKey(), SparkConfigDefaultValues.SPARK_HADOOP_FS_S3A_AWS_CREDENTIALS_PROVIDER.getDefaultValue());
        conf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_CONNECTION_MAX.getKey(), SparkConfigDefaultValues.SPARK_HADOOP_FS_S3A_CONNECTION_MAX.getDefaultValue());
        conf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_THREADS_MAX.getKey(), SparkConfigDefaultValues.SPARK_HADOOP_FS_S3A_THREADS_MAX.getDefaultValue());
        conf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_ATTEMPTS_MAXIMUM.getKey(), SparkConfigDefaultValues.SPARK_HADOOP_FS_S3A_ATTEMPTS_MAXIMUM.getDefaultValue());
        conf.set(SparkConfigKeys.SPARK_SERIALIZER.getKey(), SparkConfigDefaultValues.SPARK_SERIALIZER.getDefaultValue());
        conf.set("spark.sql.jsonGenerator.ignoreNullFields", "false");
        conf.registerKryoClasses(new Class[]{PortPairSchedule.class});
        return conf;
    }

    /**
     * Combine port-pairs from staging folder PLUS port-pairs from most recent previously processed folder
     * The previously process port pairs represent the latest (most recent) view of port pairs
     * The new port-pairs from staging represent changes
     * Combining both sets of data and then applying business rules will produce
     * the new "latest" view of port-pairs
     */
    private Dataset<Row> createDatasetFromCarrierFiles(SparkSession sparkSession,
                                                       String sourceBucket,
                                                       String carrierSourceFolder,
                                                       String destinationBucket,
                                                       String carrierDestinationFolder) {

        // Get staged port pairs
        Dataset<Row> stagedPortPair = getStagingPortPair(sparkSession, sourceBucket, carrierSourceFolder);

        // Get latest version within the dataset
        stagedPortPair = getLatestStagedPortPair(sparkSession);

        // get previous port pairs
        Dataset<Row> previousPortPair = getPreviouslyProcessedPortPairs(sparkSession, destinationBucket, carrierDestinationFolder);

        // If previous port pairs are found
        if (previousPortPair != null && previousPortPair.count() > 0) {
            // Ensure staged port pairs are newer then previous port pairs
            // Prevent carriers from sending old data
            stagedPortPair = removeOldPortPairsFromStaged(sparkSession);

            // Remove port pairs from previous with matching conveyance reference number in staged port pairs
            previousPortPair = removeStagedConveyanceReferenceNumberFromPreviousPortPair(sparkSession, previousPortPair);

            // union both staged port pairs (new inbound port pairs) with previous port pairs
            stagedPortPair = stagedPortPair.union(previousPortPair);
        }

        // Remove delete action
        stagedPortPair = stagedPortPair.where(not(stagedPortPair.col("actionType").like(DELETE_ACTION_TYPE)));

        // Persist view
        stagedPortPair.persist(STORAGE_LEVEL);
        stagedPortPair.createOrReplaceTempView(PORT_PAIR_VIEW);
        log.info(String.format("Port pair count to be validated: %d", stagedPortPair.count()));
        return stagedPortPair;
    }

    private String createSparkPath(String sourceBucket, String carrierSourceFolder) {
        String path = S3A_PREFIX + concatenateByS3PathDelimiter(sourceBucket, carrierSourceFolder);
        return concatenateByS3PathDelimiter(path, "*") + S3WorkspaceService.S3_PATH_DELIMITER;
    }

    private String getLatestPreviouslyProcessedPortPairs(String destinationBucket,
                                                         String carrierDestinationFolder) {
        List<String> subFolders = s3WorkspaceService.listSubFolders(destinationBucket, carrierDestinationFolder);
        if (subFolders == null || subFolders.size() == 0) {
            String s3Location = S3A_PREFIX + concatenateByS3PathDelimiter(destinationBucket, carrierDestinationFolder);
            log.warn("Could not find previously processed files in S3 Path {}", s3Location);
            return null;
        }
        Collections.sort(subFolders);
        return subFolders.get(subFolders.size() - 1);
    }

    private Dataset<Row> createDatasetFromSQL(SparkSession sparkSession, String sqlCode, String viewName) {
        Dataset<Row> dataset = sparkSession.sql(sqlCode);
        dataset.persist(STORAGE_LEVEL);
        dataset.createOrReplaceTempView(viewName);
        dataset.count();
        return dataset;
    }

    private Dataset<Row> createUsablePortPairDataset(SparkSession sparkSession,
                                                     Dataset<Row> maxDates,
                                                     Dataset<Row> portPairs) {
        if (maxDates.count() > 0) {
            log.info("Removing old port pairs");
            Dataset<Row> dataset = createDatasetFromSQL(sparkSession, SQL_REMOVE_OLD_DATA, USABLE_PORT_PAIR_VIEW);
            log.info(String.format("Final usable port pair count: %d", dataset.count()));
            return dataset;
        } else {
            log.info("Using all port pairs");
            portPairs.createOrReplaceTempView(USABLE_PORT_PAIR_VIEW);
            log.info(String.format("Final usable port pair count: %d", portPairs.count()));
            return portPairs;
        }
    }

    private void saveToS3(Dataset<Row> dataset,
                          String destinationBucket,
                          String destinationFolder,
                          String processDate) {


        Dataset<Row> finalDatasetWithCreatedDate =  dataset.withColumn("createdDate", date_format(current_timestamp(), SharedUtil.OS_PRO_CREATED_DATE_FORMAT));
        // Changed suffix from random file name ( UUID.randomUUID().toString() )
        // to fixed file name - should eliminate the need to remove previous output files
        // since they should be overwritten

        log.info("Exporting to S3.");
        String suffix = FILE_NAME_SUFFIX;

        String sparkOutputFilename = createOutputName(destinationFolder, processDate, suffix);
        String localFilename = concatenateByS3PathDelimiter(
                oceanSchedulesStagingConfig.getSparkConfig().getTempDir(),
                sparkOutputFilename);

        int partitionCount = oceanSchedulesStagingConfig.getSparkConfig().getOutputPartitionCount();
        Dataset sparkPortPairDataset = finalDatasetWithCreatedDate.mapPartitions(mapPartitionToSparkPortPairSchedule, Encoders.STRING());
        JavaRDD outputDataset = sparkPortPairDataset.javaRDD().repartition(partitionCount);

        log.info("Exporting to local folder: {}", localFilename);
        outputDataset.saveAsTextFile(localFilename);

        File exportFolder = new File(localFilename);
        File[] parts = exportFolder.listFiles();
        if (parts != null) {
            log.info("Uploading local files to S3");
            for (File part : parts) {
                // skip files ending with .crc
                if (part.getName().endsWith(".crc")) {
                    continue;
                }
                String s3FileName = concatenateByS3PathDelimiter(sparkOutputFilename, part.getName());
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

    private String createOutputName(String destinationFolder,
                                    String processDate,
                                    String suffix) {
        String path = concatenateByS3PathDelimiter(destinationFolder, processDate);
        path = concatenateByS3PathDelimiter(path, suffix);
        return path;
    }

    private String createS3Afilename(String destinationBucket,
                                     String filename) {
        return S3A_PREFIX + concatenateByS3PathDelimiter(destinationBucket, filename);
    }

    private String concatenateByS3PathDelimiter(String folder,
                                                String filename) {
        String path = folder;
        if (!path.endsWith(S3WorkspaceService.S3_PATH_DELIMITER)) {
            path += S3WorkspaceService.S3_PATH_DELIMITER;
        }
        path += filename;
        return path;
    }

    private void logDifferenceCount(Dataset<Row> dataset1, Dataset<Row> dataset2, String tag) {
        if (dataset1 != null && dataset2 != null) {
            log.info(tag + " = " + Math.abs(dataset1.count() - dataset2.count()));
        }
    }

    private void logDifferenceRows(Dataset<Row> dataset1, Dataset<Row> dataset2, String tag) {
        if (dataset1 != null && dataset2 != null) {
            Dataset<Row> filteredRows = dataset1.except(dataset2).select("carrierId", "conveyanceReferenceNumber",
                    "vesselName", "voyageNumber", "loadPortUnLocCode", "destinationPortUnLocCode");
            log.info(tag + " -\n" + convertDatasetToString(filteredRows));
        }
    }

    private void logInvalidPortPairs(SparkSession sparkSession) {
        Dataset<Row> dataset = sparkSession.sql(SQL_DUPLICATE_VOYAGE);
        log.info("Count of invalid port pairs with duplicate voyages = " + dataset.count());

        dataset = sparkSession.sql(SQL_DUPLICATE_ARRIVAL_DATE);
        log.info("Count of invalid port pairs with duplicate arrival dates = " + dataset.count());

        dataset = sparkSession.sql(SQL_DUPLICATE_DEPARTURE_DATE);
        log.info("Count of invalid port pairs with duplicate departure dates = " + dataset.count());

        dataset = sparkSession.sql(SQL_DUPLICATE_PORT_PAIR);
        log.info("Count of duplicate port pairs = " + dataset.count());
    }

    private List<String> convertDatasetToString(Dataset<Row> dataset) {
        if (dataset != null) {
            if (dataset.count() < 100) {
                return dataset.map((MapFunction<Row,String>)row -> row.mkString(), Encoders.STRING()).collectAsList();
            } else {
                return Arrays.asList("Too many errors to list");
            }
        }
        return Collections.emptyList();
    }

    //TODO: Refactor so that there is no need to move objects.
    //TODO: Requires bigger change when creating Spark datasets
    private boolean moveFiles(String sourceBucket,
                              String sourceFolder,
                              String destinationBucket,
                              String destinationFolder) {
        // Ensure path ends with a path separator
        String sourcePath = concatenateByS3PathDelimiter(sourceFolder, "");
        List<S3ObjectSummary> s3Objects = s3WorkspaceService.getS3Objects(sourceBucket, sourcePath);
        if (s3Objects.size() == 0) {
            String s3Location = S3A_PREFIX + concatenateByS3PathDelimiter(sourceBucket, sourcePath);
            log.warn(String.format("Could not find files in S3 Path %s", s3Location));
            return false;
        }
        int expectedDestinationObjectCount = s3WorkspaceService.getS3Objects(destinationBucket, destinationFolder).size() + s3Objects.size();

        //TODO: Use custom thread pool instead of system thread pool
        log.info(String.format("Moving %d files from %s to %s", s3Objects.size(), sourceFolder, destinationFolder));
        log.info("Copying Objects...");
        s3Objects.parallelStream().forEach(summary -> {
            String destinationKey = summary.getKey().replace(sourceFolder, destinationFolder);
            s3WorkspaceService.copyObject(summary.getBucketName(), summary.getKey(), destinationBucket, destinationKey);
        });

        log.info("Deleting Objects...");
        s3Objects.parallelStream().forEach(summary -> s3WorkspaceService.deleteObject(summary.getBucketName(), summary.getKey()));

        // wait for all objects to be moved up to 60 seconds
        int loopLimit = 60;
        int loops = 0;
        String destinationPath = concatenateByS3PathDelimiter(destinationFolder, "");
        while ((s3WorkspaceService.getS3Objects(destinationBucket, destinationPath).size() != expectedDestinationObjectCount) &&
                (loops++ < loopLimit)) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                //do nothing with this thread exception
            }
        }

        // Attempt to minimize S3 consistency issues by adding a delay of 20 seconds when moving files
        try {
            Thread.sleep(1000 * 20);
        } catch (InterruptedException e) {
            //do nothing with this thread exception
        }

        log.info("Move completed");
        return true;
    }

    // Get port pairs from staging folder
    private Dataset<Row> getStagingPortPair(SparkSession sparkSession, String sourceBucket, String carrierSourceFolder) {
        String newInboundPortPairFolder = createSparkPath(sourceBucket, carrierSourceFolder);
        Dataset<Row> stagedPortPairs = sparkSession.read().schema(SPARK_PORT_PAIR_STRUCT).json(newInboundPortPairFolder);
        if (log.isDebugEnabled()) {
            stagedPortPairs.printSchema();
        }
        stagedPortPairs.persist(STORAGE_LEVEL);
        stagedPortPairs.createOrReplaceTempView(NEW_STAGED_PORT_PAIR_VIEW);
        long portPairCount = stagedPortPairs.count();
        if (portPairCount == 0) {
            log.warn(String.format("No port-pairs were found from staging folder %s", newInboundPortPairFolder));
        } else {
            log.info(String.format("Port Pair Count %d from staging folder %s", portPairCount, newInboundPortPairFolder));
        }
        return stagedPortPairs;
    }

    //Select latest version of staged port pairs, based on interchange date
    private Dataset<Row> getLatestStagedPortPair(SparkSession sparkSession) {
        Dataset<Row> crnMaxDates = createDatasetFromSQL(sparkSession, SQL_MAX_DATE_PER_CRN, STAGED_MAX_DATE_PER_CRN_VIEW);
        Dataset<Row> result = createDatasetFromSQL(sparkSession, SQL_NEWEST_STAGED_PORT_PAIR, STAGED_PORT_PAIR_VIEW);
        log.info(String.format("Port Pair Count after removing duplicates: %d", result.count()));
        crnMaxDates.unpersist();
        return result;
    }

    // Get current view (latest version) of port pairs
    private Dataset<Row> getPreviouslyProcessedPortPairs(SparkSession sparkSession,
                                                         String destinationBucket,
                                                         String carrierDestinationFolder) {
        String previouslyProcessedPortPairFolder = getLatestPreviouslyProcessedPortPairs(destinationBucket, carrierDestinationFolder);
        if (previouslyProcessedPortPairFolder != null) {
            previouslyProcessedPortPairFolder = createSparkPath(destinationBucket, previouslyProcessedPortPairFolder);
            log.info(String.format("Loading data from %s", previouslyProcessedPortPairFolder));
            Dataset<Row> previousDataset = sparkSession.read().schema(SPARK_PORT_PAIR_STRUCT).json(previouslyProcessedPortPairFolder);
            if (log.isDebugEnabled()) {
                previousDataset.printSchema();
            }
            previousDataset.persist(STORAGE_LEVEL);
            previousDataset.createOrReplaceTempView(PREVIOUS_PORT_PAIR_VIEW);
            long previousPortPairCount = previousDataset.count();
            if (previousPortPairCount == 0) {
                log.warn(String.format("No port-pairs found from previous files"));
            } else {
                log.info(String.format("Port pair count from previous files: %s", previousPortPairCount));
            }
            return previousDataset;
        }
        return null;
    }

    // Removed staged port pairs, where the interchange date is less than the oldest interchange date in previous port pairs
    // If carrier sends old data by mistake, then ignore it.
    private Dataset<Row> removeOldPortPairsFromStaged(SparkSession sparkSession) {
        Dataset<Row> previousMaxDates = createDatasetFromSQL(sparkSession, SQL_MAX_DATE_OF_PREVIOUS_PORT_PAIR, PREVIOUS_PORT_PAIR_MAX_DATE_VIEW);
        Dataset<Row> result = createDatasetFromSQL(sparkSession, SQL_STAGED_PORT_PAIR_NEWER_THEN_PREVIOUS_PORT_PAIR, CLEANED_STAGED_PORT_PAIR_VIEW);
        log.info(String.format("Staged Port Pair Count after removing older port-pairs: %d", result.count()));
        previousMaxDates.unpersist();
        return result;
    }

    // Conveyance Reference Numbers in staging should be deleted from previous port-pairs
    // with matching Conveyance Reference Numbers
    // This will prevent orphan port-pairs
    private Dataset<Row> removeStagedConveyanceReferenceNumberFromPreviousPortPair(SparkSession sparkSession, Dataset<Row> previousDataset) {
        Dataset<Row> stagedAddUpdDel = createDatasetFromSQL(sparkSession, SQL_GET_STAGED_ADD_UPD_DEL, STAGED_ADD_UPD_DEL_VIEW);
        long addUpdDelCount = stagedAddUpdDel.count();
        if (addUpdDelCount > 0) {
            log.info(String.format("Removing %d Add, Update, Delete from previous", addUpdDelCount));
            previousDataset = createDatasetFromSQL(sparkSession, SQL_PREVIOUS_PORT_PAIR_WITHOUT_ADD_UPD_DEL, CLEANED_PREVIOUS_PORT_PAIR_VIEW);
        }
        log.info(String.format("Count of Most Recent Port Pairs to be processed :%d", previousDataset.count()));
        stagedAddUpdDel.unpersist();
        return previousDataset;
    }

    private STAGING_FILE_STATUS findInputFiles(String bucket, String carrierStagingFolder, String carrierStagingTempFolder) {
        // Check for inbound files in Staging folder.
        // If found, return FILES_FOUND_IN_STAGING;
        String path = concatenateByS3PathDelimiter(carrierStagingFolder, "");
        List<S3ObjectSummary> s3Objects = s3WorkspaceService.getS3Objects(bucket, path);
        if (s3Objects.size() > 0) {
            return STAGING_FILE_STATUS.FOUND_FILES_IN_STAGING;
        }

        path = concatenateByS3PathDelimiter(carrierStagingTempFolder, "");
        s3Objects = s3WorkspaceService.getS3Objects(bucket, path);
        if (s3Objects.size() > 0) {
            return STAGING_FILE_STATUS.FOUND_FILES_IN_STAGING_TEMP;
        }

        return STAGING_FILE_STATUS.NO_FILES_FOUND;
    }


}
