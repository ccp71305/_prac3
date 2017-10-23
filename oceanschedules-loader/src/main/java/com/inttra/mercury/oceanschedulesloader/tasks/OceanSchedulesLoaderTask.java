package com.inttra.mercury.oceanschedulesloader.tasks;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedulesloader.model.OSRecordFieldIndex;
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
import com.inttra.mercury.oceanschedulesloader.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedulesloader.model.OSRecord;
import com.inttra.mercury.oceanschedulesloader.utility.CSVReader;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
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
    private final char DELIMITOR = ';';
    private final String ES_RESOURCE = "es.resource";


    private final Function fileToOSRecord = (Function<String, OSRecord>) line -> {
        List<String> parsedLine = CSVReader.parseLine(line, DELIMITOR);
        if (parsedLine.size() > 1) {
            return new OSRecord(
                    parsedLine.get(OSRecordFieldIndex.SCHEDULE_ID.getIndex()),
                    parsedLine.get(OSRecordFieldIndex.CARRIER_ID.getIndex()),
                    parsedLine.get(OSRecordFieldIndex.COMPANY_NAME.getIndex()),
                    parsedLine.get(OSRecordFieldIndex.VESSEL_NAME.getIndex()),
                    parsedLine.get(OSRecordFieldIndex.VOYAGE_NUMBER.getIndex()),
                    parsedLine.get(OSRecordFieldIndex.LLOYDS_NUMBER.getIndex()),
                    parsedLine.get(OSRecordFieldIndex.LOAD_PORT_ID.getIndex()),
                    parsedLine.get(OSRecordFieldIndex.LOAD_PORT_DESCRIPTION.getIndex()),
                    parsedLine.get(OSRecordFieldIndex.LOAD_PORT_UN_CODE.getIndex()),
                    parsedLine.get(OSRecordFieldIndex.LOAD_DEPARTURE_DATE.getIndex()),
                    parsedLine.get(OSRecordFieldIndex.DESTINATION_PORT_ID.getIndex()),
                    parsedLine.get(OSRecordFieldIndex.DESTINATION_PORT_DESCRIPTION.getIndex()),
                    parsedLine.get(OSRecordFieldIndex.DESTINATION_PORT_UN_CODE.getIndex()),
                    parsedLine.get(OSRecordFieldIndex.DESTINATION_ARRIVAL_DATE.getIndex()),
                    parsedLine.get(OSRecordFieldIndex.SERVICE_NAME.getIndex()),
                    null);
        } else {
            log.warn("Line format error. Line -> '{}'", line);
            return new OSRecord();
        }
    };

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

        mapper.setPropertyNamingStrategy(PropertyNamingStrategy.CAMEL_CASE_TO_LOWER_CASE_WITH_UNDERSCORES);
    }

    private OSRecord createOSRecord(Row row, String prefix) {
        return new OSRecord(
                row.getAs(prefix + "SCHEDULE_ID"),
                row.getAs(prefix + "CARRIER_ID"),
                row.getAs(prefix + "COMPANY_NAME"),
                row.getAs(prefix + "VESSEL_NAME"),
                row.getAs(prefix + "VOYAGE_NUMBER"),
                row.getAs(prefix + "LLOYDS_NUMBER"),
                row.getAs(prefix + "LOAD_PORT_ID"),
                row.getAs(prefix + "LOAD_PORT_DESCRIPTION"),
                row.getAs(prefix + "LOAD_PORT_UN_CODE"),
                row.getAs(prefix + "LOAD_DEPARTURE_DATE"),
                row.getAs(prefix + "DESTINATION_PORT_ID"),
                row.getAs(prefix + "DESTINATION_PORT_DESCRIPTION"),
                row.getAs(prefix + "DESTINATION_PORT_UN_CODE"),
                row.getAs(prefix + "DESTINATION_ARRIVAL_DATE"),
                row.getAs(prefix + "SERVICE_NAME"),
                null);
    }

    private Map<String, Object> createLeg(Row row, int sequence) {
        String prefix = "";
        switch (sequence) {
            case 1:
                prefix = "leg1_";
                break;
            case 2:
                prefix = "leg2_";
                break;
            default:
                return null;
        }
        OSRecord leg = createOSRecord(row, prefix);
        Map<String, Object> leg1Map = mapper.convertValue(leg, Map.class);
        leg1Map.remove("legs");
        leg1Map.put("sequence", sequence);
        return leg1Map;
    }

    private void addSparkConf(String indexName) {
        String es_resource = indexName + "/" + oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_resource();
        sparkConf.set(ES_RESOURCE, es_resource);
    }

    private Dataset<Row> createOSDataset(SparkSession ss, JavaRDD<OSRecord> rdd_records ) {
        Dataset<Row> osData = ss.createDataFrame(rdd_records, OSRecord.class);
        osData.createOrReplaceTempView("os");
        log.info("Created OS");
        return osData;
    }

    private Dataset<Row> createDatasetBySql(SparkSession ss, String sql, String tempView ) {
        Dataset<Row> dataset = ss.sql(sql);
        dataset.createOrReplaceTempView(tempView);
        return dataset;
    }


    private Dataset<Row> createDatasetByFilter(Dataset<Row> sourceDataset, String filter, String tempView ) {
        Dataset<Row> dataset = sourceDataset.filter(filter);
        dataset.createOrReplaceTempView(tempView);
        return dataset;
    }

    public void loadOceanSchedulesData(String indexName) {
        addSparkConf(indexName);

        String sourceFile = oceanSchedulesLoaderConfig.getS3Config().getFileStashLocation() + "/" + oceanSchedulesLoaderConfig.getS3Config().getS3OSCarrierDataObjectName();
        log.info("Uploading file {} into ES Resource {}", sourceFile, sparkConf.get(ES_RESOURCE));

        try (JavaSparkContext jsc = new JavaSparkContext(sparkConf)) {

            JavaRDD<OSRecord> rdd_records = jsc.textFile(sourceFile).map(fileToOSRecord);

            try (SparkSession ss = SparkSession.builder().sparkContext(jsc.sc()).getOrCreate()) {
                MapFunction sqlResultsToOSRecord = (MapFunction<Row, OSRecord>) row -> {
                    List<Map<String, Object>> legs = new ArrayList<>();
                    OSRecord rec = createOSRecord(row, "direct_");
                    if (row.<String>getAs("leg1_SCHEDULE_ID") != null &&
                            !row.<String>getAs("leg1_SCHEDULE_ID").isEmpty()) {
                        legs.add(createLeg(row,1));
                        legs.add(createLeg(row,2));
                    }
                    rec.setLEGS(legs);
                    return rec;
                };

                Dataset<Row> osData = createOSDataset(ss, rdd_records);

                Dataset<Row> allServiceLoadPort = createDatasetBySql(ss, OSLoaderSqlStatements.UNIQUE_CARRIER_SERVICE_LOAD_PORT.getSql(),"all_srv_lp");

                Dataset<Row> carriers = createDatasetBySql(ss, OSLoaderSqlStatements.UNIQUE_CARRIER.getSql(),"carrier_list");
                List<String> carrierList = carriers.map(row -> row.mkString(), Encoders.STRING()).collectAsList();
                log.info("Carrier List: {}", carriers);

                // TODO: Get list of excluded carriers
                Set<String> excludedCarriers = new HashSet<>();

                for (String carrier : carrierList) {
                    String filter = "carrier_id = " + carrier;
                    Dataset<Row> carrierData = createDatasetByFilter(osData, filter ,"lp");

                    JavaRDD<OSRecord> es_upload;
                    if (!excludedCarriers.contains(carrier)) {

                        createDatasetByFilter(allServiceLoadPort, filter, "srv_lp");

                        createDatasetBySql(ss, OSLoaderSqlStatements.GET_DESTINATION_LEGS.getSql(),"dp");

                        createDatasetBySql(ss, OSLoaderSqlStatements.GET_ALL_LEGS.getSql(), "all_legs");

                        createDatasetBySql(ss, OSLoaderSqlStatements.GET_TS_LEGS.getSql(), "ts_legs");

                        Dataset<Row> direct_and_ts = createDatasetBySql(ss, OSLoaderSqlStatements.GET_DIRECT_AND_TS.getSql(), "direct_and_ts");

                        es_upload = direct_and_ts.map(sqlResultsToOSRecord,Encoders.bean(OSRecord.class)).toJavaRDD();
                    } else {
                        es_upload = carrierData.map(sqlResultsToOSRecord,Encoders.bean(OSRecord.class)).toJavaRDD();
                    }
                    JavaEsSpark.saveToEs(es_upload, sparkConf.get("es.resource"));
                }
            }
        }
        log.info("Upload completed");
    }
}