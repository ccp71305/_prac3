package com.inttra.mercury.oceanschedules.process.loader.tasks;

import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.GeographyService;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.loader.ModelHelper;
import com.inttra.mercury.oceanschedules.process.loader.config.ElasticSearchConfig;
import com.inttra.mercury.oceanschedules.process.loader.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedules.process.loader.config.SparkConfig;
import com.inttra.mercury.oceanschedules.process.loader.model.ElasticSearchOSRecord;
import com.inttra.mercury.oceanschedules.process.loader.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.process.loader.util.ElasticSearchUtil;
import com.inttra.mercury.oceanschedules.process.loader.util.SparkUtil;
import mockit.Capturing;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import org.apache.spark.SparkConf;
import org.apache.spark.SparkContext;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.api.java.function.MapFunction;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Encoder;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.elasticsearch.spark.rdd.api.java.JavaEsSpark;
import org.junit.Before;
import org.junit.Test;
import org.slf4j.Logger;

import java.io.IOException;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;


public class TransshipmentAndUploadTaskTest {
    private static final String SCAC = "scac";

    private OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;

    @Mocked
    private S3WorkspaceService s3WorkspaceService;

    @Mocked
    private S3ObjectSummary s3ObjectSummary;

    @Mocked
    private ElasticSearchUtil elasticsearchUtil;

    @Mocked
    SparkUtil sparkUtil;

    @Mocked
    SparkConf sparkConf;

    @Mocked
    SparkSession sparkSession;

    @Mocked
    SparkContext sparkContext;

    @Mocked
    JavaSparkContext javaSparkContext;

    @Mocked
    Dataset<Row> dataset;

    @Mocked
    JavaRDD<ElasticSearchOSRecord> osRecordJavaRDD;

    @Mocked
    JavaRDD<InttraSchedule> inttraScheduleJavaRDD;

    @Mocked
    JavaEsSpark javaEsSpark;

    @Mocked
    GeographyService geographyService;

    private TransshipmentAndUploadTask transshipmentAndUploadTask;

    @Before
    public void setUp() throws Exception {
        oceanSchedulesLoaderConfig = ModelHelper.createOceanSchedulesLoaderConfig();
        transshipmentAndUploadTask = new TransshipmentAndUploadTask(oceanSchedulesLoaderConfig, s3WorkspaceService, elasticsearchUtil, geographyService);
    }

    @Test
    public void testCarrierHasDataNoData(@Capturing Logger logger) throws Exception {
        List<S3ObjectSummary> summaryList = new ArrayList<>();
        String expectedPath = "s3a://" +
                oceanSchedulesLoaderConfig.getS3Config().getS3WorkspaceBucket() +
                "/" +
                oceanSchedulesLoaderConfig.getS3Config().getS3CurrentPath() +
                "/" +
                SCAC +
                "/";
        new Expectations() {{
            s3WorkspaceService.getS3Objects(anyString, anyString);
            result = summaryList;
        }};
        transshipmentAndUploadTask.process(SCAC);
        new Verifications(){{
            logger.warn("Could not find files in S3 Path " + expectedPath);
            elasticsearchUtil.createCarrierDatetimeIndex(anyString, (ZonedDateTime)any); times = 0;
        }};

    }

    @Test
    public void testCarrierDataS3Exception(@Capturing Logger logger) {
        String mockedError = "mocked error";
        new Expectations() {{
            s3WorkspaceService.getS3Objects(anyString, anyString);
            result = new IOException(mockedError);
        }};
        try {
            transshipmentAndUploadTask.process(SCAC);
        } catch (Exception e) {
            assertEquals(mockedError, e.getMessage());
        }
    }

    @Test
    public void testCreateIndexFailed(@Capturing Logger logger) throws Exception {
        String mockedError = "mocked error";
        List<S3ObjectSummary> summaryList = List.of(s3ObjectSummary);
        new Expectations() {{
            s3WorkspaceService.getS3Objects(anyString, anyString);
            result = summaryList;
            elasticsearchUtil.createCarrierDatetimeIndex(SCAC, (ZonedDateTime) any);
            result = new IOException(mockedError);
        }};

        try {
            transshipmentAndUploadTask.process(SCAC);
        } catch (Exception e) {
            assertEquals(mockedError, e.getMessage());
        }
    }

    @Test
    public void testFailedSparkConf() throws Exception {
        List<S3ObjectSummary> summaryList = List.of(s3ObjectSummary);
        String indexName = "newIndex";
        String mockedError = "mocked error";
        new Expectations() {{
            s3WorkspaceService.getS3Objects(anyString, anyString);
            result = summaryList;
            elasticsearchUtil.createCarrierDatetimeIndex(SCAC, (ZonedDateTime) any);
            result = indexName;

            sparkUtil.createSparkConf(anyString, indexName, (SparkConfig)any, (ElasticSearchConfig)any, (Class[])any);
            result = new IOException(mockedError);
        }};

        try {
            transshipmentAndUploadTask.process(SCAC);
        } catch (Exception e) {
            assertEquals(mockedError, e.getMessage());
        }
    }

    @Test
    public void testCarrierFilesNotFound() throws Exception {
        List<S3ObjectSummary> summaryList = List.of(s3ObjectSummary);
        String indexName = "newIndex";
        String expectedPath = "s3a://" +
                oceanSchedulesLoaderConfig.getS3Config().getS3WorkspaceBucket() +
                "/" +
                oceanSchedulesLoaderConfig.getS3Config().getS3CurrentPath() +
                "/" +
                SCAC;
        String error = "Could not find any carrier port pair files in S3 Path " + expectedPath;
        new Expectations() {{
            s3WorkspaceService.getS3Objects(anyString, anyString);
            result = summaryList;
            elasticsearchUtil.createCarrierDatetimeIndex(SCAC, (ZonedDateTime) any);
            result = indexName;
            s3WorkspaceService.listSubFolders(anyString, anyString);
            result = Collections.emptyList();
        }};

        try {
            transshipmentAndUploadTask.process(SCAC);
        } catch (Exception e) {
            assertEquals(error, e.getMessage());
        }
    }

    @Test
    public void testFailedCarrierFileLoad() throws Exception {
        List<S3ObjectSummary> summaryList = List.of(s3ObjectSummary);
        String indexName = "newIndex";
        String mockedError = "mocked";

        new Expectations() {{
            s3WorkspaceService.getS3Objects(anyString, anyString);
            result = summaryList;
            elasticsearchUtil.createCarrierDatetimeIndex(SCAC, (ZonedDateTime) any);
            result = indexName;
            s3WorkspaceService.listSubFolders(anyString, anyString);
            result = new ArrayList<>(List.of("folder-1", "folder-2"));
            SparkUtil.createPortPairDataset(sparkSession, anyString);
            result = new IOException(mockedError);
        }};

        try {
            transshipmentAndUploadTask.process(SCAC);
        } catch (Exception e) {
            assertEquals(mockedError, e.getMessage());
        }
    }

    @Test
    public void testFailedEsUpload() throws Exception {
        List<S3ObjectSummary> summaryList = List.of(s3ObjectSummary);
        String indexName = "newIndex";
        String mockedError = "mocked";

        new Expectations() {{
            s3WorkspaceService.getS3Objects(anyString, anyString);
            result = summaryList;
            elasticsearchUtil.createCarrierDatetimeIndex(SCAC, (ZonedDateTime) any);
            result = indexName;
            s3WorkspaceService.listSubFolders(anyString, anyString);
            result = new ArrayList<>(List.of("folder-1", "folder-2"));
            SparkUtil.createPortPairDataset(sparkSession, anyString);
            result = dataset;
            dataset.map((MapFunction)any, (Encoder)any).toJavaRDD();
            result = inttraScheduleJavaRDD;
            JavaEsSpark.saveToEs(inttraScheduleJavaRDD, anyString);
            result = new IOException(mockedError);
        }};

        try {
            transshipmentAndUploadTask.process(SCAC);
        } catch (Exception e) {
            assertEquals(mockedError, e.getMessage());
        }
    }

    @Test
    public void testValidProcess() throws Exception {
        List<S3ObjectSummary> summaryList = List.of(s3ObjectSummary);
        String indexName = "newIndex";

        new Expectations() {{
            s3WorkspaceService.getS3Objects(anyString, anyString);
            result = summaryList;
            elasticsearchUtil.createCarrierDatetimeIndex(SCAC, (ZonedDateTime) any);
            result = indexName;
            s3WorkspaceService.listSubFolders(anyString, anyString);
            result = new ArrayList<>(List.of("folder-1", "folder-2"));
            SparkUtil.createPortPairDataset(sparkSession, anyString);
            result = dataset;
            dataset.map((MapFunction)any, (Encoder)any).toJavaRDD();
            result = inttraScheduleJavaRDD;
            JavaEsSpark.saveToEs(inttraScheduleJavaRDD, anyString);
            result = null;
        }};

        try {
            transshipmentAndUploadTask.process(SCAC);
        } catch (Exception e) {
            fail("Exception should not be thrown");
        }

    }
}
