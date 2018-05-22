package com.inttra.mercury.oceanschedules.process.loader.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.google.common.base.Strings;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.spark.SparkConfigDefaultValues;
import com.inttra.mercury.oceanschedules.process.common.spark.SparkConfigKeys;
import com.inttra.mercury.oceanschedules.process.loader.config.ElasticSearchConfig;
import com.inttra.mercury.oceanschedules.process.loader.config.SparkConfig;
import com.inttra.mercury.oceanschedules.process.loader.model.ElasticSearchOSRecord;
import com.inttra.mercury.oceanschedules.process.loader.model.ServicesTransshipmentPort;
import com.inttra.mercury.oceanschedules.process.loader.model.SparkPortPairSchedule;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.function.MapFunction;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Encoders;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.types.StructType;
import org.apache.spark.storage.StorageLevel;

import javax.ws.rs.ProcessingException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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

@Slf4j
/**
 * Provides method to create dataset associated with OS Loader
 */
public class SparkUtil {
    private static final ObjectMapper MAPPER = ObjectMapperUtil.defaultMapper().setPropertyNamingStrategy(PropertyNamingStrategy.CAMEL_CASE_TO_LOWER_CASE_WITH_UNDERSCORES);

    private static final String SERIVCE_TRANSSHIPMENT_DELIMITER = "\t";

    // SPARK Maps
    private static final StorageLevel STORAGE_LEVEL = StorageLevel.MEMORY_AND_DISK_SER();
    private static final StructType SPARK_PORT_PAIR_STRUCT = Encoders.bean(SparkPortPairSchedule.class).schema();

    //TODO: remove descriptions fields (those with empty values - "") if there is no impact to OS API
    private static final MapFunction directPortPairOnlyMap = (MapFunction<Row, ElasticSearchOSRecord>) row -> {
        return new ElasticSearchOSRecord(
                Integer.toString(row.getAs("scheduleId")),
                Integer.toString(row.getAs("carrierId")),
                "",
                row.getAs("vesselName"),
                row.getAs("voyageNumber"),
                row.getAs("lloydsNumber"),
                Integer.toString(row.getAs("loadPortLocationId")),
                "",
                row.getAs("loadPortUnLocCode"),
                row.getAs("loadPortDepartureDate"),
                Integer.toString(row.getAs("destinationPortLocationId")),
                "",
                row.getAs("destinationPortUnLocCode"),
                row.getAs("destinationPortArrivalDate"),
                row.getAs("serviceName"),
                null);
    };

    private static final MapFunction fileToServicesTransshipmentPort = (MapFunction<String, ServicesTransshipmentPort>) line -> {
        ServicesTransshipmentPort servicesTransshipmentPort = new ServicesTransshipmentPort();
        if (!Strings.isNullOrEmpty(line)) {
            String[] servicesTSFields = line.split(SERIVCE_TRANSSHIPMENT_DELIMITER, -1);
            // ensure all fields exist and have non empty values
            if (servicesTSFields.length == 4) {
                boolean hasAllFields = true;
                for (String field : servicesTSFields) {
                    if (Strings.isNullOrEmpty(field)) {
                        hasAllFields = false;
                        break;
                    }
                }
                if (hasAllFields) {
                    servicesTransshipmentPort.setCarrierId(servicesTSFields[0].trim());
                    servicesTransshipmentPort.setLeg1ServiceName(servicesTSFields[1].trim());
                    servicesTransshipmentPort.setTransshipmentPortUncode(servicesTSFields[2].trim());
                    servicesTransshipmentPort.setLeg2ServiceName(servicesTSFields[3].trim());
                } else {
                    log.warn("Line has empty fields. Line -> '{}'", line);
                }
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
                Integer.toString(row.getAs("direct_scheduleId")),
                Integer.toString(row.getAs("direct_carrierId")),
                "",
                row.getAs("direct_vesselName"),
                row.getAs("direct_voyageNumber"),
                row.getAs("direct_lloydsNumber"),
                Integer.toString(row.getAs("direct_loadPortLocationId")),
                "",
                row.getAs("direct_loadPortUnLocCode"),
                row.getAs("direct_loadPortDepartureDate"),
                Integer.toString(row.getAs("direct_destinationPortLocationId")),
                "",
                row.getAs("direct_destinationPortUnLocCode"),
                row.getAs("direct_destinationPortArrivalDate"),
                row.getAs("direct_serviceName"),
                null);

        if (!Strings.isNullOrEmpty(row.<String>getAs("leg1_scheduleId"))) {
            ElasticSearchOSRecord leg1 = new ElasticSearchOSRecord(
                    Integer.toString(row.getAs("leg1_scheduleId")),
                    Integer.toString(row.getAs("leg1_carrierId")),
                    "",
                    row.getAs("leg1_vesselName"),
                    row.getAs("leg1_voyageNumber"),
                    row.getAs("leg1_lloydsNumber"),
                    Integer.toString(row.getAs("leg1_loadPortLocationId")),
                    "",
                    row.getAs("leg1_loadPortUnLocCode"),
                    row.getAs("leg1_loadPortDepartureDate"),
                    Integer.toString(row.getAs("leg1_destinationPortLocationId")),
                    "",
                    row.getAs("leg1_destinationPortUnLocCode"),
                    row.getAs("leg1_destinationPortArrivalDate"),
                    row.getAs("leg1_serviceName"),
                    null);
            Map<String, Object> leg1Map = MAPPER.convertValue(leg1, Map.class);
            leg1Map.remove("legs");
            leg1Map.put("sequence", 1);
            legs.add(leg1Map);

            ElasticSearchOSRecord leg2 = new ElasticSearchOSRecord(
                    Integer.toString(row.getAs("leg2_scheduleId")),
                    Integer.toString(row.getAs("leg2_carrierId")),
                    "",
                    row.getAs("leg2_vesselName"),
                    row.getAs("leg2_voyageNumber"),
                    row.getAs("leg2_lloydsNumber"),
                    Integer.toString(row.getAs("leg2_loadPortLocationId")),
                    "",
                    row.getAs("leg2_loadPortUnLocCode"),
                    row.getAs("leg2_loadPortDepartureDate"),
                    Integer.toString(row.getAs("leg2_destinationPortLocationId")),
                    "",
                    row.getAs("leg2_destinationPortUnLocCode"),
                    row.getAs("leg2_destinationPortArrivalDate"),
                    row.getAs("leg2_serviceName"),
                    null);
            Map<String, Object> leg2Map = MAPPER.convertValue(leg2, Map.class);
            leg2Map.remove("legs");
            leg2Map.put("sequence", 2);
            legs.add(leg2Map);
        }
        rec.setLegs(legs);
        return rec;
    };

    /**
     * Create SparkConf object with the following configuration:
     * <p>
     *     Configurable SparkConf keys<br>
     *     Values set by SparkConfig object<br>
     *     <li>spark.app.name</li>
     *     <li>spark.driver.maxResultSize</li>
     *     <li>spark.driver.memory</li>
     *     <li>spark.executor.memory</li>
     *     <li>spark.hadoop.fs.s3a.attempts.maximum</li>
     *     <li>spark.hadoop.fs.s3a.fast.upload</li>
     *     <li>spark.hadoop.validateOutputSpecs</li>
     *     <li>spark.kryoserializer.buffer</li>
     *     <li>spark.executor.instance</li>
     *     <li>spark.executor.cores</li>
     *     <li>spark.local.dir</li><br>
     *     Values set by ElasticSearchConfig object<br>
     *     <li>es.resource</li>
     *     <li>es.nodes</li><br><br>
     *     Non-configurable SparkConf keys<br>
     *     <li>spark.hadoop.fs.s3a.aws.credentials.provider</li>
     *     <li>spark.serializer</li>
     *     <li>es.nodes.wan.only</li>
     *     <li>es.nodes.discovery</li>
     *     <li>es.nodes.ingest.only</li><br><br>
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
        conf.set(SparkConfigKeys.SPARK_LOCAL_TEMP.getKey(), sparkConfig.getLocalTempDir());

        String esNodes = esConfig.getEndpointUrl() + ":" + String.valueOf(esConfig.getEsPort().intValue());
        conf.set(SparkConfigKeys.ES_NODES.getKey(), esNodes);
        conf.set(SparkConfigKeys.ES_NODES_WAN_ONLY.getKey(),"true");
        conf.set(SparkConfigKeys.ES_NODES_DISCOVERY.getKey(),"false");
        conf.set(SparkConfigKeys.ES_NODES_INGEST_ONLY.getKey(),"false");

        String esResource = currentElasticSearchIndexName + "/" + esConfig.getEsResourceForSpark();
        conf.set(SparkConfigKeys.ES_RESOURCE.getKey(), esResource);

        // Non yaml configurable
        conf.set(SparkConfigKeys.SPARK_HADOOP_FS_S3A_AWS_CREDENTIALS_PROVIDER.getKey(), SparkConfigDefaultValues.SPARK_HADOOP_FS_S3A_AWS_CREDENTIALS_PROVIDER.getDefaultValue());
        conf.set(SparkConfigKeys.SPARK_SERIALIZER.getKey(), SparkConfigDefaultValues.SPARK_SERIALIZER.getDefaultValue());
        conf.registerKryoClasses(registeredClasses);
        return conf;
    }

    /**
     * Creates a Dataset with a view name of "portPairs" containing port pairs loaded from the given source folder
     * (one or more files will be uploaded).
     * Assumes each source file is in JSON format, matching PortPairSchedule structure
     * @param sparkSession - SparkSession which will have a reference to the dataset
     * @param sourceFolder - S3 "path" of source files.
     *                     S3 path assumes to be s3a://[bucket]/[path_to_file]/
     * @return Dataset containing port pairs
     */
    public static Dataset<Row> createPortPairDataset(SparkSession sparkSession, String sourceFolder)  {
        Dataset<Row> dataset =  sparkSession.read().schema(SPARK_PORT_PAIR_STRUCT).json(sourceFolder);
        persistDataset(dataset, PORT_PAIR_VIEW);
        return dataset;
    }

    /**
     * Creates a Dataset with a view name of "allServiceTsPorts" containing service transshipment ports
     * loaded from the given source file.
     * Assumes source file is a tab-delimited file appropriately defined to satisfy ServicesTransshipmentPort
     * @param sparkSession - SparkSession which will have a reference to the dataset
     * @param sourceFile - S3 "path" of source file.
     *                     S3 path assumes to be s3a://[bucket]/[path_to_file]/[filename]
     * @return Dataset containing service transshipment ports
     */
    public static Dataset<ServicesTransshipmentPort> createTransshipmentDataset(SparkSession sparkSession, String sourceFile) {
        Dataset<ServicesTransshipmentPort> dataset =  sparkSession.read().text(sourceFile).map(fileToServicesTransshipmentPort, Encoders.bean(ServicesTransshipmentPort.class));
        persistDataset(dataset, ALL_SERVICE_TS_PORT_VIEW);
        return dataset;
    }

    /**
     * Returns first carrier ID from distinct list of Carrier ID's from "portPairs" view
     * Assumes only one carrier ID will be found in "portPairs" view
     * @param portPairs - "portPairs" dataset
     * @return String - selected carrier ID
     */
    public static String getCarrierIdFromPortPairs(Dataset<Row> portPairs) {
        List<String> carrierIdList = portPairs.select(CARRIER_ID_FIELD_NAME).distinct().as(Encoders.STRING()).collectAsList();
        int carrierCount = carrierIdList.size();
        if ( carrierCount != 1) {
            throw new ProcessingException(String.format("Was expecting to find only one carrierID, but found %s", carrierCount));
        }
        return carrierIdList.get(0);
    }

    /**
     * Creates a Dataset with a view name of "carrierServiceTsPorts", containing service transshipment ports for the given carrier id
     * @param sparkSession - SparkSession which will have a reference to the dataset
     * @param carrierId - Carrier ID selection criteria
     * @return Dataset containing filtered service transshipment ports
     */
    public static Dataset<Row> createServiceTsPortForCarrier(SparkSession sparkSession, String carrierId) {
        return createDatasetFromSql(sparkSession, String.format(SQL_CODE.get(CARRIER_SERVICE_TS_PORT_VIEW), carrierId), CARRIER_SERVICE_TS_PORT_VIEW);
    }

    /**
     * Creates a Dataset with a view name of "serviceLoadPort", containing a distinct list of carrierId, serviceName, loadPort
     * @param sparkSession - SparkSession which will have a reference to the dataset
     * @return Dataset containing distinct carrierId, serviceName, loadPort values.
     */
    public static Dataset<Row> createServiceLoadPostFromPostPair(SparkSession sparkSession) {
        return createDatasetFromSql(sparkSession, SQL_CODE.get(SERVICE_LOAD_PORT_VIEW), SERVICE_LOAD_PORT_VIEW);
    }

    /**
     * Creates a Dataset with a view name of "destinationLegs", containing port-pairs where
     * load_port of leg 2 is the same as the destination port of leg 1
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
     * @param sparkSession - SparkSession which will have a reference to the dataset
     * @return Dataset containing valid transshipments
     */
    public static Dataset<Row> createValidTransshipments(SparkSession sparkSession) {
        return createDatasetFromSql(sparkSession, SQL_CODE.get(VALID_TS_VIEW), VALID_TS_VIEW);
    }

    /**
     * Creates a Dataset with a view name of "directWithTs", containing a complete list of posrt-pairs
     * Those with no legs (direct port-pair) and those with transshipments
     * @param sparkSession - SparkSession which will have a reference to the dataset
     * @return Dataset containing direct schedules and schedules with transshipments
     */
    public static Dataset<Row> createDirectPortPairWithValidTransshipments(SparkSession sparkSession) {
        return createDatasetFromSql(sparkSession, SQL_CODE.get(DIRECT_WITH_TS_VIEW), DIRECT_WITH_TS_VIEW);
    }

    /**
     * Creates a Dataset within the given SparkSession, from the given SQL Code, assigning it the given viewName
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
     * @param sparkSession - SparkSession which will have a reference to the dataset
     * @return Dataset containing direct schedules and schedules with transshipments converted to a JavaRDD
     */
    public static JavaRDD<ElasticSearchOSRecord> createDirectWithTransshipment(SparkSession sparkSession) {
        createServiceLoadPostFromPostPair(sparkSession);
        createDestinationLegs(sparkSession);
        createPortPairsWithLegs(sparkSession);
        createPotentialTransshipments(sparkSession);
        createValidTransshipments(sparkSession);
        Dataset<Row> directWithTs =  createDirectPortPairWithValidTransshipments(sparkSession);
        return mapDirectPortPairWithTransshipmentDatasetToJavaRDD(directWithTs);
    }

    /**
     * Maps a dataset containing only Direct Port-Pairs to a JavaRDD object
     * @param directPortPair - Dataset containing direct port-pairs only
     * @return JavaRDD object where the rows have ElasticSearchOSRecord type
     */
    public static JavaRDD<ElasticSearchOSRecord> mapDirectPortPairDatasetToJavaRDD(Dataset<Row> directPortPair) {
        return directPortPair.map(directPortPairOnlyMap, Encoders.bean(ElasticSearchOSRecord.class)).toJavaRDD();
    }

    /**
     * Maps a dataset containing Direct and Transshipment Port-Pairs to a JavaRDD object
     * @param directPortPairWithTranshipment - Dataset containing direct and transshipment port-pairs
     * @return JavaRDD object where the rows have ElasticSearchOSRecord type
     */
    public static JavaRDD<ElasticSearchOSRecord> mapDirectPortPairWithTransshipmentDatasetToJavaRDD(Dataset<Row> directPortPairWithTranshipment) {
        return directPortPairWithTranshipment.map(sqlResultsToOSRecord, Encoders.bean(ElasticSearchOSRecord.class)).toJavaRDD();
    }

}

