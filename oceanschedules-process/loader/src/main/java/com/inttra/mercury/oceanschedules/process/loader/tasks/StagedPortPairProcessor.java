package com.inttra.mercury.oceanschedules.process.loader.tasks;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.loader.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedules.process.loader.model.SparkPortPairSchedule;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.api.java.function.MapFunction;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Encoders;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.storage.StorageLevel;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * This class will manage the processing of staged port pairs
 * - Using SPARK, consume port pairs from staging folder (S3)
 * - Apply business validation to produce business valid port pairs
 * - Dave port pairs to S3
 */
@Slf4j
public class StagedPortPairProcessor {

    private final static String S3A_PREFIX = "s3a://";
    private final static String REMOVE_ACTION_TYPE = "18";
    private final static String SPARK_APP_NAME = "osStageProcessor";
    private final static ObjectMapper OBJECT_MAPPER = ObjectMapperUtil.defaultMapper();
    private final static StorageLevel STORAGE_LEVEL = StorageLevel.MEMORY_AND_DISK_SER();
    private final static double DATASET_ROW_LIMIT = 500000;

    private final static String PORT_PAIR_VIEW = "portPairs";
    private final static String MAX_DATES_VIEW = "maxDates";

    private final static String SQL_GET_MAX_REPROCESS_DATE = " select scacCode, max(TO_DATE(interchangeTimestamp)) maxDate " +
            " from " + PORT_PAIR_VIEW +
            " where actionType = '" + REMOVE_ACTION_TYPE + "' " +
            " group by scacCode";
    private final static String SQL_REMOVE_OLD_DATA = " select pp.* " +
            " from " + PORT_PAIR_VIEW + " pp, " + MAX_DATES_VIEW + " md" +
            " where TO_DATE(pp.interchangeTimestamp) >= md.maxDate and pp.scacCode = md.scacCode";
    private final static String USABLE_PORT_PAIR_VIEW = "usablePortPairs";

    private final static String SQL_REMOVE_INVALID_LOCATIONS = " select * " +
            " from " + USABLE_PORT_PAIR_VIEW +
            " where loadPortLocationId is not null " +
            " and destinationPortLocationId is not null";
    private final static String VALID_LOCATIONS_VIEW = "validLocations";

    private final static String SQL_REMOVE_INVALID_DATE_RANGES = " select * " +
            " from " + VALID_LOCATIONS_VIEW +
            " where datediff(destinationPortArrivalDate, loadPortDepartureDate) <= 90";
    private final static String VALID_DATES_VIEW = "validDates";

    private final static String SQL_REMOVE_MATCHING_LOCATIONS = " select * " +
            " from " + VALID_DATES_VIEW +
            " where loadPortUnLocCode != destinationPortUnLocCode";
    private final static String VALID_PORTS_VIEW  = "validPorts";

    private final static String SQL_APPLY_BUSINESS_RULES =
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
    private final static String CATEGORIZED_PORTS_VIEW  = "categorizedPortPairs";

    private final static String SQL_GET_VALID_PORT_PAIRS = " select * " +
            " from " + CATEGORIZED_PORTS_VIEW +
            " where dupnum = 1 " +
            " and voynum = 1 " +
            " and arrnum = 1 " +
            " and depnum = 1 " +
            " and dupnum2 = 1";
    private final static String FINAL_VALID_PORT_PAIRS_VIEW  = "finalValidPortPairs";

    private final static String SQL_GET_INVALID_PORT_PAIRS = " select * " +
            " from " + CATEGORIZED_PORTS_VIEW +
            " where not (" +
            "  dupnum = 1 " +
            "  and voynum = 1 " +
            "  and arrnum = 1 " +
            "  and depnum = 1 " +
            "  and dupnum2 = 1 )";
    private final static String FINAL_INVALID_PORT_PAIRS_VIEW  = "finalInvalidPortPairs";

    private final MapFunction sparkPortPairScheduleMap = (MapFunction<Row, SparkPortPairSchedule>) row -> {
        return new SparkPortPairSchedule(
                row.getAs("scheduleId"),
                row.getAs("shortenedScheduleId"),
                row.getAs("interchangeTimestamp"),
                row.getAs("actionType"),
                row.getAs("documentTimestamp"),
                row.getAs("scacCode"),
                row.getAs("networkParticipantId"),
                row.getAs("carrierId"),
                row.getAs("conveyanceReferenceNumber"),
                row.getAs("vesselOwner"),
                row.getAs("lloydsNumber"),
                row.getAs("vesselName"),
                row.getAs("voyageNumber"),
                row.getAs("alternateVoyageNumber"),
                row.getAs("serviceName"),
                row.getAs("loadPortType"),
                row.getAs("loadPortUnLocCode"),
                row.getAs("loadPortLocationId"),
                row.getAs("loadPortName"),
                row.getAs("loadPortDepartureDate"),
                row.getAs("loadPortActualDepartureIndicator"),
                row.getAs("loadPortArrivalDate"),
                row.getAs("loadPortActualArrivalIndicator"),
                row.getAs("destinationPortType"),
                row.getAs("destinationPortUnLocCode"),
                row.getAs("destinationPortLocationId"),
                row.getAs("destinationPortName"),
                row.getAs("destinationPortDepartureDate"),
                row.getAs("destinationPortActualDepartureIndicator"),
                row.getAs("destinationPortArrivalDate"),
                row.getAs("destinationPortActualArrivalIndicator"));
    };


    private final OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;
    private final S3WorkspaceService s3WorkspaceService;


    @Inject
    public StagedPortPairProcessor(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig,
                                   S3WorkspaceService s3WorkspaceService) {
        this.oceanSchedulesLoaderConfig = oceanSchedulesLoaderConfig;
        this.s3WorkspaceService = s3WorkspaceService;
    }

    /**
     * Start processing IB OS staged files for given carrier
     * @param scacCode - Scac code of the carrier to be processed
     * @throws Exception - Exception is thrown on error
     */
    public void process(String scacCode) throws Exception {
        try {
            LocalDateTime now = LocalDateTime.now();
            log.info("OS Stage File Processor - Started");
            final String processDate = ObjectMapperUtil.LOCAL_DATE_FORMATTER.format(now);
            final String s3WorkspaceBucket = validateInput(
                    "OceanSchedulesLoaderConfig",
                    "S3WorkspaceBucket",
                    oceanSchedulesLoaderConfig.getS3Config().getS3WorkspaceBucket());
            final String stagingFolder = validateInput(
                    "OceanSchedulesLoaderConfig",
                    "S3StagingPath",
                    oceanSchedulesLoaderConfig.getS3Config().getS3StagingPath());
            final String currentFolder = validateInput(
                    "OceanSchedulesLoaderConfig",
                    "S3CurrentPath",
                    oceanSchedulesLoaderConfig.getS3Config().getS3CurrentPath());
            processS3CarrierStagingFolders(s3WorkspaceBucket, stagingFolder, scacCode, s3WorkspaceBucket, currentFolder, processDate);
            log.info("OS Stage File Processor - Completed Successfully");
        } catch (Exception e) {
            log.warn("OS Stage File Processor - Failed");
            throw e;
        }
    }

    private String validateInput(String className, String fieldName, String value) {
        if (Strings.isNullOrEmpty(value)) {
            throw new IllegalArgumentException(fieldName + " is a required element from " + className);
        }
        return value;
    }

    private void processS3CarrierStagingFolders(String sourceBucket,
                                                String stagingFolder,
                                                String scacCode,
                                                String destinationBucket,
                                                String destinationFolder,
                                                String processDate) throws Exception {

        String carrierStagingFolder = stagingFolder;
        if (!carrierStagingFolder.endsWith(S3WorkspaceService.S3_PATH_DELIMITER)) {
            carrierStagingFolder += S3WorkspaceService.S3_PATH_DELIMITER;
        }
        carrierStagingFolder += scacCode;

        List<String> s3CarrierStagingFoder = s3WorkspaceService.listSubFolders(sourceBucket, carrierStagingFolder);
        if (s3CarrierStagingFoder == null || s3CarrierStagingFoder.size() == 0) {
            log.warn("Could not find staging files to process for carrier {} in S3 folder {}",
                    scacCode, "s3://" + sourceBucket + "/" + carrierStagingFolder);
            return;
        }

        createStagingToCurrentPortPairs(sourceBucket, carrierStagingFolder, scacCode, destinationBucket, destinationFolder, processDate);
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

        // Non yaml configurable
        conf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_AWS_CREDENTIALS_PROVIDER.getKey(), SparkConfigDefaultValues.SPARK_HADOOP_FS_S3A_AWS_CREDENTIALS_PROVIDER.getDefaultValue());
        conf.set(SparkConfigKeys.SPARK_SERIALIZER.getKey(), SparkConfigDefaultValues.SPARK_SERIALIZER.getDefaultValue());
        conf.registerKryoClasses(new Class[]{SparkPortPairSchedule.class});
        return conf;
    }

    private String removeLastS3PathDelimiter(String value) {
        if (!Strings.isNullOrEmpty(value) && value.endsWith(S3WorkspaceService.S3_PATH_DELIMITER )) {
            return value.substring(0,value.length()-1);
        } else {
            return value;
        }
    }

    private JavaRDD<SparkPortPairSchedule> createPortPairJavaRDDFromS3(String sourceBucket,
                                                                       String s3CarrierStagingFolder,
                                                                       JavaSparkContext javaSparkContext) throws Exception {
        String sourceFolder = S3A_PREFIX +
                removeLastS3PathDelimiter(sourceBucket) +
                S3WorkspaceService.S3_PATH_DELIMITER +
                removeLastS3PathDelimiter(s3CarrierStagingFolder) +
                S3WorkspaceService.S3_PATH_DELIMITER +
                "*" +
                S3WorkspaceService.S3_PATH_DELIMITER;
        return javaSparkContext.textFile(sourceFolder).flatMap(line -> {
            List<SparkPortPairSchedule> objectList = OBJECT_MAPPER.readValue(line, OBJECT_MAPPER.getTypeFactory().constructCollectionType(List.class, SparkPortPairSchedule.class));
            return objectList.iterator();
        });
    }

    private Dataset<Row> createPortPairDatasetFromJavaRDD(SparkSession sparkSession,
                                                          JavaRDD<SparkPortPairSchedule> javaRDD) throws Exception {
        Dataset<Row> dataset = sparkSession.createDataFrame(javaRDD, SparkPortPairSchedule.class);
        dataset.persist(STORAGE_LEVEL);
        dataset.createOrReplaceTempView(PORT_PAIR_VIEW);
        dataset.show(1);
        return dataset;
    }

    private Dataset<Row> createDatasetFromSQL(SparkSession sparkSession, String sqlCode, String viewName) throws Exception {
        Dataset<Row> dataset = sparkSession.sql(sqlCode);
        dataset.persist(STORAGE_LEVEL);
        dataset.createOrReplaceTempView(viewName);
        dataset.show(1);
        return dataset;
    }

    private void createUsablePortPairDataset(SparkSession sparkSession,
                                                     Dataset<Row> maxDates,
                                                     Dataset<Row> portPairs) throws Exception {
        if (maxDates.count() > 0) {
            log.info("Removing old port pairs");
            Dataset<Row> dataset = sparkSession.sql(SQL_REMOVE_OLD_DATA);
            dataset.createOrReplaceTempView(USABLE_PORT_PAIR_VIEW);
            dataset.persist(STORAGE_LEVEL);
            dataset.show(1);
        } else {
            log.info("Using all port pairs");
            portPairs.createOrReplaceTempView(USABLE_PORT_PAIR_VIEW);
        }
    }

    private void createStagingToCurrentPortPairs(String sourceBucket,
                                                 String s3CarrierStagingFolder,
                                                 String scacCode,
                                                 String destinationBucket,
                                                 String destinationFolder,
                                                 String processDate) throws Exception {
        log.info("Converting staged port pairs to current port pair for Carrier {}", scacCode);
        SparkConf conf = createSparkConf(scacCode);
        try (JavaSparkContext jsc = new JavaSparkContext(conf)) {
            JavaRDD<SparkPortPairSchedule> portPairFile = createPortPairJavaRDDFromS3(sourceBucket, s3CarrierStagingFolder, jsc);

            try (SparkSession ss = SparkSession.builder().sparkContext(jsc.sc()).getOrCreate()) {

                // Convert JavaRDD to Dataset
                Dataset<Row> portPairs = createPortPairDatasetFromJavaRDD(ss, portPairFile);

                Dataset<Row> maxDates = createDatasetFromSQL(ss, SQL_GET_MAX_REPROCESS_DATE, MAX_DATES_VIEW);

                // Get port pairs to be used in this process.
                createUsablePortPairDataset(ss, maxDates, portPairs);

                // Get port pairs with valid location ID (not null)
                createDatasetFromSQL(ss, SQL_REMOVE_INVALID_LOCATIONS, VALID_LOCATIONS_VIEW);

                // Get port pairs within valid date range
                createDatasetFromSQL(ss, SQL_REMOVE_INVALID_DATE_RANGES,VALID_DATES_VIEW);

                // Get port pairs that do not have the same origin and destination
                createDatasetFromSQL(ss,SQL_REMOVE_MATCHING_LOCATIONS, VALID_PORTS_VIEW);

                createDatasetFromSQL(ss, SQL_APPLY_BUSINESS_RULES, CATEGORIZED_PORTS_VIEW);

                Dataset<Row> valid_pp = createDatasetFromSQL(ss, SQL_GET_VALID_PORT_PAIRS, FINAL_VALID_PORT_PAIRS_VIEW);
                long countOfValidPortPair = valid_pp.count();
                log.info("Found {} valid port pairs", countOfValidPortPair);
                saveToS3(valid_pp, destinationBucket, destinationFolder, scacCode, processDate);

                Dataset<Row> invalid_pp = createDatasetFromSQL(ss, SQL_GET_INVALID_PORT_PAIRS, FINAL_INVALID_PORT_PAIRS_VIEW);
                long countOfInvalidPortPair = invalid_pp.count();
                log.info("Found {} invalid port pairs", countOfInvalidPortPair);
            }
        }
    }

    private void saveToS3(Dataset<Row> dataset,
                          String destinationBucket,
                          String destinationFolder,
                          String scac,
                          String processDate) {

        String baseName = createOutputName(destinationFolder, scac, processDate, UUID.randomUUID().toString());
        String sparkOutputFilename = baseName + "_tmp";
        String s3Filename = baseName + ".json";
        String s3aSparkFilename = createS3Afilename(destinationBucket, sparkOutputFilename);

        Dataset<SparkPortPairSchedule> saprkPortPairDataset = dataset.map(sparkPortPairScheduleMap, Encoders.kryo(SparkPortPairSchedule.class));
        saprkPortPairDataset.repartition(1).rdd().saveAsTextFile(s3aSparkFilename);
        copySparkOutputToS3(destinationBucket, sparkOutputFilename, s3Filename);
    }

    private String createOutputName(String destinationFolder,
                                    String scac,
                                    String processDate,
                                    String suffix) {
        return removeLastS3PathDelimiter(destinationFolder)
                + S3WorkspaceService.S3_PATH_DELIMITER
                + scac
                + S3WorkspaceService.S3_PATH_DELIMITER
                + processDate
                + S3WorkspaceService.S3_PATH_DELIMITER
                + suffix;
    }

    private String createS3Afilename(String destinationBucket,
                                     String filename) {
        return S3A_PREFIX + concatenateByS3PathDelimiter(destinationBucket, filename);
    }

    private void copySparkOutputToS3(String destinationBucket,
                                     String sparkOutputFilename,
                                     String s3Filename) {

        String partName = concatenateByS3PathDelimiter(sparkOutputFilename, "part-00000");
        String successName = concatenateByS3PathDelimiter(sparkOutputFilename,"_SUCCESS");

        s3WorkspaceService.copyObject(destinationBucket, partName, destinationBucket, s3Filename);
        s3WorkspaceService.deleteObject(destinationBucket, partName);
        s3WorkspaceService.deleteObject(destinationBucket, successName);
    }

    private String concatenateByS3PathDelimiter(String folder,
                                                String filename) {
        return removeLastS3PathDelimiter(folder)
                + S3WorkspaceService.S3_PATH_DELIMITER
                + filename;
    }

}
