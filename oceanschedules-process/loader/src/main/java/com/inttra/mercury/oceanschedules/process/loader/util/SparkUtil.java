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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
public class SparkUtil {
    private static final ObjectMapper MAPPER = ObjectMapperUtil.defaultMapper().setPropertyNamingStrategy(PropertyNamingStrategy.CAMEL_CASE_TO_LOWER_CASE_WITH_UNDERSCORES);

    private static final String SERIVCE_TRANSSHIPMENT_DELIMITER = "\t";
    private static final String CARRIER_ID_FIELD_NAME = "carrierId";

    // View Names
    private static final String PORT_PAIR_VIEW = "portPairs";
    private static final String ALL_SERVICE_TS_PORT_VIEW = "allServiceTsPorts";
    private static final String CARRIER_SERVICE_TS_PORT_VIEW = "carrierServiceTsPorts";
    private static final String SERVICE_LOAD_PORT_VIEW = "serviceLoadPort";
    private static final String DESTINATION_LEGS_VIEW = "destinationLegs";
    private static final String PORT_PAIRS_WITH_LEGS_VIEW = "portPairWithLegs";
    private static final String POTENTIAL_TS_VIEW = "potentialTS";
    private static final String VALID_TS_VIEW = "validTS";
    private static final String DIRECT_WITH_TS_VIEW = "directWithTs";

    // SPARK Maps
    private static final StorageLevel STORAGE_LEVEL = StorageLevel.MEMORY_AND_DISK_SER();
    private static final StructType SPARK_PORT_PAIR_STRUCT = Encoders.bean(SparkPortPairSchedule.class).schema();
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

    public static Dataset<Row> createPortPairDataset(SparkSession sparkSession, String sourceFolder)  {
        Dataset<Row> dataset =  sparkSession.read().schema(SPARK_PORT_PAIR_STRUCT).json(sourceFolder);
        persistDataset(dataset, PORT_PAIR_VIEW);
        return dataset;
    }

    public static Dataset<ServicesTransshipmentPort> createTransshipmentDataset(SparkSession sparkSession, String sourceFile) {
        Dataset<ServicesTransshipmentPort> dataset =  sparkSession.read().text(sourceFile).map(fileToServicesTransshipmentPort, Encoders.bean(ServicesTransshipmentPort.class));
        persistDataset(dataset, ALL_SERVICE_TS_PORT_VIEW);
        return dataset;
    }

    public static String getCarrierIdFromPortPairs(Dataset<Row> portPairs) {
        List<String> carrierIdList = portPairs.select(CARRIER_ID_FIELD_NAME).distinct().as(Encoders.STRING()).collectAsList();
        return carrierIdList.get(0);
    }

    public static Dataset<Row> createServiceTsPortForCarrier(SparkSession sparkSession, String carrierId) {
        String sqlCode = String.format("SELECT * FROM %s WHERE %s = %s", ALL_SERVICE_TS_PORT_VIEW, CARRIER_ID_FIELD_NAME, carrierId);
        return createDatasetFromSql(sparkSession, sqlCode, CARRIER_SERVICE_TS_PORT_VIEW);
    }

    public static Dataset<Row> createServiceLoadPostFromPostPair(SparkSession sparkSession) {
        String sqlCode = String.format("SELECT DISTINCT carrierId, serviceName, loadPortLocationId FROM %s", PORT_PAIR_VIEW);
        return createDatasetFromSql(sparkSession, sqlCode, SERVICE_LOAD_PORT_VIEW);
    }

    public static Dataset<Row> createDestinationLegs(SparkSession sparkSession) {
        String sqlCode = String.format("SELECT os.* " +
                "FROM %s os, %s all_srv_lp" +
                "WHERE os.CARRIER_ID = all_srv_lp.CARRIER_ID " +
                "AND os.SERVICE_NAME = all_srv_lp.SERVICE_NAME " +
                "AND os.DESTINATION_PORT_ID = all_srv_lp.LOAD_PORT_ID", PORT_PAIR_VIEW, SERVICE_LOAD_PORT_VIEW);
        return createDatasetFromSql(sparkSession, sqlCode, DESTINATION_LEGS_VIEW);
    }

    public static Dataset<Row> createPortPairsWithLegs(SparkSession sparkSession) {
        String sqlCode = String.format("select lp.SCHEDULE_ID as leg1_SCHEDULE_ID, " +
                " lp.CARRIER_ID as leg1_CARRIER_ID, " +
                " lp.COMPANY_NAME as leg1_COMPANY_NAME, " +
                " lp.VESSEL_NAME as leg1_VESSEL_NAME, " +
                " lp.VOYAGE_NUMBER as leg1_VOYAGE_NUMBER, " +
                " lp.LLOYDS_NUMBER as leg1_LLOYDS_NUMBER, " +
                " lp.LOAD_PORT_ID as leg1_LOAD_PORT_ID, " +
                " lp.LOAD_PORT_DESCRIPTION as leg1_LOAD_PORT_DESCRIPTION, " +
                " lp.LOAD_PORT_UN_CODE as leg1_LOAD_PORT_UN_CODE, " +
                " lp.LOAD_DEPARTURE_DATE as leg1_LOAD_DEPARTURE_DATE, " +
                " lp.DESTINATION_PORT_ID as leg1_DESTINATION_PORT_ID, " +
                " lp.DESTINATION_PORT_DESCRIPTION as leg1_DESTINATION_PORT_DESCRIPTION, " +
                " lp.DESTINATION_PORT_UN_CODE as leg1_DESTINATION_PORT_UN_CODE, " +
                " lp.DESTINATION_ARRIVAL_DATE as leg1_DESTINATION_ARRIVAL_DATE, " +
                " lp.SERVICE_NAME as leg1_SERVICE_NAME, " +
                " dp.SCHEDULE_ID as leg2_SCHEDULE_ID, " +
                " dp.CARRIER_ID as leg2_CARRIER_ID, " +
                " dp.COMPANY_NAME as leg2_COMPANY_NAME, " +
                " dp.VESSEL_NAME as leg2_VESSEL_NAME, " +
                " dp.VOYAGE_NUMBER as leg2_VOYAGE_NUMBER, " +
                " dp.LLOYDS_NUMBER as leg2_LLOYDS_NUMBER, " +
                " dp.LOAD_PORT_ID as leg2_LOAD_PORT_ID, " +
                " dp.LOAD_PORT_DESCRIPTION as leg2_LOAD_PORT_DESCRIPTION, " +
                " dp.LOAD_PORT_UN_CODE as leg2_LOAD_PORT_UN_CODE, " +
                " dp.LOAD_DEPARTURE_DATE as leg2_LOAD_DEPARTURE_DATE, " +
                " dp.DESTINATION_PORT_ID as leg2_DESTINATION_PORT_ID, " +
                " dp.DESTINATION_PORT_DESCRIPTION as leg2_DESTINATION_PORT_DESCRIPTION, " +
                " dp.DESTINATION_PORT_UN_CODE as leg2_DESTINATION_PORT_UN_CODE, " +
                " dp.DESTINATION_ARRIVAL_DATE as leg2_DESTINATION_ARRIVAL_DATE, " +
                " dp.SERVICE_NAME as leg2_SERVICE_NAME " +
                "from %s lp, %s dp " +
                "where dp.load_port_id = lp.destination_port_id " +
                "and TO_DATE(dp.load_departure_date) >= date_add(TO_DATE(lp.destination_arrival_date)   ,1) " +
                "and TO_DATE(dp.load_departure_date) < date_add(TO_DATE(lp.destination_arrival_date)   ,11) " +
                "and dp.vessel_name != lp.vessel_name ", PORT_PAIR_VIEW, DESTINATION_LEGS_VIEW);
        return createDatasetFromSql(sparkSession, sqlCode, PORT_PAIRS_WITH_LEGS_VIEW);
    }

    public static Dataset<Row> createPotentialTransshipments(SparkSession sparkSession) {
        String sqlCode = String.format("select all_legs.leg1_SCHEDULE_ID, " +
                " all_legs.leg1_CARRIER_ID, " +
                " all_legs.leg1_COMPANY_NAME, " +
                " all_legs.leg1_VESSEL_NAME, " +
                " all_legs.leg1_VOYAGE_NUMBER, " +
                " all_legs.leg1_LLOYDS_NUMBER, " +
                " all_legs.leg1_LOAD_PORT_ID, " +
                " all_legs.leg1_LOAD_PORT_DESCRIPTION, " +
                " all_legs.leg1_LOAD_PORT_UN_CODE, " +
                " all_legs.leg1_LOAD_DEPARTURE_DATE, " +
                " all_legs.leg1_DESTINATION_PORT_ID, " +
                " all_legs.leg1_DESTINATION_PORT_DESCRIPTION, " +
                " all_legs.leg1_DESTINATION_PORT_UN_CODE, " +
                " all_legs.leg1_DESTINATION_ARRIVAL_DATE, " +
                " all_legs.leg1_SERVICE_NAME, " +
                " all_legs.leg2_SCHEDULE_ID, " +
                " all_legs.leg2_CARRIER_ID, " +
                " all_legs.leg2_COMPANY_NAME, " +
                " all_legs.leg2_VESSEL_NAME, " +
                " all_legs.leg2_VOYAGE_NUMBER, " +
                " all_legs.leg2_LLOYDS_NUMBER, " +
                " all_legs.leg2_LOAD_PORT_ID, " +
                " all_legs.leg2_LOAD_PORT_DESCRIPTION, " +
                " all_legs.leg2_LOAD_PORT_UN_CODE, " +
                " all_legs.leg2_LOAD_DEPARTURE_DATE, " +
                " all_legs.leg2_DESTINATION_PORT_ID, " +
                " all_legs.leg2_DESTINATION_PORT_DESCRIPTION, " +
                " all_legs.leg2_DESTINATION_PORT_UN_CODE, " +
                " all_legs.leg2_DESTINATION_ARRIVAL_DATE, " +
                " all_legs.leg2_SERVICE_NAME " +
                "from %s all_legs " +
                "where not exists ( " +
                "	select 1 " +
                "	from %s cs " +
                "	where cs.SERVICE_NAME = all_legs.leg1_SERVICE_NAME " +
                "	and cs.LOAD_PORT_ID = all_legs.leg2_DESTINATION_PORT_ID " +
                ")", PORT_PAIRS_WITH_LEGS_VIEW, SERVICE_LOAD_PORT_VIEW);
        return createDatasetFromSql(sparkSession, sqlCode, POTENTIAL_TS_VIEW);
    }

    public static Dataset<Row> createValidTransshipments(SparkSession sparkSession) {
        String sqlCode = String.format("SELECT ts_legs.leg1_SCHEDULE_ID, " +
                " ts_legs.leg1_CARRIER_ID, " +
                " ts_legs.leg1_COMPANY_NAME, " +
                " ts_legs.leg1_VESSEL_NAME, " +
                " ts_legs.leg1_VOYAGE_NUMBER, " +
                " ts_legs.leg1_LLOYDS_NUMBER, " +
                " ts_legs.leg1_LOAD_PORT_ID, " +
                " ts_legs.leg1_LOAD_PORT_DESCRIPTION, " +
                " ts_legs.leg1_LOAD_PORT_UN_CODE, " +
                " ts_legs.leg1_LOAD_DEPARTURE_DATE, " +
                " ts_legs.leg1_DESTINATION_PORT_ID, " +
                " ts_legs.leg1_DESTINATION_PORT_DESCRIPTION, " +
                " ts_legs.leg1_DESTINATION_PORT_UN_CODE, " +
                " ts_legs.leg1_DESTINATION_ARRIVAL_DATE, " +
                " ts_legs.leg1_SERVICE_NAME, " +
                " ts_legs.leg2_SCHEDULE_ID, " +
                " ts_legs.leg2_CARRIER_ID, " +
                " ts_legs.leg2_COMPANY_NAME, " +
                " ts_legs.leg2_VESSEL_NAME, " +
                " ts_legs.leg2_VOYAGE_NUMBER, " +
                " ts_legs.leg2_LLOYDS_NUMBER, " +
                " ts_legs.leg2_LOAD_PORT_ID, " +
                " ts_legs.leg2_LOAD_PORT_DESCRIPTION, " +
                " ts_legs.leg2_LOAD_PORT_UN_CODE, " +
                " ts_legs.leg2_LOAD_DEPARTURE_DATE, " +
                " ts_legs.leg2_DESTINATION_PORT_ID, " +
                " ts_legs.leg2_DESTINATION_PORT_DESCRIPTION, " +
                " ts_legs.leg2_DESTINATION_PORT_UN_CODE, " +
                " ts_legs.leg2_DESTINATION_ARRIVAL_DATE, " +
                " ts_legs.leg2_SERVICE_NAME " +
                " FROM %s ts_legs " +
                " WHERE EXISTS ( " +
                "   SELECT 1 " +
                "   FROM %s f " +
                "   WHERE f.leg1ServiceName = ts_legs.leg1_SERVICE_NAME " +
                "   AND f.leg2ServiceName = ts_legs.leg2_SERVICE_NAME " +
                "   AND f.transshipmentPortUncode = ts_legs.leg2_LOAD_PORT_UN_CODE " +
                ")", POTENTIAL_TS_VIEW, CARRIER_SERVICE_TS_PORT_VIEW);
        return createDatasetFromSql(sparkSession, sqlCode, VALID_TS_VIEW);
    }

    public static Dataset<Row> createDirectPortPairWithValidTransshipments(SparkSession sparkSession) {
        String sqlCode = String.format("SELECT os.SCHEDULE_ID as direct_SCHEDULE_ID, " +
                        " os.CARRIER_ID as direct_CARRIER_ID, " +
                        " os.COMPANY_NAME as direct_COMPANY_NAME, " +
                        " os.VESSEL_NAME as direct_VESSEL_NAME, " +
                        " os.VOYAGE_NUMBER as direct_VOYAGE_NUMBER, " +
                        " os.LLOYDS_NUMBER as direct_LLOYDS_NUMBER, " +
                        " os.LOAD_PORT_ID as direct_LOAD_PORT_ID, " +
                        " os.LOAD_PORT_DESCRIPTION as direct_LOAD_PORT_DESCRIPTION, " +
                        " os.LOAD_PORT_UN_CODE as direct_LOAD_PORT_UN_CODE, " +
                        " os.LOAD_DEPARTURE_DATE as direct_LOAD_DEPARTURE_DATE, " +
                        " os.DESTINATION_PORT_ID as direct_DESTINATION_PORT_ID, " +
                        " os.DESTINATION_PORT_DESCRIPTION as direct_DESTINATION_PORT_DESCRIPTION, " +
                        " os.DESTINATION_PORT_UN_CODE as direct_DESTINATION_PORT_UN_CODE, " +
                        " os.DESTINATION_ARRIVAL_DATE as direct_DESTINATION_ARRIVAL_DATE, " +
                        " os.SERVICE_NAME as direct_SERVICE_NAME, " +
                        " ts.leg1_SCHEDULE_ID, " +
                        " ts.leg1_CARRIER_ID, " +
                        " ts.leg1_COMPANY_NAME, " +
                        " ts.leg1_VESSEL_NAME, " +
                        " ts.leg1_VOYAGE_NUMBER, " +
                        " ts.leg1_LLOYDS_NUMBER, " +
                        " ts.leg1_LOAD_PORT_ID, " +
                        " ts.leg1_LOAD_PORT_DESCRIPTION, " +
                        " ts.leg1_LOAD_PORT_UN_CODE, " +
                        " ts.leg1_LOAD_DEPARTURE_DATE, " +
                        " ts.leg1_DESTINATION_PORT_ID, " +
                        " ts.leg1_DESTINATION_PORT_DESCRIPTION, " +
                        " ts.leg1_DESTINATION_PORT_UN_CODE, " +
                        " ts.leg1_DESTINATION_ARRIVAL_DATE, " +
                        " ts.leg1_SERVICE_NAME, " +
                        " ts.leg2_SCHEDULE_ID, " +
                        " ts.leg2_CARRIER_ID, " +
                        " ts.leg2_COMPANY_NAME, " +
                        " ts.leg2_VESSEL_NAME, " +
                        " ts.leg2_VOYAGE_NUMBER, " +
                        " ts.leg2_LLOYDS_NUMBER, " +
                        " ts.leg2_LOAD_PORT_ID, " +
                        " ts.leg2_LOAD_PORT_DESCRIPTION, " +
                        " ts.leg2_LOAD_PORT_UN_CODE, " +
                        " ts.leg2_LOAD_DEPARTURE_DATE, " +
                        " ts.leg2_DESTINATION_PORT_ID, " +
                        " ts.leg2_DESTINATION_PORT_DESCRIPTION, " +
                        " ts.leg2_DESTINATION_PORT_UN_CODE, " +
                        " ts.leg2_DESTINATION_ARRIVAL_DATE, " +
                        " ts.leg2_SERVICE_NAME " +
                        "FROM %s os " +
                        "LEFT OUTER JOIN %s ts " +
                        "ON ts.leg1_LOAD_PORT_ID = os.LOAD_PORT_ID " +
                        "AND ts.leg1_LOAD_DEPARTURE_DATE = os.LOAD_DEPARTURE_DATE  " +
                        "AND ts.leg1_VESSEL_NAME = os.VESSEL_NAME " +
                        "AND ts.leg1_SERVICE_NAME = os.SERVICE_NAME " +
                        "AND ts.leg2_DESTINATION_PORT_ID = os.DESTINATION_PORT_ID " +
                        "AND ts.leg2_DESTINATION_ARRIVAL_DATE = os.DESTINATION_ARRIVAL_DATE "
                , PORT_PAIR_VIEW, VALID_TS_VIEW);
        return createDatasetFromSql(sparkSession, sqlCode, DIRECT_WITH_TS_VIEW);
    }


    public static Dataset<Row> createDatasetFromSql(SparkSession sparkSession, String sqlCode, String resultViewName) {
        Dataset<Row> resultDataset = sparkSession.sql(sqlCode);
        persistDataset(resultDataset, resultViewName);
        return resultDataset;
    }

    public static void persistDataset(Dataset dataset, String viewName) {
        dataset.persist(STORAGE_LEVEL);
        dataset.createOrReplaceTempView(viewName);
        //TODO: Log event
        log.info("Row count {} from view {}", dataset.count(), viewName);
    }

    public static JavaRDD<ElasticSearchOSRecord> createDirectWithTransshipment(SparkSession sparkSession) {
        createServiceLoadPostFromPostPair(sparkSession);
        createDestinationLegs(sparkSession);
        createPortPairsWithLegs(sparkSession);
        createPotentialTransshipments(sparkSession);
        createValidTransshipments(sparkSession);
        Dataset<Row> directWithTs =  createDirectPortPairWithValidTransshipments(sparkSession);
        return mapDirectPortPairWithTransshipmentDatasetToJavaRDD(directWithTs);
    }

    public static JavaRDD<ElasticSearchOSRecord> mapDirectPortPairDatasetToJavaRDD(Dataset<Row> directPortPair) {
        return directPortPair.map(directPortPairOnlyMap, Encoders.bean(ElasticSearchOSRecord.class)).toJavaRDD();
    }

    public static JavaRDD<ElasticSearchOSRecord> mapDirectPortPairWithTransshipmentDatasetToJavaRDD(Dataset<Row> directPortPairWithTranshipment) {
        return directPortPairWithTranshipment.map(sqlResultsToOSRecord, Encoders.bean(ElasticSearchOSRecord.class)).toJavaRDD();
    }

}

