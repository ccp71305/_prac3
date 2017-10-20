package com.inttra.mercury.oceanschedulesloader.tasks;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedulesloader.model.OSRecordFieldIndex;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.api.java.function.Function;
import org.elasticsearch.spark.rdd.api.java.JavaEsSpark;
import com.inttra.mercury.oceanschedulesloader.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedulesloader.model.OSRecord;
import com.inttra.mercury.oceanschedulesloader.utility.CSVReader;

import java.util.List;

/**
 * This class will manage the loading of OS data file into Elasticsearch index
 * - Calculates TS records
 * - Matches TS records with OS data records
 * - Loads OS data + TS into an ES index
 * This class assumes the S3 configuration object is not null
 * and all required fields are not null or empty
 */
@Slf4j
public class OceanSchedulesLoaderTask {

    private final SparkConf sparkConf;
    private final OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;

    @Inject
    public OceanSchedulesLoaderTask(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig) {
        this.oceanSchedulesLoaderConfig = oceanSchedulesLoaderConfig;

        sparkConf = new SparkConf().setAppName("OSLoader").setMaster("local[*]");
        sparkConf.set("es.nodes", oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_node()
                + ":" + oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_port());
        sparkConf.set("es.nodes.wan.only", "true");
        sparkConf.set("es.nodes.discovery", "false");
        sparkConf.set("es.nodes.ingest.only", "false");
    }

    public void loadOceanSchedulesData(String indexName) {
        String es_resource = indexName + "/" + oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_resource();
        sparkConf.set("es.resource", es_resource);
        String file = oceanSchedulesLoaderConfig.getS3Config().getOsCarrierDataFileStashLocation() + "/" + oceanSchedulesLoaderConfig.getS3Config().getS3OSCarrierDataObjectName();
        log.info("Uploading file {} into ES Resource {}", file, es_resource);

        JavaSparkContext jsc = new JavaSparkContext(sparkConf);
        Function mapFunction = (Function<String, OSRecord>) line -> {
            List<String> parsedLine = CSVReader.parseLine(line, ";".charAt(0));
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
                        parsedLine.get(OSRecordFieldIndex.SERVICE_NAME.getIndex()));
            } else {
                log.warn("Line format error -> {}", line);
                return new OSRecord();
            }
        };
        JavaRDD<OSRecord> rdd_records = (JavaRDD<OSRecord>) jsc.textFile(file).map(mapFunction);
        JavaEsSpark.saveToEs(rdd_records, sparkConf.get("es.resource"));
        log.info("Upload completed");
    }
}