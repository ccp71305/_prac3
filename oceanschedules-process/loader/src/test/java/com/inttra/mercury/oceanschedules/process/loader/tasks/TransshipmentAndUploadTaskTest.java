package com.inttra.mercury.oceanschedules.process.loader.tasks;

import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.loader.config.ElasticSearchConfig;
import com.inttra.mercury.oceanschedules.process.loader.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedules.process.loader.config.S3Config;
import com.inttra.mercury.oceanschedules.process.loader.config.SparkConfig;
import static com.inttra.mercury.oceanschedules.process.loader.tasks.TransshipmentAndUploadTask.S3A_PREFIX;
import com.inttra.mercury.oceanschedules.process.loader.util.ElasticSearchUtil;
import com.inttra.mercury.oceanschedules.process.loader.util.SparkUtil;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.storage.StorageLevel;
import org.elasticsearch.spark.rdd.api.java.JavaEsSpark;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(JMockit.class)
public class TransshipmentAndUploadTaskTest {

    private OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig = new OceanSchedulesLoaderConfig();

    @Mocked
    private S3WorkspaceService s3WorkspaceService;

    @Mocked
    private ElasticSearchUtil elasticsearchUtil;

    @Mocked
    SparkSession sparkSession;

    @Mocked
    JavaSparkContext javaSparkContext;

    @Mocked
    private InformationLogger informationLogger;

    private TransshipmentAndUploadTask transshipmentAndUploadTask;

    @Before
    public void setUp() throws Exception {
        transshipmentAndUploadTask = new TransshipmentAndUploadTask(oceanSchedulesLoaderConfig, s3WorkspaceService, elasticsearchUtil, informationLogger);
    }

    @Test
    public void process() {
    }

    @Test
    public void testCarrierHasDataNoData() {
        String bucket = "s3-bucket";
        String carrierFolder = "os/current/msc";
        List<S3ObjectSummary> summaryList = new ArrayList<>();
        String expectedPath = "s3a://s3-bucket/os/current/msc/";

        new MockUp<InformationLogger>() {
            @Mock
            void addWarnLog(String message) {
                assertTrue(message.contains(expectedPath));
            }
        };

        new Expectations() {
            {
                s3WorkspaceService.getS3Objects(anyString, anyString);
                result = summaryList;
            }
        };
        boolean actualResult = Deencapsulation.invoke(
                transshipmentAndUploadTask,
                "carrierHasData",
                new Class<?>[] {String.class, String.class},
                bucket, carrierFolder
        );
        assertFalse(actualResult);

    }

    @Test
    public void testCarrierHasDataWithData(@Mocked S3ObjectSummary s3ObjectSummary) {
        String bucket = "s3-bucket";
        String carrierFolder = "os/current/msc";
        List<S3ObjectSummary> summaryList = new ArrayList<>();
        summaryList.add(s3ObjectSummary);

        new Expectations() {
            {
                s3WorkspaceService.getS3Objects(anyString, anyString);
                result = summaryList;
            }
        };
        boolean actualResult = Deencapsulation.invoke(
                transshipmentAndUploadTask,
                "carrierHasData",
                new Class<?>[] {String.class, String.class},
                bucket, carrierFolder
        );
        assertTrue(actualResult);

    }

    @Test
    public void testConcatenateByS3PathDelimiterWithSlash() {
        String folder = "/scac/";
        String file = "file";
        String expectedResult = folder + file;
        String actualResult = Deencapsulation.invoke(
                transshipmentAndUploadTask,
                "concatenateByS3PathDelimiter",
                folder, file
        );
        assertEquals(expectedResult, actualResult);
    }

    @Test
    public void testConcatenateByS3PathDelimiterWithoutSlash() {
        String folder = "/scac";
        String file = "file";
        String expectedResult = folder + "/" + file;
        String actualResult = Deencapsulation.invoke(
                transshipmentAndUploadTask,
                "concatenateByS3PathDelimiter",
                folder, file
        );
        assertEquals(expectedResult, actualResult);
    }

    @Test
    public void testCreateSparkPath() {
        String folder = "scac";
        String file = "file";
        String expectedResult = S3A_PREFIX + folder + "/" + file + "/*/";
        String actualResult = Deencapsulation.invoke(
                transshipmentAndUploadTask,
                "createSparkPath",
                folder, file
        );
        assertEquals(expectedResult, actualResult);
    }

    @Test(expected = IOException.class)
    public void testCreateTransshipmentDatasetFail(@Mocked SparkUtil sparkUtil) {
        S3Config s3Config = new S3Config();
        s3Config.setS3ConfigBucket("a");
        s3Config.setS3ServiceTranshipment("a");
        oceanSchedulesLoaderConfig.setS3Config(s3Config);
        new Expectations() {
            {
                oceanSchedulesLoaderConfig.getS3Config();
                times = 1;
                SparkUtil.createTransshipmentDataset(javaSparkContext, sparkSession, anyString);
                times = 1;
                result = new IOException("fake error");
            }
        };

        String actualResult = Deencapsulation.invoke(
                transshipmentAndUploadTask,
                "createTransshipmentDataset",
                javaSparkContext, sparkSession
        );
    }

    @Test
    public void testCreateTransshipmentDatasetValid(@Mocked SparkUtil sparkUtil) {
        S3Config s3Config = new S3Config();
        s3Config.setS3ConfigBucket("a");
        s3Config.setS3ServiceTranshipment("a");
        oceanSchedulesLoaderConfig.setS3Config(s3Config);
        new Expectations() {
            {
                oceanSchedulesLoaderConfig.getS3Config();
                times = 1;
                SparkUtil.createTransshipmentDataset(javaSparkContext, sparkSession, anyString);
                times = 1;
            }
        };

        String actualResult = Deencapsulation.invoke(
                transshipmentAndUploadTask,
                "createTransshipmentDataset",
                javaSparkContext, sparkSession
        );
    }

    @Test(expected = FileNotFoundException.class)
    public void testGetLatestCarrierSubFolderFail(@Mocked SparkUtil sparkUtil) {
        String bucket = "bucket";
        String carrierFolder = "os/scac/";
        String actualResult = Deencapsulation.invoke(
                transshipmentAndUploadTask,
                "getLatestCarrierSubFolder",
                bucket, carrierFolder);
    }

    @Test
    public void testGetLatestCarrierSubFolderValid(@Mocked SparkUtil sparkUtil) {
        String bucket = "bucket";
        String carrierFolder = "os/scac/";
        String expectedResult = bucket + "/" + carrierFolder + "/1001/v";
        List subDirs = new ArrayList<String>();
        subDirs.add(bucket + "/" + carrierFolder + "/1001/a");
        subDirs.add(bucket + "/" + carrierFolder + "/1001/b");
        subDirs.add(expectedResult);
        subDirs.add(bucket + "/" + carrierFolder + "/1001/1");

        new Expectations() {
            {
                s3WorkspaceService.listSubFolders(bucket, carrierFolder);
                result = subDirs;
            }
        };

        String actualResult = Deencapsulation.invoke(
                transshipmentAndUploadTask,
                "getLatestCarrierSubFolder",
                bucket, carrierFolder);
        assertEquals(expectedResult, actualResult);
    }

    @Test
    public void testCreatePortPairDatasetValid(@Mocked SparkUtil sparkUtil,
            @Mocked Dataset dataset) {
        String scac = "scac";
        String bucket = "bucket";
        String folder = "os/scac/folder";
        String file = "1001/v";
        S3Config s3Config = new S3Config();
        s3Config.setS3WorkspaceBucket(bucket);
        s3Config.setS3CurrentPath(folder);
        s3Config.setS3ConfigBucket(bucket);
        s3Config.setS3ServiceTranshipment(file);
        oceanSchedulesLoaderConfig.setS3Config(s3Config);

        List subDirs = new ArrayList<String>();
        subDirs.add(bucket + "/" + folder + "/1001/a");
        subDirs.add(bucket + "/" + folder + "/1001/b");
        subDirs.add(bucket + "/" + folder + "/" + file);
        subDirs.add(bucket + "/" + folder + "/1001/1");

        new Expectations() {
            {
                s3WorkspaceService.listSubFolders(anyString, anyString);
                result = subDirs;
                sparkUtil.createPortPairDataset(sparkSession, anyString);
                result = dataset;
            }
        };

        Dataset actualResult = Deencapsulation.invoke(
                transshipmentAndUploadTask,
                "createPortPairDataset",
                sparkSession, scac);
        assertEquals(dataset, actualResult);
    }

    @Test
    public void testCreateSparkConfValid(@Mocked SparkUtil sparkUtil,
            @Mocked SparkConf sparkConf) {
        String scac = "scac";
        String index = "index";
        new Expectations() {
            {
                SparkUtil.createSparkConf(anyString, anyString, (SparkConfig) any, (ElasticSearchConfig) any, (Class[]) any);
                result = sparkConf;
            }
        };

        SparkConf actualResult = Deencapsulation.invoke(
                transshipmentAndUploadTask,
                "createSparkConf",
                scac, index);
        assertEquals(sparkConf, actualResult);
    }

    @Test
    public void testCreateTransshipmentsAndUploadToES(@Mocked SparkUtil sparkUtil,
            @Mocked SparkConf sparkConf,
            @Mocked JavaSparkContext javaSparkContext,
            @Mocked Dataset dataset,
            @Mocked JavaEsSpark javaEsSpark) {
        String scac = "scac";
        String index = "index";
        String bucket = "bucket";
        String folder = "os/scac/folder";
        String file = "1001/v";
        S3Config s3Config = new S3Config();
        s3Config.setS3WorkspaceBucket(bucket);
        s3Config.setS3CurrentPath(folder);
        s3Config.setS3ConfigBucket(bucket);
        s3Config.setS3ServiceTranshipment(file);
        oceanSchedulesLoaderConfig.setS3Config(s3Config);

        List subDirs = new ArrayList<String>();
        subDirs.add(bucket + "/" + folder + "/1001/a");
        subDirs.add(bucket + "/" + folder + "/1001/b");
        subDirs.add(bucket + "/" + folder + "/" + file);
        subDirs.add(bucket + "/" + folder + "/1001/1");

        new Expectations() {
            {
                SparkUtil.createSparkConf(anyString, anyString, (SparkConfig) any, (ElasticSearchConfig) any, (Class[]) any);
                result = sparkConf;
                s3WorkspaceService.listSubFolders(anyString, anyString);
                result = subDirs;
            }
        };

        Deencapsulation.invoke(
                transshipmentAndUploadTask,
                "createTransshipmentsAndUploadToES",
                scac, index);

    }

}
