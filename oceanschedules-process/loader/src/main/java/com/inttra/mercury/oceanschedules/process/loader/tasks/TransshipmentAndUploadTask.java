package com.inttra.mercury.oceanschedules.process.loader.tasks;

import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.GeographyService;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.common.spark.SparkConfigKeys;
import com.inttra.mercury.oceanschedules.process.loader.config.ElasticSearchConfig;
import com.inttra.mercury.oceanschedules.process.loader.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedules.process.loader.config.S3Config;
import com.inttra.mercury.oceanschedules.process.loader.config.SparkConfig;
import com.inttra.mercury.oceanschedules.process.loader.model.ElasticSearchOSRecord;
import com.inttra.mercury.oceanschedules.process.loader.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.process.loader.util.ElasticSearchUtil;
import com.inttra.mercury.oceanschedules.process.loader.util.SparkUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.api.java.function.MapFunction;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Encoders;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.elasticsearch.spark.rdd.api.java.JavaEsSpark;

import java.io.FileNotFoundException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * This class will
 * 1. Create new Elasticsearch index
 * 2. Load most recent valid port pairs from S3
 * 3. Create transshipments, if needed
 * 4. Upload result to new Elasticsearch index
 * 5. Reassign Elasticsearch alias to new index (remove from old and assign to new)
 */
@Slf4j
public class TransshipmentAndUploadTask {

    public static final String S3A_PREFIX = "s3a://";
    private static final String SPARK_APP_NAME = "osLoaderProcessor";

    private final OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;
    private final S3WorkspaceService s3WorkspaceService;
    private final ElasticSearchUtil elasticsearchUtil;
    private GeographyService geographyService;

    @Inject
    public TransshipmentAndUploadTask(OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig,
                                      S3WorkspaceService s3WorkspaceService,
                                      ElasticSearchUtil elasticsearchUtil,
                                      GeographyService geographyService) {
        this.oceanSchedulesLoaderConfig = oceanSchedulesLoaderConfig;
        this.s3WorkspaceService = s3WorkspaceService;
        this.elasticsearchUtil = elasticsearchUtil;
        this.geographyService = geographyService;
    }

    /**
     * This method will perform the following tasks:
     * 1. Create new Elasticsearch index
     * 2. Load most recent valid port pairs from S3
     * 3. Create transshipments, if needed
     * 4. Upload result to new Elasticsearch index
     * 5. Reassign Elasticsearch alias to new index (remove from old and assign to new)
     *
     * @param scac - Scac code of the carrier to be processed
     * @throws Exception - Exception is thrown on error
     */
    public void process(String scac) throws Exception {
        try {
            if (Strings.isNullOrEmpty(scac)) {
                throw new IllegalArgumentException("SCAC code cannot be null or empty");
            }
            log.info(String.format("OS Loader Processor - Started for SCAC: %s", scac));
            final ZonedDateTime processDateTime = ZonedDateTime.now(ZoneId.of("UTC"));
            final String s3WorkspaceBucket = oceanSchedulesLoaderConfig.getS3Config().getS3WorkspaceBucket();
            final String carrierCurrentFolder = concatenateByS3PathDelimiter(oceanSchedulesLoaderConfig.getS3Config().getS3CurrentPath(), scac);
            if (carrierHasData(s3WorkspaceBucket, carrierCurrentFolder)) {
                final String newIndexName = elasticsearchUtil.createCarrierDatetimeIndex(scac, processDateTime);

                // delete index is exception is thrown
                try {
                    uploadToEs(scac, newIndexName);
                } catch (Exception e) {
                    elasticsearchUtil.deleteIndex(newIndexName);
                    throw e;
                }
                elasticsearchUtil.assignAliasToMostRecentIndex(scac);
                elasticsearchUtil.deleteExpiredIndices(scac);
            }

            // TODO: Make this an event for event tracking api
            log.info("OS Loader Processor - Completed");
        } catch (Exception e) {
            // TODO: Make this an event for event tracking api
            log.info("OS Loader Processor - Failed");
            throw e;
        }
    }

    private boolean carrierHasData(String sourceBucket, String carrierFolder) {
        // Ensure path ends with a path separator
        String carrierPath = concatenateByS3PathDelimiter(carrierFolder,"");
        List<S3ObjectSummary> s3Objects = s3WorkspaceService.getS3Objects(sourceBucket, carrierPath);
        if (s3Objects.size() == 0) {
            String s3Location = S3A_PREFIX + concatenateByS3PathDelimiter(sourceBucket, carrierPath);
            log.warn(String.format("Could not find files in S3 Path %s", s3Location));
            return false;
        }
        return true;
    }

    @Deprecated
    private void createTransshipmentsAndUploadToES(String scac, String newIndexName) throws FileNotFoundException {
        SparkConf conf = createSparkConf(scac, newIndexName);
        try (JavaSparkContext javaSparkContext = new JavaSparkContext(conf)) {
            try (SparkSession sparkSession = SparkSession.builder().sparkContext(javaSparkContext.sc()).getOrCreate()) {

                JavaRDD<ElasticSearchOSRecord> esUpload;
                Dataset<Row> portPairs = createPortPairDataset(sparkSession, scac);

                long portPairCount = portPairs.count();
                log.info(String.format("Port Pairs being processed: %d", portPairCount));
                if (portPairCount == 0) {
                    log.warn("No port-pairs were found in source data.");
                    esUpload = SparkUtil.mapDirectPortPairDatasetToJavaRDD(portPairs);
                } else {
                    createTransshipmentDataset(javaSparkContext, sparkSession);

                    // Get carrier ID from port pairs
                    String carrierId = SparkUtil.getCarrierIdFromPortPairs(portPairs);
                    log.info(String.format("Carrier ID: %s", carrierId));

                    // Get service transshipment port rows for the given carrier ID
                    Dataset<Row> carrierServiceTSFilter = SparkUtil.createServiceTsPortForCarrier(sparkSession, carrierId);


                    // If service transshipment port rows are found, then create transshipments and upload to elasticsearch
                    // Otherwise upload to elasticsearch without transshipments
                    if (carrierServiceTSFilter.count() > 0) {
                        esUpload = SparkUtil.createDirectWithTransshipment(sparkSession);
                    } else {
                        esUpload = SparkUtil.mapDirectPortPairDatasetToJavaRDD(portPairs);
                    }
                }
                log.info(String.format("Total Port Pairs being saved: %d", esUpload.count()));
                JavaEsSpark.saveToEs(esUpload, conf.get(SparkConfigKeys.ES_RESOURCE.getKey()));
            }
        }
    }

    private SparkConf createSparkConf(String scac, String indexName) {
        String appName = SPARK_APP_NAME + "_" + scac;
        Class[] registeredClasses = new Class[]{SparkPortPairSchedule.class};
        SparkConfig sparkConfig = oceanSchedulesLoaderConfig.getSparkConfig();
        ElasticSearchConfig esConfig = oceanSchedulesLoaderConfig.getEsConfig();

        return SparkUtil.createSparkConf(appName, indexName, sparkConfig, esConfig, registeredClasses);
    }

    private Dataset<Row> createPortPairDataset(SparkSession sparkSession, String scac) throws FileNotFoundException {
        S3Config s3Config = oceanSchedulesLoaderConfig.getS3Config();
        final String s3WorkspaceBucket = s3Config.getS3WorkspaceBucket();
        final String currentFolder = s3Config.getS3CurrentPath();
        final String carrierCurrentFolder = concatenateByS3PathDelimiter(currentFolder, scac);

        String sourceFolder = getLatestCarrierSubFolder(s3WorkspaceBucket, carrierCurrentFolder);
        sourceFolder = createSparkPath(s3WorkspaceBucket, sourceFolder);
        log.info(String.format("Reading from %s", sourceFolder));

        return SparkUtil.createPortPairDataset(sparkSession, sourceFolder);
    }

    /**
     * Assumes folders have following format: scac/YYYYMMDD/uuid/part-filenames
     * Will order subfolders of /scac in ascending date order and return last element of list
     *
     * @param bucket - Source S3 bucket name
     * @param carrierFolder - Path location of carrier folder (upt to scac)
     * i.e. os/current_port_pairs/scac
     * @return String containing the most recent date sub folder
     * i.e. os/current_port_pairs/scac/20180501
     */
    private String getLatestCarrierSubFolder(String bucket, String carrierFolder) throws FileNotFoundException {
        List<String> subFolders = s3WorkspaceService.listSubFolders(bucket, carrierFolder);
        if (subFolders == null || subFolders.size() == 0) {
            String s3Location = S3A_PREFIX + concatenateByS3PathDelimiter(bucket, carrierFolder);
            throw new FileNotFoundException(String.format("Could not find any carrier port pair files in S3 Path %s", s3Location));
        }
        Collections.sort(subFolders);
        return subFolders.get(subFolders.size() - 1);
    }

    @SuppressWarnings("unchecked")
    private void createTransshipmentDataset(JavaSparkContext javaSparkContext, SparkSession sparkSession) {
        S3Config s3Config = oceanSchedulesLoaderConfig.getS3Config();
        final String s3TransshipmentBucket = s3Config.getS3ConfigBucket();
        final String s3TransshipmentFile = s3Config.getS3ServiceTranshipment();
        String s3SourceFile = S3A_PREFIX + concatenateByS3PathDelimiter(s3TransshipmentBucket, s3TransshipmentFile);
        SparkUtil.createTransshipmentDataset(javaSparkContext, sparkSession, s3SourceFile);
    }

    private String createSparkPath(String sourceBucket, String carrierSourceFolder) {
        String path = S3A_PREFIX + concatenateByS3PathDelimiter(sourceBucket, carrierSourceFolder);
        return concatenateByS3PathDelimiter(path, "*") + S3WorkspaceService.S3_PATH_DELIMITER;
    }

    private String concatenateByS3PathDelimiter(String folder, String filename) {
        String path = folder;
        if (!path.endsWith(S3WorkspaceService.S3_PATH_DELIMITER)) {
            path += S3WorkspaceService.S3_PATH_DELIMITER;
        }
        path += filename;
        return path;
    }

    private final MapFunction<Row, InttraSchedule> portPairToInttraAPIMap = (MapFunction<Row, InttraSchedule>) row -> {
        Integer loadPortId = row.getAs("loadPortLocationId");
        Geography loadPort = geographyService.getGeographyById(loadPortId).orElse(new Geography());

        Integer destPortId = row.getAs("destinationPortLocationId");
        Geography destPort = geographyService.getGeographyById(destPortId).orElse(new Geography());

        String loadPortDepartureDate = row.getAs("loadPortDepartureDate");
        String destPortArrivalDate = row.getAs("destinationPortArrivalDate");
        LocalDateTime departureDate = null;
        LocalDateTime arrivalDate = null;
        int duration = 0;

        if (loadPortDepartureDate != null && destPortArrivalDate != null) {
            departureDate = LocalDateTime.parse(loadPortDepartureDate);
            arrivalDate = LocalDateTime.parse(destPortArrivalDate);
            duration = (int) Duration.between(departureDate.toLocalDate().atStartOfDay(), arrivalDate.toLocalDate().atStartOfDay()).plusDays(1).toDays();
        }

        return new InttraSchedule(
                Objects.toString(row.getAs("shortenedScheduleId")),
                row.getAs("scacCode"),
                row.getAs("companyName"),
                row.getAs("serviceName"),
                row.getAs("vesselName"),
                row.getAs("voyageNumber"),
                row.getAs("lloydsNumber"),
                row.getAs("loadPortUnLocCode"),
                loadPort.getCountryName(),
                loadPort.getLocationName(),
                loadPort.getSubdivisionName(),
                null,
                row.getAs("destinationPortUnLocCode"),
                destPort.getCountryName(),
                destPort.getSubdivisionName(),
                destPort.getLocationName(),
                null,
                departureDate,
                arrivalDate,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                duration,
                "direct",
                Collections.emptyList());
    };

    private void uploadToEs(String scac, String newIndexName) throws FileNotFoundException {
        SparkConf conf = createSparkConf(scac, newIndexName);
        try (JavaSparkContext javaSparkContext = new JavaSparkContext(conf)) {
            try (SparkSession sparkSession = SparkSession.builder().sparkContext(javaSparkContext.sc()).getOrCreate()) {

                Dataset<Row> portPairs = createPortPairDataset(sparkSession, scac);
                JavaRDD<InttraSchedule> esUpload = portPairs.map(portPairToInttraAPIMap, Encoders.bean(InttraSchedule.class)).toJavaRDD();
                log.info(String.format("Total Port Pairs being saved: %d", esUpload.count()));
                JavaEsSpark.saveToEs(esUpload, conf.get(SparkConfigKeys.ES_RESOURCE.getKey()));
            }
        }
    }
}
