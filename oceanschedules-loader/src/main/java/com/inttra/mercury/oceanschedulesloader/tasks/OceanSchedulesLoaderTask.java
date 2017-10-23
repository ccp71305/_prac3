package com.inttra.mercury.oceanschedulesloader.tasks;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedulesloader.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedulesloader.model.OSRecord;
import com.inttra.mercury.oceanschedulesloader.utility.CSVReader;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.api.java.function.Function;
import org.elasticsearch.spark.rdd.api.java.JavaEsSpark;

/**
 *
 */
@Slf4j
public class OceanSchedulesLoaderTask {

    public static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";
    private SparkConf sparkConf;
    private OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;

    @Inject
    public OceanSchedulesLoaderTask(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig) {
        this.oceanSchedulesLoaderConfig = oceanSchedulesLoaderConfig;

        sparkConf = new SparkConf().setAppName("OSLoader").setMaster("local[*]");
        sparkConf.set("es.nodes", oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_node() +
                ":" + oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_port());
        sparkConf.set("es.nodes.wan.only", "true");
        sparkConf.set("es.nodes.discovery", "false");
        sparkConf.set("es.nodes.ingest.only", "false");
    }

    public boolean loadOceanSchedulesData(String indexName) {
        Boolean loadStatus = false;
        sparkConf.set("es.resource", indexName + "/" + oceanSchedulesLoaderConfig.
                getElasticSearchConfig().getEs_resource());
        String file = oceanSchedulesLoaderConfig.getS3Config().getFileStashLocation() + "/" +
                oceanSchedulesLoaderConfig.getS3Config().getS3ObjectName();

        try {
            JavaSparkContext jsc = new JavaSparkContext(sparkConf);
            Function mapFunction = (Function<String, OSRecord>) line -> {
                List<String> parsedLine = CSVReader.parseLine(line, ";".charAt(0));
                if (parsedLine.size() > 1) {
                    OSRecord sd = new OSRecord(parsedLine.get(0), parsedLine.get(1), parsedLine.get(
                            3), parsedLine.get(4),
                            parsedLine.get(5), parsedLine.get(6), parsedLine.get(7), parsedLine.get(
                            8), parsedLine.get(9),
                            parsedLine.get(13), parsedLine.get(15), parsedLine.get(16),
                            parsedLine.get(17), parsedLine.get(19), parsedLine.get(25));
                    return sd;
                } else {
                    log.error("Line Format Error: " + line);
                    return new OSRecord();
                }
            };
            JavaRDD<OSRecord> rdd_records = (JavaRDD<OSRecord>) jsc.textFile(file).map(mapFunction);
            JavaEsSpark.saveToEs(rdd_records, sparkConf.get("es.resource"));
            loadStatus = true;
        } catch (Exception e) {
            log.error("Load Failed: " + e.getMessage());
        }

        return loadStatus;
    }

}
