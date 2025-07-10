package com.inttra.mercury.oceanschedules.process.aggregator.service;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDBClientBuilder;
import com.amazonaws.services.dynamodbv2.model.AttributeValue;
import com.amazonaws.services.dynamodbv2.model.ScanRequest;
import com.amazonaws.services.dynamodbv2.model.ScanResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.aggregator.config.OceanSchedulesAggregatorConfig;
import com.inttra.mercury.oceanschedules.process.aggregator.util.MappingUtils;
import com.inttra.mercury.oceanschedules.process.aggregator.util.SparkUtils;
import com.inttra.mercury.oceanschedules.process.aggregator.util.s3Utils;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.model.DeltaSchedule;
import com.inttra.mercury.oceanschedules.process.aggregator.util.SparkMappingUtils;
import com.inttra.mercury.oceanschedules.process.common.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.networkservices.osprocessmaintenance.OSMaintenanceService;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.api.java.function.MapFunction;
import org.apache.spark.sql.*;
import org.apache.spark.sql.expressions.Window;
import org.apache.spark.sql.expressions.WindowSpec;
import org.apache.spark.sql.types.StructType;
import org.apache.spark.storage.StorageLevel;

import java.util.*;

@Slf4j
public class ScheduleAggregatorService {
    public static final String SPARK_PORTPAIRSCHEDULE_CREATED_DATE_FIELD = "createdDate";
    private final OceanSchedulesAggregatorConfig oceanSchedulesAggregatorConfig;
    private final OSMaintenanceService osMaintenanceService;
    private final S3WorkspaceService s3WorkspaceService;

    @Inject
    ScheduleAggregatorService(OceanSchedulesAggregatorConfig oceanSchedulesAggregatorConfig, OSMaintenanceService osMaintenanceService,
                              S3WorkspaceService s3WorkspaceService) {
        this.oceanSchedulesAggregatorConfig = oceanSchedulesAggregatorConfig;
        this.osMaintenanceService = osMaintenanceService;
        this.s3WorkspaceService = s3WorkspaceService;
    }


    private static final String ATTRIBUTE_SCAC_VALUE = ":scacValue";
    private static final ObjectMapper API_SCHEDULES_MAPPER = MappingUtils.getObjectMapper();
    private static final String DYNAMO_FILTER_EXPRESSION = "scac = :scacValue";
    private static final StructType SPARK_PORT_PAIR_STRUCT = Encoders.bean(SparkPortPairSchedule.class).schema();
    private static final String FILE_NAME_SUFFIX = "most_recent_port_pair";
    public static final int S3_FILE_NUM_PARTITIONS = 2;


    /**
     * Orchestrates the aggregation of schedules for a given SCAC and process date.
     *
     * @param scac        the SCAC code
     * @param processDate the process date in string format
     * @param metaData    the metadata associated with the process
     */
    public void processSchedules(String scac, String processDate, MetaData metaData) {
        log.info("OS Aggregator - Started");
        SparkConf conf = SparkUtils.createSparkConf(scac, oceanSchedulesAggregatorConfig);
        try (JavaSparkContext jsc = new JavaSparkContext(conf)) {
            try (SparkSession sparkSession = SparkSession.builder().sparkContext(jsc.sc()).getOrCreate()) {
                Dataset<InttraSchedule> ediSchedules = fetchEDISchedules(scac, processDate, sparkSession);
                Dataset<InttraSchedule> apiSchedules = fetchAPISchedules(scac, jsc, sparkSession);
                Dataset<Row> mergedSchedules = apiSchedules.union(ediSchedules).toDF();
                if (!mergedSchedules.isEmpty()) {
                    Dataset<InttraSchedule> mergedData = processMergedSchedules(scac, processDate, mergedSchedules,sparkSession);
                    osMaintenanceService.startOceanScheduleLoaderProcess(metaData);
                    log.info("Loader process triggered");
                    log.info("Generating full schedules");
                    Dataset<SparkPortPairSchedule> fullSchedule = generateFullScheduleWithDeduplication(scac, processDate, mergedData);
                    log.info("Generating delta schedules");
                    generateDeltaSchedules(sparkSession, scac, processDate, fullSchedule);
                    osMaintenanceService.startOceanScheduleOutboundProcess(metaData);
                    log.info("Outbound process triggered");
                } else {
                    log.warn("No Schedules to aggregate for scac {}", scac);
                }
            } catch (Exception e) {
                log.error("Exception in OS Aggregation", e);
                throw e;
            }
        }
    }

    /**
     * Deduplicates merged schedule data and writes the full schedule to S3.
     *
     * @param mergedData the merged schedule dataset
     * @param scac       the SCAC code
     * @return the deduplicated full schedule dataset
     */
    Dataset<SparkPortPairSchedule> generateFullScheduleWithDeduplication(String scac, String processDate, Dataset<InttraSchedule> mergedData) {
        WindowSpec windowSpec = Window.partitionBy("shortenedScheduleId").orderBy(functions.col("totalDuration").asc());
        Dataset<Row> withRowNum = mergedData.withColumn("row_num", functions.row_number().over(windowSpec));
        Dataset<SparkPortPairSchedule> fullSchedule = withRowNum
                .filter("row_num = 1")
                .drop("row_num")
                .as(Encoders.bean(InttraSchedule.class)).map((MapFunction<InttraSchedule, SparkPortPairSchedule>) MappingUtils::mapInttraScheduleToSparkSchedule,
                        Encoders.bean(SparkPortPairSchedule.class));
        log.info("Full Schedule count after deduplication for SCAC {} and Process Date {} is {}", scac, processDate, fullSchedule.count());
        String fullSchedulePath = s3Utils.getS3Path(oceanSchedulesAggregatorConfig.getS3Config().getS3WorkspaceBucket(), scac, processDate, oceanSchedulesAggregatorConfig.getS3Config().getCarrierFullPath());
        fullSchedule.repartition(S3_FILE_NUM_PARTITIONS).write().mode(SaveMode.Overwrite).json(fullSchedulePath);
        return fullSchedule;
    }


    /**
     * Fetches EDI schedules from S3 and maps them to InttraSchedule objects.
     *
     * @param scac         the SCAC code
     * @param processDate  the process date
     * @param sparkSession the Spark session
     * @return a dataset of InttraSchedule from EDI source
     */
    Dataset<InttraSchedule> fetchEDISchedules(String scac, String processDate, SparkSession sparkSession) {
        String ediCurrentPath = getEDICurrentPath(scac, processDate);
        log.info("Latest EDI Current Path for SCAC {} and Process Date {} is {}", scac, processDate, ediCurrentPath);
        Dataset<SparkPortPairSchedule> ediCurrentDataSet = loadEDISchedulesFromS3(sparkSession, ediCurrentPath);
        log.info("EDI DataSet Size {} ", ediCurrentDataSet.count());
        Dataset<InttraSchedule> ediInttraScheduleDataset = ediCurrentDataSet.map((MapFunction<SparkPortPairSchedule, InttraSchedule>) MappingUtils::mapSparktoInttraSchedule, Encoders.bean(InttraSchedule.class));
        ediInttraScheduleDataset.persist();
        return ediInttraScheduleDataset;
    }

    /**
     * Fetches API schedules from DynamoDB and maps them to InttraSchedule objects.
     *
     * @param scac         the SCAC code
     * @param jsc          the Java Spark context
     * @param sparkSession the Spark session
     * @return a dataset of InttraSchedule from API source
     */
    Dataset<InttraSchedule> fetchAPISchedules(String scac, JavaSparkContext jsc, SparkSession sparkSession) {
        JavaRDD<Map<String, AttributeValue>> apiSchedulesRDD = loadAPISchedules(scac, jsc);
        Dataset<InttraSchedule> apiDataset;
        if (apiSchedulesRDD.isEmpty()) {
            log.warn("API Schedule fetch from dynamo is empty for scac {}", scac);
            apiDataset = sparkSession.emptyDataset(Encoders.bean(InttraSchedule.class));
        } else {
            apiDataset = getInttraScheduleDataset(apiSchedulesRDD, sparkSession);
        }
        return apiDataset;
    }

    /**
     * Loads API schedules from DynamoDB using parallel scan.
     *
     * @param scac the SCAC code
     * @param jsc  the Java Spark context
     * @return an RDD of DynamoDB items representing API schedules
     */
    private JavaRDD<Map<String, AttributeValue>> loadAPISchedules(String scac, JavaSparkContext jsc) {
        long startTime = System.currentTimeMillis();
        log.info("Starting API Schedule fetch from dynamo");
        JavaRDD<Map<String, AttributeValue>> apiSchedulesRDD = fetchAPISchedulesDynamo(jsc, scac);
        long apiFetchTime = System.currentTimeMillis() - startTime;
        apiSchedulesRDD.persist(StorageLevel.MEMORY_AND_DISK());
        log.info("API Schedule fetch from dynamo completed in  {}", apiFetchTime);
        return apiSchedulesRDD;
    }


    /**
     * Performs a parallel scan on DynamoDB to fetch API schedules for a given SCAC.
     *
     * @param sc   the Java Spark context
     * @param scac the SCAC code
     * @return an RDD of DynamoDB items
     */
    private JavaRDD<Map<String, AttributeValue>> fetchAPISchedulesDynamo(JavaSparkContext sc, String scac) {
        final Map<String, AttributeValue> attributeValues = Map.of(ATTRIBUTE_SCAC_VALUE, new AttributeValue(scac));
        final String tableName = oceanSchedulesAggregatorConfig.getSparkConfig().getApiSchedulesTable();
        final Integer totalSegments = oceanSchedulesAggregatorConfig.getAwsConfig().getDynamoSegments();
        final String region = oceanSchedulesAggregatorConfig.getAwsConfig().getRegion();

        // Prepare the list of segments and parallelize them
        List<Integer> segments = new ArrayList<>();
        for (int i = 0; i < totalSegments; i++) {
            segments.add(i);
        }
        JavaRDD<Integer> segmentRDD = sc.parallelize(segments);
        return segmentRDD.flatMap((Integer segment) -> {
            List<Map<String, AttributeValue>> segmentResults = new ArrayList<>();
            Map<String, AttributeValue> lastEvaluatedKey = null;
            AmazonDynamoDB dynamoDBClient = null;

            try {
                dynamoDBClient = AmazonDynamoDBClientBuilder.standard().withRegion(region).build();
                do {
                    ScanRequest scanRequest = new ScanRequest()
                            .withTableName(tableName)
                            .withFilterExpression(DYNAMO_FILTER_EXPRESSION)
                            .withExpressionAttributeValues(attributeValues)
                            .withSegment(segment)
                            .withTotalSegments(totalSegments)
                            .withExclusiveStartKey(lastEvaluatedKey);

                    ScanResult scanResult = dynamoDBClient.scan(scanRequest);
                    segmentResults.addAll(scanResult.getItems());
                    lastEvaluatedKey = scanResult.getLastEvaluatedKey();
                } while (lastEvaluatedKey != null && !lastEvaluatedKey.isEmpty());
            } finally {
                if (dynamoDBClient != null) {
                    dynamoDBClient.shutdown();
                }
            }
            return segmentResults.iterator();
        });
    }

    /**
     * Converts an RDD of DynamoDB items to a Dataset of InttraSchedule objects.
     *
     * @param apiSchedulesRDD the RDD of DynamoDB items
     * @param sparkSession    the Spark session
     * @return a dataset of InttraSchedule
     */
    private Dataset<InttraSchedule> getInttraScheduleDataset(JavaRDD<Map<String, AttributeValue>> apiSchedulesRDD, SparkSession sparkSession) {
        Dataset<InttraSchedule> apiDataset;
        log.info("Flattening API Schedules Dataset");
        long startTime = System.currentTimeMillis();
        JavaRDD<InttraSchedule> flattenedRDD = apiSchedulesRDD.flatMap(item -> {
            String scheduleJson = item.get("scheduleJson").getS();
            // Parse the JSON array string into a list of InttraSchedule
            List<InttraSchedule> inttraScheduleList = API_SCHEDULES_MAPPER.readValue(scheduleJson, API_SCHEDULES_MAPPER.getTypeFactory().constructCollectionType(List.class, InttraSchedule.class));
            return inttraScheduleList.iterator();
        });

        log.info("Flattened API Schedules RDD  Count before De-duplication : {} . Time taken : {} milliseconds ", flattenedRDD.count(), (System.currentTimeMillis() - startTime));
        apiDataset = sparkSession.createDataset(flattenedRDD.rdd(), Encoders.bean(InttraSchedule.class));
        apiDataset= apiDataset.dropDuplicates();
        log.info("API Schedules  Count after De-duplication:  {} . Time taken : {} milliseconds ", apiDataset.count(), (System.currentTimeMillis() - startTime));
        apiDataset.persist();
        return apiDataset;
    }

    /**
     * Processes merged EDI and API schedules, resolving conflicts and writing the result to S3.
     *
     * @param scac            the SCAC code
     * @param processDate     the process date
     * @param joinedSchedules the merged schedules dataset
     * @param sparkSession
     * @return the final merged dataset as InttraSchedule
     */
    Dataset<InttraSchedule> processMergedSchedules(String scac, String processDate, Dataset<Row> joinedSchedules, SparkSession sparkSession) {
        log.info("------ Joined EDI  and API Schedules count -----------------------{}", joinedSchedules.count());
        // Filter groups with conflicts (count > 1)
        Dataset<Row> conflictingGroups = joinedSchedules
                .groupBy("scac", "vesselName", "voyageNumber", "originUnloc", "destinationUnloc")
                .agg(functions.count("*").alias("count")).toDF().filter("count > 1");


        // Join the original dataset(EDI+API Schedules raw Dataset) with the conflicting groups to get conflicting rows
        Dataset<Row> conflictingRows = joinedSchedules
                .join(conflictingGroups, joinedSchedules.col("scac").equalTo(conflictingGroups.col("scac"))
                        .and(joinedSchedules.col("vesselName").equalTo(conflictingGroups.col("vesselName")))
                        .and(joinedSchedules.col("voyageNumber").equalTo(conflictingGroups.col("voyageNumber")))
                        .and(joinedSchedules.col("originUnloc").equalTo(conflictingGroups.col("originUnloc")))
                        .and(joinedSchedules.col("destinationUnloc").equalTo(conflictingGroups.col("destinationUnloc"))))
                .select(joinedSchedules.col("*"));

        // Filter the conflicting rows to keep only those where apiSchedule is true
        Dataset<Row> filteredConflictingRows = conflictingRows.filter("scheduleSource = 'API'");
        // Get the non-conflicting rows
        Dataset<Row> nonConflictingRows = joinedSchedules.except(conflictingRows);
        // Union the filtered conflicting rows with the non-conflicting rows
        Dataset<InttraSchedule> finalDataset = filteredConflictingRows.union(nonConflictingRows).as(Encoders.bean(InttraSchedule.class));
        Dataset<Row> formattedDataset = SparkMappingUtils.formatInttraScheduleDates(sparkSession, finalDataset);
        log.info("------ Final  Dataset Count-----------------------{}", formattedDataset.count());
        String mergedSchedulesPath = s3Utils.getS3Path(oceanSchedulesAggregatorConfig.getS3Config().getS3WorkspaceBucket(),scac, processDate, oceanSchedulesAggregatorConfig.getS3Config().getMergedSchedulesPath());
        formattedDataset.repartition(S3_FILE_NUM_PARTITIONS).write().mode(SaveMode.Overwrite).json(mergedSchedulesPath);
        log.info("Merged Schedules written to path {} ", mergedSchedulesPath);
        return finalDataset;
    }




    /**
     * Constructs the S3 path for current EDI schedules.
     *
     * @param scac        the SCAC code
     * @param processDate the process date
     * @return the S3 path as a string
     */
    private String getEDICurrentPath(String scac, String processDate) {
        String s3WorkspaceBucket = oceanSchedulesAggregatorConfig.getS3Config().getS3WorkspaceBucket();
        String carrierCurrentPath = oceanSchedulesAggregatorConfig.getS3Config().getCarrierCurrentPath();
        String baseCurrentPath = carrierCurrentPath + "/" + scac + "/";
        List<String> subFolders = s3WorkspaceService.listSubFolders(s3WorkspaceBucket, baseCurrentPath);
        if (subFolders != null && !subFolders.isEmpty()) {
            String latestDate = s3Utils.getLatestDateFolder(subFolders, processDate, false);
            if (latestDate != null) {
                String latestPath = s3WorkspaceBucket + "/" + carrierCurrentPath + "/" + scac + "/" + latestDate;
                log.info(" Found EDI Schedules current path {} ", latestPath);
                return latestPath;
            }
        }
        log.info("No EDI schedules current path found for scac {} ", scac);
        return "";
    }


    /**
     * Loads EDI schedules from S3 as a dataset of SparkPortPairSchedule.
     *
     * @param sparkSession   the Spark session
     * @param ediCurrentPath the S3 path for EDI schedules
     * @return a dataset of SparkPortPairSchedule
     */
    private Dataset<SparkPortPairSchedule> loadEDISchedulesFromS3(SparkSession sparkSession, String ediCurrentPath) {
        if (StringUtils.isNotEmpty(ediCurrentPath)) {
            String s3Path = "s3a://" + ediCurrentPath + "/*";
            try {
                Dataset<Row> currentPortPairs = sparkSession.read().schema(SPARK_PORT_PAIR_STRUCT).json(s3Path);
                return currentPortPairs.as(Encoders.bean(SparkPortPairSchedule.class));
            } catch (Exception ae) {
                if (ae instanceof AnalysisException) {
                    return sparkSession.emptyDataset(Encoders.bean(SparkPortPairSchedule.class));
                }
                log.error("Failed to fetch EDI schedules from path {} . Exception {} ", ediCurrentPath, ae.getMessage());
                throw ae;
            }
        }
        return sparkSession.emptyDataset(Encoders.bean(SparkPortPairSchedule.class));
    }


    /**
     * Loads full schedules from S3 as a dataset of SparkPortPairSchedule.
     *
     * @param sparkSession the Spark session
     * @param path         the S3 path for full schedules
     * @return a dataset of SparkPortPairSchedule
     */
    Dataset<SparkPortPairSchedule> loadFullSchedulesFromS3(SparkSession sparkSession, String path) {
        String s3Path = path + "/*";
        try {
            Dataset<Row> fullSchedule = sparkSession.read().schema(SPARK_PORT_PAIR_STRUCT).json(s3Path);
            return fullSchedule.as(Encoders.bean(SparkPortPairSchedule.class));
        } catch (Exception ae) {
            if (ae instanceof AnalysisException) {
                return sparkSession.emptyDataset(Encoders.bean(SparkPortPairSchedule.class));
            }
            log.error("Failed to fetch Full schedules from path {} . Exception {} ", path, ae.getMessage());
            throw ae;
        }
    }

    /**
     * Generates delta schedules by comparing current and previous port pair schedules.
     *
     * @param sparkSession    the Spark session
     * @param scac            the SCAC code
     * @param currentPortPair the current port pair schedule dataset
     */
    public void generateDeltaSchedules(SparkSession sparkSession, String scac, String processDate, Dataset<SparkPortPairSchedule> currentPortPair) {

        Dataset<SparkPortPairSchedule> previousPortPair = getPreviousFullSchedule(sparkSession, scac, processDate);
        log.info("Previous Port Pair Schedule count for SCAC {} and Process Date {} is {}", scac, processDate, previousPortPair.count());
        Dataset<DeltaSchedule> deltaSchedules;
        if (previousPortPair == null || previousPortPair.isEmpty()) {
            log.info("No previous schedule found for SCAC: {} and Process Date: {}", scac, processDate);
            deltaSchedules = currentPortPair.withColumn("deltaFlag", functions.lit("I")).as(Encoders.bean(DeltaSchedule.class));
        } else {
            // Add version column to each dataset
            Dataset<Row> currentWithVers = currentPortPair.withColumn("vers", functions.lit(1));
            Dataset<Row> previousWithVers = previousPortPair.withColumn("vers", functions.lit(2));

            // Union both datasets
            Dataset<Row> previousAndCurrent = currentWithVers.unionByName(previousWithVers);

            // Define partition columns
            String[] partitionCols = new String[]{
                    /*"carrierId",*/ "vesselName", "voyageNumber", "loadPortLocationId", "destinationPortLocationId",
                    "loadPortDepartureDate", "destinationPortArrivalDate", "lloydsNumber", "loadPortType", "destinationPortType"
            };

            // Window for curdata/prvdata
            WindowSpec groupWindow = Window.partitionBy("carrierId", partitionCols);

            // Window for curkey/prvkey and row number
            WindowSpec hashWindow = Window.partitionBy("hashString").orderBy(functions.col("vers"));

            // Calculate curdata and prvdata
            Dataset<Row> withAggs = previousAndCurrent
                    .withColumn("curdata", functions.sum(functions.when(functions.col("vers").equalTo(1), 1).otherwise(0)).over(groupWindow))
                    .withColumn("prvdata", functions.sum(functions.when(functions.col("vers").equalTo(2), 1).otherwise(0)).over(groupWindow))
                    .withColumn("curkey", functions.sum(functions.when(functions.col("vers").equalTo(1), 1).otherwise(0)).over(Window.partitionBy("hashString")))
                    .withColumn("prvkey", functions.sum(functions.when(functions.col("vers").equalTo(2), 1).otherwise(0)).over(Window.partitionBy("hashString")))
                    .withColumn("rnum", functions.row_number().over(hashWindow));

            // Filter to only changed records and first row per hashString
            Dataset<Row> filtered = withAggs.filter(functions.col("curdata").notEqual(functions.col("prvdata"))
                    .and(functions.col("rnum").equalTo(1)));

            // Add deltaFlag column
            Dataset<Row> withDeltaFlag = filtered.withColumn("deltaFlag",
                    functions.when(functions.col("curkey").equalTo(functions.col("prvkey")), functions.lit("U"))
                            .when(functions.col("curkey").gt(functions.col("prvkey")), functions.lit("I"))
                            .when(functions.col("prvkey").gt(functions.col("curkey")), functions.lit("D"))
            );

            // Select only the required columns (as in the original SQL)
            deltaSchedules = withDeltaFlag.select(
                    functions.col("shortenedScheduleId"),
                    functions.col("hashString"),
                    functions.col("interchangeTimestamp"),
                    functions.col("actionType"),
                    functions.col("documentTimestamp"),
                    functions.col("scacCode"),
                    functions.col("networkParticipantId"),
                    functions.col("carrierId"),
                    functions.col("companyName"),
                    functions.col("conveyanceReferenceNumber"),
                    functions.col("vesselOwner"),
                    functions.col("lloydsNumber"),
                    functions.col("vesselName"),
                    functions.col("voyageNumber"),
                    functions.col("alternateVoyageNumber"),
                    functions.col("serviceName"),
                    functions.col("loadPortType"),
                    functions.col("loadPortUnLocCode"),
                    functions.col("loadPortLocationId"),
                    functions.col("loadPortName"),
                    functions.col("loadPortDepartureDate"),
                    functions.col("loadPortActualDepartureIndicator"),
                    functions.col("loadPortArrivalDate"),
                    functions.col("loadPortActualArrivalIndicator"),
                    functions.col("destinationPortType"),
                    functions.col("destinationPortUnLocCode"),
                    functions.col("destinationPortLocationId"),
                    functions.col("destinationPortName"),
                    functions.col("destinationPortDepartureDate"),
                    functions.col("destinationPortActualDepartureIndicator"),
                    functions.col("destinationPortArrivalDate"),
                    functions.col("destinationPortActualArrivalIndicator"),
                    functions.col("validLloydsNumber"),
                    functions.col("allowsRORO"),
                    functions.col("allowsBreakbulk"),
                    functions.col(SPARK_PORTPAIRSCHEDULE_CREATED_DATE_FIELD),
                    functions.col("deltaFlag")
            ).as(Encoders.bean(DeltaSchedule.class));
        }
        log.info("Delta Schedules count for SCAC {} and Process Date {} is {}", scac, processDate, deltaSchedules.count());
        String deltaSchedulePath = s3Utils.getS3Path(oceanSchedulesAggregatorConfig.getS3Config().getS3WorkspaceBucket(), scac, processDate, oceanSchedulesAggregatorConfig.getS3Config().getCarrierDeltaPath());
        deltaSchedules.repartition(S3_FILE_NUM_PARTITIONS).write().mode(SaveMode.Overwrite).json(deltaSchedulePath);
        log.info("Delta Schedules written to path {} ", deltaSchedulePath);
    }

    private Dataset<SparkPortPairSchedule> getPreviousFullSchedule(SparkSession sparkSession, String scac, String processDate) {
        Optional<String> previousFullSchedulePath = getPreviousFullSchedulePath(scac, processDate);
        Dataset<SparkPortPairSchedule> previousPortPair = null;
        if (previousFullSchedulePath.isPresent()) {
            previousPortPair = loadFullSchedulesFromS3(sparkSession, previousFullSchedulePath.get());
        }

        return previousPortPair;
    }

    /**
     * Retrieves the path to the previous full schedule in S3 for a given SCAC and process date.
     * This method lists all subfolders in the S3 bucket under the specified SCAC and path,
     * excluding the current process date. It then sorts the remaining subfolders to find
     * the most recent previous date and constructs the S3 path for the full schedule.
     *
     * @param scac        the SCAC code
     * @param processDate the current process date
     * @return an Optional containing the S3 path to the previous full schedule, or an empty Optional if no previous schedule exists
     */
    private Optional<String> getPreviousFullSchedulePath(String scac, String processDate) {
        List<String> subFolders = s3WorkspaceService.listSubFolders(oceanSchedulesAggregatorConfig.getS3Config().getS3WorkspaceBucket(),
                oceanSchedulesAggregatorConfig.getS3Config().getCarrierFullPath() + "/" + scac + "/");
        if (subFolders != null && !subFolders.isEmpty()) {
            String previousFullScheduleFolder = s3Utils.getLatestDateFolder(subFolders, processDate, true);
            if (previousFullScheduleFolder != null) {
                String previousFullSchedulePath = s3Utils.getS3PathForFolder(oceanSchedulesAggregatorConfig.getS3Config().getS3WorkspaceBucket(), oceanSchedulesAggregatorConfig.getS3Config().getCarrierFullPath() + "/" + scac + "/" + previousFullScheduleFolder);
                log.info("Previous full schedule path found for SCAC: {} and Process Date: {} is {}", scac, processDate, previousFullSchedulePath);
                return Optional.of(previousFullSchedulePath);
            }
        }
        log.info("Previous Full Schedule Path not found for SCAC: {} and Process Date: {}", scac, processDate);
        return Optional.empty();
    }
}
