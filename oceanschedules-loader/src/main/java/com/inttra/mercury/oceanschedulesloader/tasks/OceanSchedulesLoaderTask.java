package com.inttra.mercury.oceanschedulesloader.tasks;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedulesloader.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedulesloader.model.OSRecord;
import com.inttra.mercury.oceanschedulesloader.model.ElasticSearchOSRecord;
import com.inttra.mercury.oceanschedulesloader.model.OSRecordFieldIndex;
import com.inttra.mercury.oceanschedulesloader.model.ServicesTransshipmentPort;
import com.inttra.mercury.oceanschedulesloader.utility.CSVReader;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.api.java.function.Function;
import org.apache.spark.api.java.function.MapFunction;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Encoders;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.elasticsearch.spark.rdd.api.java.JavaEsSpark;

import java.io.IOException;
import java.io.Serializable;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * This class will manage the loading of OS data file into Elasticsearch index
 * - Calculates TS records
 * - Matches TS records with OS data records
 * - Loads OS data + TS into an ES index
 * This class assumes the S3 configuration object is not null
 * and all required fields are not null or empty
 */
@Slf4j
public class OceanSchedulesLoaderTask implements Serializable {

    private final SparkConf sparkConf;
    private final OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;
    private final ObjectMapper mapper = new ObjectMapper();
    private final char IFC_DELIMITER = ';';
    private final String SERIVCE_TRANSSHIPMENT_DELIMITER = "\t";
    private final String ES_RESOURCE = "es.resource";

    @Inject
    public OceanSchedulesLoaderTask(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig) {
        this.oceanSchedulesLoaderConfig = oceanSchedulesLoaderConfig;

        sparkConf = new SparkConf().setAppName("OSLoader").setMaster("local[*]");

        sparkConf.set("es.nodes", oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_node()
                + ":" + oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_port());
        sparkConf.set("es.nodes.wan.only", "true");
        sparkConf.set("es.nodes.discovery", "false");
        sparkConf.set("es.nodes.ingest.only", "false");
        sparkConf.set("spark.hadoop.validateOutputSpecs", "false");
        sparkConf.set("spark.executor.memory", "15g");
        sparkConf.set("spark.driver.memory", "15g");
        sparkConf.set("spark.local.dir", "/app/tmp");

        mapper.setPropertyNamingStrategy(PropertyNamingStrategy.CAMEL_CASE_TO_LOWER_CASE_WITH_UNDERSCORES);
    }

    private void addTosparkConf(String key, String value) {
        sparkConf.set(key, value);
    }

    // TODO:Refactor this method into smaller methods
    public void loadOceanSchedulesData(String indexName, OceanSchedulesS3FileGrabberTask oceanSchedulesS3FileGrabberTask) throws IOException {
        addTosparkConf(ES_RESOURCE, indexName + "/" + oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_resource());

        try (JavaSparkContext jsc = new JavaSparkContext(sparkConf)) {

            Function fileToOSRecord = (Function<String, OSRecord>) line -> {
                List<String> parsedLine = CSVReader.parseLine(line, IFC_DELIMITER);
                if (parsedLine.size() > 1) {
                    try {
                        return new OSRecord(
                                parsedLine.get(OSRecordFieldIndex.SCHEDULE_ID.getIndex()),
                                Long.parseLong(parsedLine.get(OSRecordFieldIndex.CARRIER_ID.getIndex())),
                                parsedLine.get(OSRecordFieldIndex.COMPANY_NAME.getIndex()),
                                parsedLine.get(OSRecordFieldIndex.VESSEL_NAME.getIndex()),
                                parsedLine.get(OSRecordFieldIndex.VOYAGE_NUMBER.getIndex()),
                                parsedLine.get(OSRecordFieldIndex.LLOYDS_NUMBER.getIndex()),
                                Long.parseLong(parsedLine.get(OSRecordFieldIndex.LOAD_PORT_ID.getIndex())),
                                parsedLine.get(OSRecordFieldIndex.LOAD_PORT_DESCRIPTION.getIndex()),
                                parsedLine.get(OSRecordFieldIndex.LOAD_PORT_UN_CODE.getIndex()),
                                Timestamp.valueOf(parsedLine.get(OSRecordFieldIndex.LOAD_DEPARTURE_DATE.getIndex())),
                                Long.parseLong(parsedLine.get(OSRecordFieldIndex.DESTINATION_PORT_ID.getIndex())),
                                parsedLine.get(OSRecordFieldIndex.DESTINATION_PORT_DESCRIPTION.getIndex()),
                                parsedLine.get(OSRecordFieldIndex.DESTINATION_PORT_UN_CODE.getIndex()),
                                Timestamp.valueOf(parsedLine.get(OSRecordFieldIndex.DESTINATION_ARRIVAL_DATE.getIndex())),
                                parsedLine.get(OSRecordFieldIndex.SERVICE_NAME.getIndex()),
                                null);
                    } catch (Exception e) {
                        log.warn("Parse exception: " + e.toString());
                        return new OSRecord();
                    }
                } else {
                    log.warn("Line format error. Line -> '{}'", line);
                    return new OSRecord();
                }
            };

            Function fileToServicesTransshipmentPort = (Function<String, ServicesTransshipmentPort>) line -> {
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
                            return new ServicesTransshipmentPort(
                                    servicesTSFields[0].trim(),
                                    servicesTSFields[1].trim(),
                                    servicesTSFields[2].trim(),
                                    servicesTSFields[3].trim());
                        }
                        log.warn("Line has empty fields. Line -> '{}'", line);
                    }
                    log.warn("Line does not have 4 fields: " + servicesTSFields.length);
                    log.warn("Line -> '{}'", line);
                }
                log.warn("Line format error. Line -> '{}'", line);
                return new ServicesTransshipmentPort();
            };

            String osSourceFile = oceanSchedulesLoaderConfig.getS3Config().getFileStashLocation() + "/" + oceanSchedulesLoaderConfig.getS3Config().getS3OSCarrierDataObjectName();
            log.info("Uploading file {} into ES Resource {}", osSourceFile, sparkConf.get(ES_RESOURCE));

            JavaRDD<OSRecord> os_rdd_records = jsc.textFile(osSourceFile).map(fileToOSRecord);
            log.info("Created OS RDD");

            // Get list of excluded carriers
            Set<String> excludedCarriers = oceanSchedulesS3FileGrabberTask.getExcludedCarriers(oceanSchedulesLoaderConfig.getS3Config());
            log.info("Excluded Carrier List: {}", excludedCarriers);

            try (SparkSession ss = SparkSession.builder().sparkContext(jsc.sc()).getOrCreate()) {
                MapFunction sqlResultsToOSRecord = (MapFunction<Row, ElasticSearchOSRecord>) row -> {
                    List<Map<String, Object>> legs = new ArrayList<>();
                    ElasticSearchOSRecord rec = new ElasticSearchOSRecord(
                            row.getAs("direct_SCHEDULE_ID"),
                            Long.toString(row.getAs("direct_CARRIER_ID")),
                            row.getAs("direct_COMPANY_NAME"),
                            row.getAs("direct_VESSEL_NAME"),
                            row.getAs("direct_VOYAGE_NUMBER"),
                            row.getAs("direct_LLOYDS_NUMBER"),
                            Long.toString(row.getAs("direct_LOAD_PORT_ID")),
                            row.getAs("direct_LOAD_PORT_DESCRIPTION"),
                            row.getAs("direct_LOAD_PORT_UN_CODE"),
                            row.getAs("direct_LOAD_DEPARTURE_DATE").toString(),
                            Long.toString(row.getAs("direct_DESTINATION_PORT_ID")),
                            row.getAs("direct_DESTINATION_PORT_DESCRIPTION"),
                            row.getAs("direct_DESTINATION_PORT_UN_CODE"),
                            row.getAs("direct_DESTINATION_ARRIVAL_DATE").toString(),
                            row.getAs("direct_SERVICE_NAME"),
                            null);

                    if (row.<String>getAs("leg1_SCHEDULE_ID") != null &&
                            !row.<String>getAs("leg1_SCHEDULE_ID").isEmpty()) {
                        ElasticSearchOSRecord leg1 = new ElasticSearchOSRecord(
                                row.getAs("leg1_SCHEDULE_ID"),
                                Long.toString(row.getAs("leg1_CARRIER_ID")),
                                row.getAs("leg1_COMPANY_NAME"),
                                row.getAs("leg1_VESSEL_NAME"),
                                row.getAs("leg1_VOYAGE_NUMBER"),
                                row.getAs("leg1_LLOYDS_NUMBER"),
                                Long.toString(row.getAs("leg1_LOAD_PORT_ID")),
                                row.getAs("leg1_LOAD_PORT_DESCRIPTION"),
                                row.getAs("leg1_LOAD_PORT_UN_CODE"),
                                row.getAs("leg1_LOAD_DEPARTURE_DATE").toString(),
                                Long.toString(row.getAs("leg1_DESTINATION_PORT_ID")),
                                row.getAs("leg1_DESTINATION_PORT_DESCRIPTION"),
                                row.getAs("leg1_DESTINATION_PORT_UN_CODE"),
                                row.getAs("leg1_DESTINATION_ARRIVAL_DATE").toString(),
                                row.getAs("leg1_SERVICE_NAME"),
                                null);
                        Map<String, Object> leg1Map = mapper.convertValue(leg1, Map.class);
                        leg1Map.remove("legs");
                        leg1Map.put("sequence", 1);
                        legs.add(leg1Map);

                        ElasticSearchOSRecord leg2 = new ElasticSearchOSRecord(
                                row.getAs("leg2_SCHEDULE_ID"),
                                Long.toString(row.getAs("leg2_CARRIER_ID")),
                                row.getAs("leg2_COMPANY_NAME"),
                                row.getAs("leg2_VESSEL_NAME"),
                                row.getAs("leg2_VOYAGE_NUMBER"),
                                row.getAs("leg2_LLOYDS_NUMBER"),
                                Long.toString(row.getAs("leg2_LOAD_PORT_ID")),
                                row.getAs("leg2_LOAD_PORT_DESCRIPTION"),
                                row.getAs("leg2_LOAD_PORT_UN_CODE"),
                                row.getAs("leg2_LOAD_DEPARTURE_DATE").toString(),
                                Long.toString(row.getAs("leg2_DESTINATION_PORT_ID")),
                                row.getAs("leg2_DESTINATION_PORT_DESCRIPTION"),
                                row.getAs("leg2_DESTINATION_PORT_UN_CODE"),
                                row.getAs("leg2_DESTINATION_ARRIVAL_DATE").toString(),
                                row.getAs("leg2_SERVICE_NAME"),
                                null);
                        Map<String, Object> leg2Map = mapper.convertValue(leg2, Map.class);
                        leg2Map.remove("legs");
                        leg2Map.put("sequence", 2);
                        legs.add(leg2Map);
                    }
                    rec.setLEGS(legs);
                    return rec;
                };

                MapFunction excludedRowToOSRecord = (MapFunction<Row, ElasticSearchOSRecord>) row -> {
                    return new ElasticSearchOSRecord(
                            row.getAs("SCHEDULE_ID"),
                            Long.toString(row.getAs("CARRIER_ID")),
                            row.getAs("COMPANY_NAME"),
                            row.getAs("VESSEL_NAME"),
                            row.getAs("VOYAGE_NUMBER"),
                            row.getAs("LLOYDS_NUMBER"),
                            Long.toString(row.getAs("LOAD_PORT_ID")),
                            row.getAs("LOAD_PORT_DESCRIPTION"),
                            row.getAs("LOAD_PORT_UN_CODE"),
                            row.getAs("LOAD_DEPARTURE_DATE").toString(),
                            Long.toString(row.getAs("DESTINATION_PORT_ID")),
                            row.getAs("DESTINATION_PORT_DESCRIPTION"),
                            row.getAs("DESTINATION_PORT_UN_CODE"),
                            row.getAs("DESTINATION_ARRIVAL_DATE").toString(),
                            row.getAs("SERVICE_NAME"),
                            null);
                };

                String servicesTSSourceFileName = oceanSchedulesS3FileGrabberTask.getorCreateServicesTransshipmentFilterFile(oceanSchedulesLoaderConfig.getS3Config());
                JavaRDD<ServicesTransshipmentPort> service_ts_rdd_records = jsc.textFile(servicesTSSourceFileName).map(fileToServicesTransshipmentPort);
                Dataset<Row> allServicesFilter = ss.createDataFrame(service_ts_rdd_records, ServicesTransshipmentPort.class);
                allServicesFilter.persist();
                allServicesFilter.show(1);
                log.info("Created Services TS RDD");

                Dataset<Row> osData = ss.createDataFrame(os_rdd_records, OSRecord.class);
                osData.persist();
                osData.createOrReplaceTempView("os");
                osData.show(1);
                log.info("Created OS");

                Dataset<Row> allServiceLoadPort = ss.sql(OSLoaderSqlStatements.UNIQUE_CARRIER_SERVICE_LOAD_PORT.getSql());
                allServiceLoadPort.persist();
                allServiceLoadPort.createOrReplaceTempView("all_srv_lp");
                allServiceLoadPort.show(1);
                log.info("Created ALL SRV LP");

                Dataset<Row> allDestinationData = ss.sql(OSLoaderSqlStatements.GET_DESTINATION_LEGS.getSql());
                allDestinationData.persist();
                allDestinationData.show(1);
                log.info("Created All Destination Data");

                Dataset<Row> carriers = ss.sql(OSLoaderSqlStatements.UNIQUE_CARRIER.getSql());
                List<String> carrierList = carriers.map(row -> row.mkString(), Encoders.STRING()).collectAsList();
                log.info("Carrier List: {}", carrierList);

                for (String carrier : carrierList) {
                    log.info("Processing carrier ID: {}", carrier);
                    Dataset<Row> carrierData = osData.filter("carrier_id = " + carrier);
                    carrierData.createOrReplaceTempView("lp");

                    //JavaRDD<OSRecordWithLegs> es_upload;
                    JavaRDD<ElasticSearchOSRecord> es_upload;

                    // Only process (find transhipment) for carrier which are not excluded
                    if (!excludedCarriers.contains(carrier)) {
                        Dataset<Row> services_filter = allServicesFilter.filter("carrierId = " + carrier);
                        services_filter.createOrReplaceTempView("services_ts_filter");

                        Dataset<Row> service_lp = allServiceLoadPort.filter("carrier_id = " + carrier);
                        service_lp.createOrReplaceTempView("srv_lp");

                        Dataset<Row> destinationData = allDestinationData.filter("carrier_id = " + carrier);
                        destinationData.createOrReplaceTempView("dp");

                        Dataset<Row> all_legs = ss.sql(OSLoaderSqlStatements.GET_ALL_LEGS.getSql());
                        all_legs.createOrReplaceTempView("all_legs");

                        Dataset<Row> ts_legs = ss.sql(OSLoaderSqlStatements.GET_TS_LEGS.getSql());
                        ts_legs.createOrReplaceTempView("ts_legs");

                        Dataset<Row> filtered_ts_legs = ss.sql(OSLoaderSqlStatements.APPLY_SERVICE_FILTER_TS_LEGS.getSql());
                        filtered_ts_legs.createOrReplaceTempView("filtered_ts_legs");

                        Dataset<Row> direct_and_ts = ss.sql(OSLoaderSqlStatements.GET_DIRECT_AND_TS.getSql());
                        log.info("Save direct + ts to es");

                        es_upload = direct_and_ts.map(sqlResultsToOSRecord, Encoders.bean(ElasticSearchOSRecord.class)).toJavaRDD();
                    } else {
                        es_upload = carrierData.map(excludedRowToOSRecord, Encoders.bean(ElasticSearchOSRecord.class)).toJavaRDD();
                    }
                    JavaEsSpark.saveToEs(es_upload, sparkConf.get("es.resource"));
                }
            }
        }
        log.info("Upload completed");
    }
}
