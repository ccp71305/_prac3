package com.inttra.mercury.oceanschedules.process.staging.tasks;

import com.amazonaws.services.s3.model.ObjectListing;
import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.model.PortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.common.spark.SparkConfigDefaultValues;
import com.inttra.mercury.oceanschedules.process.common.spark.SparkConfigKeys;
import com.inttra.mercury.oceanschedules.process.staging.config.OceanSchedulesLoaderConfig;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.api.java.function.MapPartitionsFunction;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Encoders;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.types.StructField;
import org.apache.spark.storage.StorageLevel;

/**
 * This class will manage the processing of staged port pairs
 * - Move files (copy and delete) from staging folder to loader folder
 * - Using SPARK, consume port pairs from loader and current folder (S3)
 * - Apply business validation to produce business valid port pairs
 * - Export port pairs to current folder (S3)
 */
@Slf4j
public class StagedPortPairProcessor {

    private static final String FILE_NAME_SUFFIX = "most_recent_port_pair";
    private static final String S3A_PREFIX = "s3a://";
    private static final String REMOVE_ACTION_TYPE = "18";
    private static final String SPARK_APP_NAME = "osStageProcessor";
    private static final StorageLevel STORAGE_LEVEL = StorageLevel.MEMORY_AND_DISK_SER();

    private static final String PORT_PAIR_VIEW = "portPairs";
    private static final String MAX_DATES_VIEW = "maxDates";

    private static final String SQL_GET_MAX_REPROCESS_DATE = " select scacCode, max(TO_DATE(interchangeTimestamp)) maxDate " +
            " from " + PORT_PAIR_VIEW +
            " where actionType = '" + REMOVE_ACTION_TYPE + "' " +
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
            " where datediff(destinationPortArrivalDate, loadPortDepartureDate) <= 90";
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

    private static final String SQL_GET_INVALID_PORT_PAIRS = " select * " +
            " from " + CATEGORIZED_PORTS_VIEW +
            " where not (" +
            "  dupnum = 1 " +
            "  and voynum = 1 " +
            "  and arrnum = 1 " +
            "  and depnum = 1 " +
            "  and dupnum2 = 1 )";
    private static final String FINAL_INVALID_PORT_PAIRS_VIEW = "finalInvalidPortPairs";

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
    private final OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;
    private final S3WorkspaceService s3WorkspaceService;
    private final InformationLogger informationLogger;

    @Inject
    public StagedPortPairProcessor(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig,
            S3WorkspaceService s3WorkspaceService,
            InformationLogger informationLogger) {
        this.oceanSchedulesLoaderConfig = oceanSchedulesLoaderConfig;
        this.s3WorkspaceService = s3WorkspaceService;
        this.informationLogger = informationLogger;
    }

    /**
     * Start processing IB OS staged files for given carrier
     *
     * @param scac - Scac code of the carrier to be processed
     * @throws Exception - Exception is thrown on error
     */
    public void process(String scac) throws Exception {
        try {
            if (Strings.isNullOrEmpty(scac)) {
                throw new IllegalArgumentException("SCAC code cannot be null or empty");
            }
            informationLogger.addInfoLog("OS Stage File Processor - Started");
            final String processDate = ObjectMapperUtil.LOCAL_DATE_FORMATTER.format(LocalDateTime.now());
            final String s3WorkspaceBucket = oceanSchedulesLoaderConfig.getS3Config().getS3WorkspaceBucket();
            final String stagingFolder = oceanSchedulesLoaderConfig.getS3Config().getS3StagingPath();
            final String loaderFolder = oceanSchedulesLoaderConfig.getS3Config().getS3StagingTempPath();
            final String loaderArchiveFolder = oceanSchedulesLoaderConfig.getS3Config().getS3StagingArchivePath();
            final String currentFolder = oceanSchedulesLoaderConfig.getS3Config().getS3CurrentPath();

            final String carrierStagingFolder = concatenateByS3PathDelimiter(stagingFolder, scac);
            final String carrierLoaderFolder = concatenateByS3PathDelimiter(loaderFolder, scac);
            final String carrierLoaderArchiveFolder = concatenateByS3PathDelimiter(loaderArchiveFolder, scac);
            final String carrierCurrentFolder = concatenateByS3PathDelimiter(currentFolder, scac);

            if (!moveStagingFilesToLoader(s3WorkspaceBucket, carrierStagingFolder, s3WorkspaceBucket, carrierLoaderFolder)) {
                informationLogger.addInfoLog("OS Stage File Processor - No files to process - Completed Successfully");
                return;
            }

            validateAndSavePortPairs(s3WorkspaceBucket, carrierLoaderFolder, s3WorkspaceBucket, carrierCurrentFolder, scac, processDate);
            informationLogger.addInfoLog("OS Stage Files saved to S3 successfully");
            moveLoaderFilesToArchive(s3WorkspaceBucket, carrierLoaderFolder, s3WorkspaceBucket, carrierLoaderArchiveFolder);
            informationLogger.addInfoLog("OS Stage Files moved to archive successfully");
            informationLogger.addInfoLog("OS Stage File Processor - Completed Successfully");
        } catch (Exception e) {
            informationLogger.addWarnLog("OS Stage File Processor - Failed");
            throw e;
        }
    }

    private boolean moveStagingFilesToLoader(String sourceBucket,
            String carrierStagingFolder,
            String destinationBucket,
            String carrierLoaderFolder) {
        ObjectListing s3CarrierStagingObjects = s3WorkspaceService.getObjectListing(sourceBucket, carrierStagingFolder, null);
        if (s3CarrierStagingObjects == null || s3CarrierStagingObjects.getObjectSummaries().size() == 0) {
            String s3Location = S3A_PREFIX + concatenateByS3PathDelimiter(sourceBucket, carrierStagingFolder);
            informationLogger.addWarnLog(String.format("Could not find staging files in S3 Path %s", s3Location));
            return false;
        }

        List<S3ObjectSummary> objectSummaries = s3CarrierStagingObjects.getObjectSummaries();
        for (S3ObjectSummary objectSummary : objectSummaries) {
            String destinationKey = objectSummary.getKey().replace(carrierStagingFolder, carrierLoaderFolder);
            s3WorkspaceService.copyObject(objectSummary.getBucketName(), objectSummary.getKey(), destinationBucket, destinationKey);
            s3WorkspaceService.deleteObject(objectSummary.getBucketName(), objectSummary.getKey());
        }
        return true;
    }

    private void moveLoaderFilesToArchive(String sourceBucket,
            String carrierLoaderFolder,
            String destinationBucket,
            String carrierLoaderArchiveFolder) throws IOException {
        ObjectListing s3CarrierLoaderObjects = s3WorkspaceService.getObjectListing(sourceBucket, carrierLoaderFolder, null);
        if (s3CarrierLoaderObjects == null || s3CarrierLoaderObjects.getObjectSummaries().size() == 0) {
            String s3Location = S3A_PREFIX + concatenateByS3PathDelimiter(sourceBucket, carrierLoaderFolder);
            throw new IOException(String.format("Could not find loader files in S3 Path %s", s3Location));
        }

        List<S3ObjectSummary> objectSummaries = s3CarrierLoaderObjects.getObjectSummaries();
        for (S3ObjectSummary objectSummary : objectSummaries) {
            String destinationKey = objectSummary.getKey().replace(carrierLoaderFolder, carrierLoaderArchiveFolder);
            s3WorkspaceService.copyObject(objectSummary.getBucketName(), objectSummary.getKey(), destinationBucket, destinationKey);
            s3WorkspaceService.deleteObject(objectSummary.getBucketName(), objectSummary.getKey());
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
                informationLogger.addInfoLog(String.format("Valid Port Pairs after invalid location filter: %d", validLocations.count()));
                logDifferenceCount(maxDates, validLocations, "Filtered out port pairs with invalid locations");
                portPairs.unpersist();
                maxDates.unpersist();
                logDifferenceCount(usablePortPairs, validLocations, "Count of filtered out port pairs with invalid locations");
                logDifferenceRows(usablePortPairs, validLocations, "Filtered out port pairs with invalid locations");

                // Get port pairs within valid date range
                Dataset<Row> validDateRange = createDatasetFromSQL(sparkSession, SQL_REMOVE_INVALID_DATE_RANGES, VALID_DATES_VIEW);
                informationLogger.addInfoLog(String.format("Valid Port Pairs after invalid date range filter: %d", validDateRange.count()));
                logDifferenceCount(validLocations, validDateRange, "Filtered out port pairs with invalid date range");
                validLocations.unpersist();
                logDifferenceCount(validLocations, validDateRange, "Count of filtered out port pairs with invalid date range <= 90");
                logDifferenceRows(validLocations, validDateRange, "Filtered out port pairs with invalid date range <= 90");

                // Get port pairs that do not have the same origin and destination
                Dataset<Row> validOriginDeparture = createDatasetFromSQL(sparkSession, SQL_REMOVE_MATCHING_LOCATIONS, VALID_PORTS_VIEW);
                informationLogger.addInfoLog(String.format("Valid Port Pairs after invalid origin destination filter: %d", validOriginDeparture.count()));
                validDateRange.unpersist();
                logDifferenceCount(validOriginDeparture, validDateRange, "Filtered out port pairs with matching locations");
                logDifferenceCount(validDateRange, validOriginDeparture, "Count of filtered out port pairs with matching locations");
                logDifferenceRows(validDateRange, validOriginDeparture, "Filtered out port pairs with matching locations");

                //change of structure
                Dataset<Row> appliedBusinessRules = createDatasetFromSQL(sparkSession, SQL_APPLY_BUSINESS_RULES, CATEGORIZED_PORTS_VIEW);

                Dataset<Row> valid_pp = createDatasetFromSQL(sparkSession, SQL_GET_VALID_PORT_PAIRS, FINAL_VALID_PORT_PAIRS_VIEW);
                logDifferenceCount(appliedBusinessRules, valid_pp, "Count of filtered out invalid port pairs");

                //make queries to print why each port pair failed
                logInvalidPortPairs(sparkSession);
                logDifferenceRows(appliedBusinessRules, valid_pp, "Filtered out invalid port pairs");

                long countOfValidPortPair = valid_pp.count();
                informationLogger.addInfoLog(String.format("Found %d valid port pairs", countOfValidPortPair));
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
        conf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_AWS_CREDENTIALS_PROVIDER.getKey(), SparkConfigDefaultValues.SPARK_HADOOP_FS_S3A_AWS_CREDENTIALS_PROVIDER.
                getDefaultValue());
        conf.set(SparkConfigKeys.SPARK_SERIALIZER.getKey(), SparkConfigDefaultValues.SPARK_SERIALIZER.getDefaultValue());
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

        String newInboundPortPairFolder = createSparkPath(sourceBucket, carrierSourceFolder);
        Dataset<Row> dataset = sparkSession.read().json(newInboundPortPairFolder);
        informationLogger.addInfoLog(String.format("Port Pair Count %d from staging folder %s", dataset.count(), newInboundPortPairFolder));

        dataset = includePreviousPortPairs(destinationBucket, carrierDestinationFolder, dataset, sparkSession);

        dataset.persist(STORAGE_LEVEL);
        dataset.createOrReplaceTempView(PORT_PAIR_VIEW);
        dataset.show(1);
        informationLogger.addInfoLog(String.format("Port pair count to be validated: %d", dataset.count()));
        return dataset;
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

    private Dataset<Row> includePreviousPortPairs(String destinationBucket,
            String carrierDestinationFolder,
            Dataset<Row> stagingDataset,
            SparkSession sparkSession) {
        String previouslyProcessedPortPairFolder = getLatestPreviouslyProcessedPortPairs(destinationBucket, carrierDestinationFolder);
        if (previouslyProcessedPortPairFolder != null) {
            previouslyProcessedPortPairFolder = createSparkPath(destinationBucket, previouslyProcessedPortPairFolder);
            informationLogger.addInfoLog(String.format("Loading data from %s", previouslyProcessedPortPairFolder));
            Dataset<Row> previousDataset = sparkSession.read().json(previouslyProcessedPortPairFolder);
            informationLogger.addInfoLog(String.format("Port pair count from previous files: %s", previousDataset.count()));

            return stagingDataset.union(previousDataset);
        }
        return stagingDataset;
    }

    private Dataset<Row> createDatasetFromSQL(SparkSession sparkSession, String sqlCode, String viewName) {
        Dataset<Row> dataset = sparkSession.sql(sqlCode);
        dataset.persist(STORAGE_LEVEL);
        dataset.createOrReplaceTempView(viewName);
        dataset.show(1);
        return dataset;
    }

    private Dataset<Row> createUsablePortPairDataset(SparkSession sparkSession,
            Dataset<Row> maxDates,
            Dataset<Row> portPairs) {
        if (maxDates.count() > 0) {
            informationLogger.addInfoLog("Removing old port pairs");
            Dataset<Row> dataset = sparkSession.sql(SQL_REMOVE_OLD_DATA);
            dataset.createOrReplaceTempView(USABLE_PORT_PAIR_VIEW);
            dataset.persist(STORAGE_LEVEL);
            dataset.show(1);
            informationLogger.addInfoLog(String.format("Final usable port pair count: %d", dataset.count()));
            return dataset;
        } else {
            informationLogger.addInfoLog("Using all port pairs");
            portPairs.createOrReplaceTempView(USABLE_PORT_PAIR_VIEW);
            informationLogger.addInfoLog(String.format("Final usable port pair count: %d", portPairs.count()));
            return portPairs;
        }
    }

    private void saveToS3(Dataset<Row> dataset,
            String destinationBucket,
            String destinationFolder,
            String processDate) {

        // Changed suffix from random file name ( UUID.randomUUID().toString() )
        // to fixed file name - should eliminate the need to remove previous output files
        // since they should be overwritten
        String suffix = FILE_NAME_SUFFIX;

        String sparkOutputFilename = createOutputName(destinationFolder, processDate, suffix);
        String s3aSparkFilename = createS3Afilename(destinationBucket, sparkOutputFilename);

        int partitionCount = oceanSchedulesLoaderConfig.getSparkConfig().getOutputPartitionCount();
        Dataset sparkPortPairDataset = dataset.mapPartitions(mapPartitionToSparkPortPairSchedule, Encoders.STRING());
        JavaRDD outputDataset = sparkPortPairDataset.javaRDD().repartition(partitionCount);

        outputDataset.saveAsTextFile(s3aSparkFilename);
        //copySparkOutputToS3(destinationBucket, sparkOutputFilename, baseName, outputDataset.getNumPartitions());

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

    private void copySparkOutputToS3(String destinationBucket,
            String sparkOutputFilename,
            String baseName,
            int partitionCount) {

        for (int i = 0; i < partitionCount; i++) {
            String part = "part-" + StringUtils.leftPad(String.valueOf(i), 5, "0");
            String partPrefix = concatenateByS3PathDelimiter(sparkOutputFilename, part);
            String s3Filename = baseName + "_" + i + ".json";
            log.info("Moving for part {} in prefix {} to {}", part, partPrefix, s3Filename);
            s3WorkspaceService.copyObject(destinationBucket, partPrefix, destinationBucket, s3Filename);
            s3WorkspaceService.deleteObject(destinationBucket, partPrefix);

        }
        String successName = concatenateByS3PathDelimiter(sparkOutputFilename, "_SUCCESS");
        s3WorkspaceService.deleteObject(destinationBucket, successName);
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
            informationLogger.addInfoLog(tag + " = " + Math.abs(dataset1.count() - dataset2.count()));
        }
    }

    private void logDifferenceRows(Dataset<Row> dataset1, Dataset<Row> dataset2, String tag) {
        if (dataset1 != null && dataset2 != null) {
            //carrier id, conveyance reference number, vessel name, voyage number, load port UN Code, destination port UN Code
            Dataset<Row> filteredRows = dataset1.except(dataset2).select("carrierId", "conveyanceReferenceNumber", "vesselName", "voyageNumber",
                    "loadPortUnLocCode", "destinationPortUnLocCode");
            informationLogger.addInfoLog(tag + " -\n" + convertDatasetToString(filteredRows));
        }
    }

    private void logInvalidPortPairs(SparkSession sparkSession) {
        Dataset<Row> dataset = sparkSession.sql(SQL_DUPLICATE_VOYAGE);
        informationLogger.addInfoLog("Count of port pairs with duplicate voyages = " + dataset.count());
        informationLogger.addInfoLog("Port pairs with duplicate voyages -\n" + convertDatasetToString(dataset));

        dataset = sparkSession.sql(SQL_DUPLICATE_ARRIVAL_DATE);
        informationLogger.addInfoLog("Count of port pairs with duplicate arrival dates = " + dataset.count());
        informationLogger.addInfoLog("Port pairs with duplicate arrival dates -\n" + convertDatasetToString(dataset));

        dataset = sparkSession.sql(SQL_DUPLICATE_DEPARTURE_DATE);
        informationLogger.addInfoLog("Count of port pairs with duplicate departure dates = " + dataset.count());
        informationLogger.addInfoLog("Port pairs with duplicate departure dates -\n" + convertDatasetToString(dataset));

        dataset = sparkSession.sql(SQL_DUPLICATE_PORT_PAIR);
        informationLogger.addInfoLog("Count of duplicate Port pairs = " + dataset.count());
        informationLogger.addInfoLog("Port pairs with duplicate port pairs -\n" + convertDatasetToString(dataset));
    }

    private List<String> convertDatasetToString(Dataset<Row> dataset) {
        if (dataset != null) {
            return dataset.map(row -> row.mkString(), Encoders.STRING()).collectAsList();
        }
        return Collections.emptyList();
    }
}
