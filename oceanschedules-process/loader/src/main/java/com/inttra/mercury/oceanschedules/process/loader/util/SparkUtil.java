package com.inttra.mercury.oceanschedules.process.loader.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.google.common.base.Strings;
import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.spark.SparkConfigDefaultValues;
import com.inttra.mercury.oceanschedules.process.common.spark.SparkConfigKeys;
import com.inttra.mercury.oceanschedules.process.loader.config.ElasticSearchConfig;
import com.inttra.mercury.oceanschedules.process.loader.config.SparkConfig;
import com.inttra.mercury.oceanschedules.process.loader.exception.OSLoaderException;
import com.inttra.mercury.oceanschedules.process.loader.model.ElasticSearchOSRecord;
import com.inttra.mercury.oceanschedules.process.loader.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.process.loader.model.ServicesTransshipmentPort;
import static com.inttra.mercury.oceanschedules.process.loader.util.OceanSchedulesLoaderSql.ALL_SERVICE_TS_PORT_VIEW;
import static com.inttra.mercury.oceanschedules.process.loader.util.OceanSchedulesLoaderSql.CARRIER_ID_FIELD_NAME;
import static com.inttra.mercury.oceanschedules.process.loader.util.OceanSchedulesLoaderSql.CARRIER_SERVICE_TS_PORT_VIEW;
import static com.inttra.mercury.oceanschedules.process.loader.util.OceanSchedulesLoaderSql.DESTINATION_LEGS_VIEW;
import static com.inttra.mercury.oceanschedules.process.loader.util.OceanSchedulesLoaderSql.DIRECT_WITH_TS_VIEW;
import static com.inttra.mercury.oceanschedules.process.loader.util.OceanSchedulesLoaderSql.PORT_PAIRS_WITH_LEGS_VIEW;
import static com.inttra.mercury.oceanschedules.process.loader.util.OceanSchedulesLoaderSql.PORT_PAIR_VIEW;
import static com.inttra.mercury.oceanschedules.process.loader.util.OceanSchedulesLoaderSql.POTENTIAL_TS_VIEW;
import static com.inttra.mercury.oceanschedules.process.loader.util.OceanSchedulesLoaderSql.SERVICE_LOAD_PORT_VIEW;
import static com.inttra.mercury.oceanschedules.process.loader.util.OceanSchedulesLoaderSql.SQL_CODE;
import static com.inttra.mercury.oceanschedules.process.loader.util.OceanSchedulesLoaderSql.VALID_TS_VIEW;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import lombok.extern.slf4j.Slf4j;
import org.apache.arrow.vector.types.pojo.ArrowType;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.api.java.function.Function;
import org.apache.spark.api.java.function.MapFunction;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Encoders;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.types.StructType;
import org.apache.spark.storage.StorageLevel;

/**
 * Provides method to create dataset associated with OS Loader
 */
@Slf4j
public class SparkUtil {

    private static final int minESWriteRetryTime = 55;
    private static final int maxESWriteRetryTime = 75;

    private static final ObjectMapper MAPPER = new ObjectMapper().setPropertyNamingStrategy(
            PropertyNamingStrategy.SNAKE_CASE);

    private static final String SERIVCE_TRANSSHIPMENT_DELIMITER = "\t";

    private static final StorageLevel STORAGE_LEVEL = StorageLevel.MEMORY_AND_DISK_SER();
    private static final StructType SPARK_PORT_PAIR_STRUCT = Encoders.bean(SparkPortPairSchedule.class).schema();

    private static final String ES_SCHEDULE_DATE_FORMAT = "yyyy-MM-dd HH:mm:ss.S";

    private static final DateTimeFormatter ES_SCHEDULE_DATE_FORMATTER = DateTimeFormatter.ofPattern(ES_SCHEDULE_DATE_FORMAT);

    private static final String INTTRA_SCHEDULE_DATE_FORMAT= "yyyy-MM-dd HH:mm:ss";
    public static final String UNSPECIFIED = "unspecified";

    private static final DateTimeFormatter INTTRA_SCHEDULE_DATE_FORMATTER = DateTimeFormatter.ofPattern(INTTRA_SCHEDULE_DATE_FORMAT);

    //TODO: remove descriptions fields (those with empty values - "") if there is no impact to OS API
    private static final MapFunction directPortPairOnlyMap = (MapFunction<Row, InttraSchedule>) row -> {

        InttraSchedule inttraSchedule = new InttraSchedule();
        inttraSchedule.setScac(Objects.toString(row.getAs("scacCode")));
        inttraSchedule.setCarrierId(row.getAs("carrierId"));
        inttraSchedule.setCarrierName(Objects.toString(row.getAs("companyName")));
        inttraSchedule.setServiceName(row.getAs("serviceName"));
        inttraSchedule.setVesselName(row.getAs("vesselName"));
        inttraSchedule.setVoyageNumber(row.getAs("voyageNumber"));
        inttraSchedule.setImoNumber(row.getAs("lloydsNumber"));
        inttraSchedule.setOriginUnloc(row.getAs("loadPortUnLocCode"));
        inttraSchedule.setDestinationUnloc(row.getAs("destinationPortUnLocCode"));
        inttraSchedule.setOriginDepartureDate(LocalDateTime.parse(row.getAs("loadPortDepartureDate") + ".0", ES_SCHEDULE_DATE_FORMATTER).format(INTTRA_SCHEDULE_DATE_FORMATTER));
        inttraSchedule.setDestinationArrivalDate(LocalDateTime.parse(row.getAs("destinationPortArrivalDate") + ".0", ES_SCHEDULE_DATE_FORMATTER).format(INTTRA_SCHEDULE_DATE_FORMATTER));
        inttraSchedule.setScheduleType(UNSPECIFIED);
        inttraSchedule.setAllowsRORO(row.getAs("allowsRORO")!=null?row.getAs("allowsRORO"):Boolean.FALSE);
        inttraSchedule.setAllowsBreakbulk(row.getAs("allowsBreakbulk")!=null ? row.getAs("allowsBreakbulk") : Boolean.FALSE);
        return inttraSchedule;
    };

    private static final Function fileToServicesTransshipmentPort = (Function<String, ServicesTransshipmentPort>) line -> {
        ServicesTransshipmentPort servicesTransshipmentPort = new ServicesTransshipmentPort();
        if (!Strings.isNullOrEmpty(line)) {
            String[] servicesTSFields = line.split(SERIVCE_TRANSSHIPMENT_DELIMITER, -1);
            // ensure all fields exist and have non empty values
            if (servicesTSFields.length == 4) {
                boolean missingFields = false;
                for (int i = 0; i < servicesTSFields.length; i++) {
                    if (!Strings.isNullOrEmpty(servicesTSFields[i])) {
                        servicesTSFields[i] = servicesTSFields[i].trim();
                    } else {
                        missingFields = true;
                    }
                }
                servicesTransshipmentPort.setCarrierId(servicesTSFields[0]);
                servicesTransshipmentPort.setLeg1ServiceName(servicesTSFields[1]);
                servicesTransshipmentPort.setTransshipmentPortUncode(servicesTSFields[2]);
                servicesTransshipmentPort.setLeg2ServiceName(servicesTSFields[3]);
                /*
                 * if (missingFields) {
                 * log.warn("Line has missing fields: {}", line);
                 * }
                 */
            } else {
                log.warn("Line does not have 4 fields: " + servicesTSFields.length);
                log.warn("Line -> '{}'", line);
            }
        } else {
            log.warn("Line format error. Line -> '{}'", line);
        }
        return servicesTransshipmentPort;
    };

    //TODO: remove descriptions fields (those with empty values - "") if there is no impact to OS API
    private static final MapFunction sqlResultsToOSRecord = (MapFunction<Row, ElasticSearchOSRecord>) row -> {
        List<Map<String, Object>> legs = new ArrayList<>();
        ElasticSearchOSRecord rec = new ElasticSearchOSRecord(
                Objects.toString(row.getAs("direct_SCHEDULE_ID")),
                Objects.toString(row.getAs("direct_CARRIER_ID")),
                row.getAs("direct_COMPANY_NAME"),
                row.getAs("direct_VESSEL_NAME"),
                row.getAs("direct_VOYAGE_NUMBER"),
                row.getAs("direct_LLOYDS_NUMBER"),
                Objects.toString(row.getAs("direct_LOAD_PORT_ID")),
                row.getAs("direct_LOAD_PORT_DESCRIPTION"),
                row.getAs("direct_LOAD_PORT_UN_CODE"),
                row.getAs("direct_LOAD_DEPARTURE_DATE") + ".0",
                Objects.toString(row.getAs("direct_DESTINATION_PORT_ID")),
                row.getAs("direct_DESTINATION_PORT_DESCRIPTION"),
                row.getAs("direct_DESTINATION_PORT_UN_CODE"),
                row.getAs("direct_DESTINATION_ARRIVAL_DATE") + ".0",
                row.getAs("direct_SERVICE_NAME"),
                null);

        if (row.getAs("leg1_LOAD_PORT_ID") != null ) {
            ElasticSearchOSRecord leg1 = new ElasticSearchOSRecord(
                    Objects.toString(row.getAs("leg1_SCHEDULE_ID")),
                    Objects.toString(row.getAs("leg1_CARRIER_ID")),
                    row.getAs("leg1_COMPANY_NAME"),
                    row.getAs("leg1_VESSEL_NAME"),
                    row.getAs("leg1_VOYAGE_NUMBER"),
                    row.getAs("leg1_LLOYDS_NUMBER"),
                    Objects.toString(row.getAs("leg1_LOAD_PORT_ID")),
                    row.getAs("leg1_LOAD_PORT_DESCRIPTION"),
                    row.getAs("leg1_LOAD_PORT_UN_CODE"),
                    row.getAs("leg1_LOAD_DEPARTURE_DATE")+ ".0",
                    Objects.toString(row.getAs("leg1_DESTINATION_PORT_ID")),
                    row.getAs("leg1_DESTINATION_PORT_DESCRIPTION"),
                    row.getAs("leg1_DESTINATION_PORT_UN_CODE"),
                    row.getAs("leg1_DESTINATION_ARRIVAL_DATE")+ ".0",
                    row.getAs("leg1_SERVICE_NAME"),
                    null);
            Map<String, Object> leg1Map = MAPPER.convertValue(leg1, Map.class);
            leg1Map.remove("legs");
            leg1Map.put("sequence", 1);
            legs.add(leg1Map);

            ElasticSearchOSRecord leg2 = new ElasticSearchOSRecord(
                    Objects.toString(row.getAs("leg2_SCHEDULE_ID")),
                    Objects.toString(row.getAs("leg2_CARRIER_ID")),
                    row.getAs("leg2_COMPANY_NAME"),
                    row.getAs("leg2_VESSEL_NAME"),
                    row.getAs("leg2_VOYAGE_NUMBER"),
                    row.getAs("leg2_LLOYDS_NUMBER"),
                    Objects.toString(row.getAs("leg2_LOAD_PORT_ID")),
                    row.getAs("leg2_LOAD_PORT_DESCRIPTION"),
                    row.getAs("leg2_LOAD_PORT_UN_CODE"),
                    row.getAs("leg2_LOAD_DEPARTURE_DATE")+ ".0",
                    Objects.toString(row.getAs("leg2_DESTINATION_PORT_ID")),
                    row.getAs("leg2_DESTINATION_PORT_DESCRIPTION"),
                    row.getAs("leg2_DESTINATION_PORT_UN_CODE"),
                    row.getAs("leg2_DESTINATION_ARRIVAL_DATE")+ ".0",
                    row.getAs("leg2_SERVICE_NAME"),
                    null);
            Map<String, Object> leg2Map = MAPPER.convertValue(leg2, Map.class);
            leg2Map.remove("legs");
            leg2Map.put("sequence", 2);
            legs.add(leg2Map);
        }
        rec.setLEGS(legs);
        return rec;
    };

    /**
     * Create SparkConf object with the following configuration:
     * <p>
     * Configurable SparkConf keys<br>
     * Values set by SparkConfig object<br>
     * <li>spark.app.name</li>
     * <li>spark.driver.maxResultSize</li>
     * <li>spark.driver.memory</li>
     * <li>spark.executor.memory</li>
     * <li>spark.hadoop.fs.s3a.attempts.maximum</li>
     * <li>spark.hadoop.fs.s3a.fast.upload</li>
     * <li>spark.hadoop.validateOutputSpecs</li>
     * <li>spark.kryoserializer.buffer</li>
     * <li>spark.executor.instance</li>
     * <li>spark.executor.cores</li>
     * <li>spark.local.dir</li><br>
     * Values set by ElasticSearchConfig object<br>
     * <li>es.resource</li>
     * <li>es.nodes</li><br><br>
     * Non-configurable SparkConf keys<br>
     * <li>spark.hadoop.fs.s3a.aws.credentials.provider</li>
     * <li>spark.serializer</li>
     * <li>es.nodes.wan.only</li>
     * <li>es.nodes.discovery</li>
     * <li>es.nodes.ingest.only</li><br><br>
     * </p>
     *
     * @param appName - Name of Spark application
     * @param currentElasticSearchIndexName - Name of ElasticSearch index, which will have data uploaded to it
     * @param sparkConfig - Customizable settings for spark configuration
     * @param esConfig - Customizable settings for Elasticsearch
     * @param registeredClasses - Array of classes to be serialized/deserialized by kryo
     * @return - Configured SparkConf object
     */
    public static SparkConf createSparkConf(String appName,
                                            String currentElasticSearchIndexName,
                                            SparkConfig sparkConfig,
                                            ElasticSearchConfig esConfig,
                                            Class[] registeredClasses) {

        SparkConf conf = new SparkConf()
                .setAppName(appName)
                .setMaster(SparkConfigDefaultValues.SPARK_MASTER.getDefaultValue());

        conf.set(SparkConfigKeys.SPARK_DRIVER_MAXRESULTSIZE.getKey(), sparkConfig.getDriverMaxResultSize());
        conf.set(SparkConfigKeys.SPARK_DRIVER_MEMORY.getKey(), sparkConfig.getDriverMemory());
        conf.set(SparkConfigKeys.SPARK_EXECUTOR_MEMORY.getKey(), sparkConfig.getExecutorMemory());
        conf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_ATTEMPTS_MAXIMUM.getKey(), sparkConfig.getHadoopFsS3aAttemptsMaximum());
        conf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_FAST_UPLOAD.getKey(), sparkConfig.getHadoopFsS3aFastUpload());
        conf.set(SparkConfigKeys.SPARK_HADOOP_VALIDATEOUTPUTSPECS.getKey(), sparkConfig.getHadoopValidateOutputSpecs());
        conf.set(SparkConfigKeys.SPARK_KRYOSERIALIZER_BUFFER.getKey(), sparkConfig.getKryoserializerBuffer());
        conf.set(SparkConfigKeys.SPARK_EXECUTOR_INSTANCE.getKey(), sparkConfig.getExecutorInstance());
        conf.set(SparkConfigKeys.SPARK_EXECUTOR_CORES.getKey(), sparkConfig.getExecutorCores());
        conf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_CONNECTION_MAX.getKey(), SparkConfigDefaultValues.SPARK_HADOOP_FS_S3A_CONNECTION_MAX.getDefaultValue());

        String tempFolder = sparkConfig.getLocalTempDir();
        if (!Strings.isNullOrEmpty(tempFolder)) {
            conf.set(SparkConfigKeys.SPARK_LOCAL_TEMP.getKey(), tempFolder);
        }

        String esNodes = esConfig.getEndpointUrl().replaceAll("^.*://", "") + ":" + String.valueOf(esConfig.getEsPort().intValue());
        log.info("ES Node = {}", esNodes);
        conf.set(SparkConfigKeys.ES_NODES.getKey(), esNodes);
        conf.set(SparkConfigKeys.ES_NODES_WAN_ONLY.getKey(), "true");
        conf.set(SparkConfigKeys.ES_NODES_DISCOVERY.getKey(), "false");
        conf.set(SparkConfigKeys.ES_NODES_INGEST_ONLY.getKey(), "false");
        //TODO: To avoid recompiling all applications associated with OS Common
        //TODO: Make configuration change locally to OS Loader
        //TODO: Move to SparkConfigKeys for next release
        conf.set("es.batch.write.retry.count", "10");
        conf.set("es.batch.write.retry.wait", getRandomWaitTimeInSeconds());

        String esResource = currentElasticSearchIndexName + "/" + esConfig.getEsResourceType();
        conf.set(SparkConfigKeys.ES_RESOURCE.getKey(), esResource);

        // Non yaml configurable
        conf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_AWS_CREDENTIALS_PROVIDER.getKey(), SparkConfigDefaultValues.SPARK_HADOOP_FS_S3A_AWS_CREDENTIALS_PROVIDER.
                getDefaultValue());
        conf.set(SparkConfigKeys.SPARK_SERIALIZER.getKey(), SparkConfigDefaultValues.SPARK_SERIALIZER.getDefaultValue());
        conf.registerKryoClasses(registeredClasses);
        return conf;
    }

    // If the wait time is all the same for all failures and the retries occur at the same time
    // then failures may not recover as expected.
    // Mitigate this potential issue by selecting a random wait time between retries
    private static String getRandomWaitTimeInSeconds() {
        Random r = new Random();
        int seconds = r.ints(minESWriteRetryTime, (maxESWriteRetryTime + 1)).findFirst().getAsInt();
        return String.valueOf(seconds) + "s";
    }
    /**
     * Creates a Dataset with a view name of "portPairs" containing port pairs loaded from the given source folder
     * (one or more files will be uploaded).
     * Assumes each source file is in JSON format, matching PortPairSchedule structure
     *
     * @param sparkSession - SparkSession which will have a reference to the dataset
     * @param sourceFolder - S3 "path" of source files.
     * S3 path assumes to be s3a://[bucket]/[path_to_file]/
     * @return Dataset containing port pairs
     */
    public static Dataset<Row> createPortPairDataset(SparkSession sparkSession, String sourceFolder) {
        Dataset<Row> dataset = sparkSession.read().schema(SPARK_PORT_PAIR_STRUCT).json(sourceFolder);
        persistDataset(dataset, PORT_PAIR_VIEW);
        return dataset;
    }

    /**
     * Creates a Dataset with a view name of "allServiceTsPorts" containing service transshipment ports
     * loaded from the given source file.
     * Assumes source file is a tab-delimited file appropriately defined to satisfy ServicesTransshipmentPort
     *
     * @param sparkSession - SparkSession which will have a reference to the dataset
     * @param sourceFile - S3 "path" of source file.
     * S3 path assumes to be s3a://[bucket]/[path_to_file]/[filename]
     * @return Dataset containing service transshipment ports
     */
    public static Dataset<Row> createTransshipmentDataset(JavaSparkContext javaSparkContext, SparkSession sparkSession, String sourceFile) {
        JavaRDD<ServicesTransshipmentPort> service_ts_rdd_records = javaSparkContext.textFile(sourceFile).map(fileToServicesTransshipmentPort);
        Dataset<Row> dataset = sparkSession.createDataFrame(service_ts_rdd_records, ServicesTransshipmentPort.class);
        persistDataset(dataset, ALL_SERVICE_TS_PORT_VIEW);
        return dataset;
    }

    /**
     * Returns first carrier ID from distinct list of Carrier ID's from "portPairs" view
     * Assumes only one carrier ID will be found in "portPairs" view
     *
     * @param portPairs - "portPairs" dataset
     * @return String - selected carrier ID
     */
    public static String getCarrierIdFromPortPairs(Dataset<Row> portPairs) {
        List<String> carrierIdList = portPairs.select(CARRIER_ID_FIELD_NAME).distinct().as(Encoders.STRING()).collectAsList();
        int carrierCount = carrierIdList.size();
        if (carrierCount != 1) {
            throw new OSLoaderException(String.format("Was expecting to find only one carrierID, but found %s", carrierCount));
        }
        return carrierIdList.get(0);
    }

    /**
     * Creates a Dataset with a view name of "carrierServiceTsPorts", containing service transshipment ports for the given carrier id
     *
     * @param sparkSession - SparkSession which will have a reference to the dataset
     * @param carrierId - Carrier ID selection criteria
     * @return Dataset containing filtered service transshipment ports
     */
    public static Dataset<Row> createServiceTsPortForCarrier(SparkSession sparkSession, String carrierId) {
        return createDatasetFromSql(sparkSession, String.format(SQL_CODE.get(CARRIER_SERVICE_TS_PORT_VIEW), carrierId), CARRIER_SERVICE_TS_PORT_VIEW);
    }

    /**
     * Creates a Dataset with a view name of "serviceLoadPort", containing a distinct list of carrierId, serviceName, loadPort
     *
     * @param sparkSession - SparkSession which will have a reference to the dataset
     * @return Dataset containing distinct carrierId, serviceName, loadPort values.
     */
    public static Dataset<Row> createServiceLoadPostFromPostPair(SparkSession sparkSession) {
        return createDatasetFromSql(sparkSession, SQL_CODE.get(SERVICE_LOAD_PORT_VIEW), SERVICE_LOAD_PORT_VIEW);
    }

    /**
     * Creates a Dataset with a view name of "destinationLegs", containing port-pairs where
     * load_port of leg 2 is the same as the destination port of leg 1
     *
     * @param sparkSession - SparkSession which will have a reference to the dataset
     * @return Dataset containing port-pairs representing the second leg of a transshipment
     */
    public static Dataset<Row> createDestinationLegs(SparkSession sparkSession) {
        return createDatasetFromSql(sparkSession, SQL_CODE.get(DESTINATION_LEGS_VIEW), DESTINATION_LEGS_VIEW);
    }

    /**
     * Creates a Dataset with a view name of "portPairWithLegs", containing two sets of port-pairs
     * Where the first set of port-pairs represents the first leg of a transshipment and the
     * second set of port-pairs represents the second leg
     *
     * @param sparkSession - SparkSession which will have a reference to the dataset
     * @return Dataset containing all possible combinations of leg1 to leg2 transshipments
     */
    public static Dataset<Row> createPortPairsWithLegs(SparkSession sparkSession) {
        return createDatasetFromSql(sparkSession, SQL_CODE.get(PORT_PAIRS_WITH_LEGS_VIEW), PORT_PAIRS_WITH_LEGS_VIEW);
    }

    /**
     * Creates a Dataset with a view name of "potentialTS", containing two sets of port-pairs
     * which represent potential transshipments.
     * "portPairWithLegs' view is filtered by 'serviceLoadPort' view reducing the number of possible transshipments
     *
     * @param sparkSession - SparkSession which will have a reference to the dataset
     * @return Dataset containing potential transshipments
     */
    public static Dataset<Row> createPotentialTransshipments(SparkSession sparkSession) {
        return createDatasetFromSql(sparkSession, SQL_CODE.get(POTENTIAL_TS_VIEW), POTENTIAL_TS_VIEW);
    }

    /**
     * Creates a Dataset with a view name of "validTS", containing two sets of port-pairs
     * which represent valid transshipments.
     * "potentialTS' view is filtered by 'carrierServiceTsPorts' view reducing the number of possible transshipments
     * to contain only valid transshipments
     *
     * @param sparkSession - SparkSession which will have a reference to the dataset
     * @return Dataset containing valid transshipments
     */
    public static Dataset<Row> createValidTransshipments(SparkSession sparkSession) {
        return createDatasetFromSql(sparkSession, SQL_CODE.get(VALID_TS_VIEW), VALID_TS_VIEW);
    }

    /**
     * Creates a Dataset with a view name of "directWithTs", containing a complete list of posrt-pairs
     * Those with no legs (direct port-pair) and those with transshipments
     *
     * @param sparkSession - SparkSession which will have a reference to the dataset
     * @return Dataset containing direct schedules and schedules with transshipments
     */
    public static Dataset<Row> createDirectPortPairWithValidTransshipments(SparkSession sparkSession) {
        return createDatasetFromSql(sparkSession, SQL_CODE.get(DIRECT_WITH_TS_VIEW), DIRECT_WITH_TS_VIEW);
    }

    /**
     * Creates a Dataset within the given SparkSession, from the given SQL Code, assigning it the given viewName
     *
     * @param sparkSession - SparkSession which will have a reference to the dataset
     * @param sqlCode - SQL Code to be executed within the given SparkSession
     * @param resultViewName - View name to be assigned to the resulting dataset
     * @return Dataset containing the results of the given SQL code
     */
    public static Dataset<Row> createDatasetFromSql(SparkSession sparkSession, String sqlCode, String resultViewName) {
        Dataset<Row> resultDataset = sparkSession.sql(sqlCode);
        persistDataset(resultDataset, resultViewName);
        return resultDataset;
    }

    /**
     * Persists the dataset and assigns the given name to the dataset
     *
     * @param dataset - Dataset to be persisted
     * @param viewName - Name of view to be assigned to the dataset
     */
    public static void persistDataset(Dataset dataset, String viewName) {
        dataset.persist(STORAGE_LEVEL);
        dataset.createOrReplaceTempView(viewName);
        //TODO: Log event
        log.info("Row count {} from view {}", dataset.count(), viewName);
    }

    /**
     * Convenience method that will perform the required tasks to create a dataset
     * representing a complete list of direct and transshipment port pairs
     *
     * @param sparkSession - SparkSession which will have a reference to the dataset
     * @return Dataset containing direct schedules and schedules with transshipments converted to a JavaRDD
     */
    public static JavaRDD<ElasticSearchOSRecord> createDirectWithTransshipment(SparkSession sparkSession) {
        createServiceLoadPostFromPostPair(sparkSession);
        createDestinationLegs(sparkSession);
        createPortPairsWithLegs(sparkSession);
        createPotentialTransshipments(sparkSession);
        createValidTransshipments(sparkSession);
        Dataset<Row> directWithTs = createDirectPortPairWithValidTransshipments(sparkSession);
        return mapDirectPortPairWithTransshipmentDatasetToJavaRDD(directWithTs);
    }

    /**
     * Maps a dataset containing only Direct Port-Pairs to a JavaRDD object
     *
     * @param directPortPair Dataset containing direct port-pairs only
     *                       i.e. Port pairs from source files containing JSON representation of PortPairSchedule
     * @return JavaRDD object where the rows have ElasticSearchOSRecord type
     */
    public static JavaRDD<InttraSchedule> mapDirectPortPairDatasetToJavaRDD(Dataset<Row> directPortPair) {
        return directPortPair.map(directPortPairOnlyMap, Encoders.bean(InttraSchedule.class)).toJavaRDD();
    }

    /**
     * Maps a dataset containing Direct and Transshipment Port-Pairs to a JavaRDD object
     *
     * @param directPortPairWithTranshipment - Dataset containing direct and transshipment port-pairs
     * @return JavaRDD object where the rows have ElasticSearchOSRecord type
     */
    public static JavaRDD<ElasticSearchOSRecord> mapDirectPortPairWithTransshipmentDatasetToJavaRDD(Dataset<Row> directPortPairWithTranshipment) {
        return directPortPairWithTranshipment.map(sqlResultsToOSRecord, Encoders.bean(ElasticSearchOSRecord.class)).toJavaRDD();
    }

}
