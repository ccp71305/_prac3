package com.inttra.mercury.oceanschedules.process.staging.tasks;

import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.staging.config.OceanSchedulesLoaderConfig;
import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import mockit.integration.junit4.JMockit;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.types.StructType;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

@RunWith(JMockit.class)
public class DeltaProcessorTest {
    @Mocked
    private OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;

    @Mocked
    private S3WorkspaceService s3WorkspaceService;

    private DeltaProcessor deltaProcessor;

    @Before
    public void setUp() {
        deltaProcessor = new DeltaProcessor(oceanSchedulesLoaderConfig, s3WorkspaceService);
    }

    /**
     * Test valid Concatenation without slash in folder name
     */
    @Test
    public void testConcatenateByS3PathDelimiterWithoutSlash() {
        String folder = "A";
        String file = "b";
        String expectResult = folder + "/" + file;
        String actualResult = Deencapsulation.invoke(deltaProcessor,
                "concatenateByS3PathDelimiter",
                new Class<?>[] { String.class, String.class },
                folder, file);

        assertEquals(expectResult, actualResult);
    }

    /**
     * Test valid Concatenation with slash in folder name
     */
    @Test
    public void testConcatenateByS3PathDelimiterWithSlash() {
        String folder = "A/";
        String file = "b";
        String expectResult = folder + file;
        String actualResult = Deencapsulation.invoke(deltaProcessor,
                "concatenateByS3PathDelimiter",
                new Class<?>[] { String.class, String.class },
                folder, file);

        assertEquals(expectResult, actualResult);
    }

    /**
     * Test valid get last set of port-pair folders
     */
    @Test
    public void testGetCarrierCurrentAndPreviousFolderValid() {
        List<String> subFolder = new ArrayList<>();
        subFolder.add("currentFolder/scac/2018-01-03");
        subFolder.add("currentFolder/scac/2018-01-01");
        subFolder.add("currentFolder/scac/2018-01-02");
        String bucket = "bucket";
        String currentFolder = "currentFolder";
        String scac = "scac";
        String processDate = "2018-01-03";


        new Expectations() {
            {
                s3WorkspaceService.listSubFolders(anyString, anyString);
                result = subFolder;
            }
        };

        List<String> actualResult = Deencapsulation.invoke(deltaProcessor,
                "getCarrierCurrentAndPreviousFolder",
                new Class<?>[] { String.class, String.class, String.class, String.class },
                bucket, currentFolder, scac, processDate);

        assertEquals("currentFolder/scac/2018-01-03", actualResult.get(0));
        assertEquals("currentFolder/scac/2018-01-02", actualResult.get(1));
    }

    /**
     * Test valid get current folder only
     */
    @Test
    public void testGetCarrierCurrentAndPreviousFolderCurrentFolderOnly() {
        List<String> subFolder = new ArrayList<>();
        subFolder.add("currentFolder/scac/2018-01-03");
        String bucket = "bucket";
        String currentFolder = "currentFolder";
        String scac = "scac";
        String processDate = "2018-01-03";


        new Expectations() {
            {
                s3WorkspaceService.listSubFolders(anyString, anyString);
                result = subFolder;
            }
        };

        List<String> actualResult = Deencapsulation.invoke(deltaProcessor,
                "getCarrierCurrentAndPreviousFolder",
                new Class<?>[] { String.class, String.class, String.class, String.class },
                bucket, currentFolder, scac, processDate);

        assertEquals("currentFolder/scac/2018-01-03", actualResult.get(0));
        assertEquals(1, actualResult.size());
    }

    /**
     * Test get folders fail
     */
    @Test
    public void testGetCarrierCurrentAndPreviousFolderFail() {
        List<String> subFolder = new ArrayList<>();
        subFolder.add("currentFolder/scac/2018-01-01");
        subFolder.add("currentFolder/scac/2018-01-02");
        String bucket = "bucket";
        String currentFolder = "currentFolder";
        String scac = "scac";
        String processDate = "2018-01-03";


        new Expectations() {
            {
                s3WorkspaceService.listSubFolders(anyString, anyString);
                result = subFolder;
            }
        };

        List<String> actualResult = Deencapsulation.invoke(deltaProcessor,
                "getCarrierCurrentAndPreviousFolder",
                new Class<?>[] { String.class, String.class, String.class, String.class },
                bucket, currentFolder, scac, processDate);

        assertNull(actualResult);
    }

    /**
     * Test valid creation of spark config
     */
    @Test
    public void testCreateSparkConfValid(@Mocked final SparkConf sparkConf) {
        new Expectations() {{
            new SparkConf();
            result = sparkConf;
        }};

        SparkConf actualResult = Deencapsulation.invoke(deltaProcessor,
                "createSparkConf",
                new Class<?>[] { String.class },
                "scac");

        assertEquals(actualResult, sparkConf);
    }

    /**
     * Test valid spark naming convention for s3 path
     */
    @Test
    public void testCreateSparkPathValid() {
        String folder = "A/";
        String file = "b";
        String expectResult = "s3a://" + folder + file;
        String actualResult = Deencapsulation.invoke(deltaProcessor,
                "createSparkPath",
                new Class<?>[] { String.class, String.class },
                folder, file);

        assertEquals(expectResult, actualResult);
    }

    /**
     * Test valid spark wildcard naming convention
     */
    @Test
    public void testCreateSparkSearchPathValid() {
        String folder = "A";
        String file = "b";
        String expectResult = "s3a://" + folder + "/" + file + "/*/";
        String actualResult = Deencapsulation.invoke(deltaProcessor,
                "createSparkSearchPath",
                new Class<?>[] { String.class, String.class },
                folder, file);

        assertEquals(expectResult, actualResult);
    }

    /**
     * Test valid create dataset from source files
     */
    @Test
    public void testGetPortPairsFromFolderValid(@Mocked SparkSession sparkSession,
                                                @Mocked Dataset<Row> dataset) {
        String bucket = "A";
        String folder = "B";
        String s3Folder = "s3a://" + bucket + "/" + folder + "/*/";
        String viewName = "viewName";
        new Expectations() {{
            sparkSession.read().schema((StructType)any).json(s3Folder);
            result = dataset;
        }};


        Dataset<Row> actualResult = Deencapsulation.invoke(deltaProcessor,
                "getPortPairsFromFolder",
                new Class<?>[] { SparkSession.class, String.class, String.class, String.class },
                sparkSession, bucket, folder, viewName);

        assertEquals(dataset, actualResult);
    }

    /**
     * Test valid create dataset from SQL code
     */
    @Test
    public void testCreateDatasetFromSQLValid(@Mocked SparkSession sparkSession,
                                              @Mocked Dataset<Row> dataset) {
        String sqlCode = "select * from some_view";
        String viewName = "viewName";
        new Expectations() {{
            sparkSession.sql(sqlCode);
            result = dataset;
        }};


        Dataset<Row> actualResult = Deencapsulation.invoke(deltaProcessor,
                "createDatasetFromSQL",
                new Class<?>[] { SparkSession.class, String.class, String.class },
                sparkSession, sqlCode, viewName);

        assertEquals(dataset, actualResult);
    }

    /**
     * Test compare routine - compare current to previous port pairs
     */
    @Test
    public void testCompareCurrent(@Mocked final SparkConf sparkConf,
                                   @Mocked final JavaSparkContext javaSparkContext,
                                   @Mocked SparkSession sparkSession,
                                   @Mocked Dataset<Row> dataset) {

        List<String> subFolder = new ArrayList<>();
        subFolder.add("scac/2018-01-01");
        subFolder.add("scac/2018-01-02");

        String destinationBucket = "bucket";
        String deltaFolder = "delta";
        String scac = "scac";
        String processDate = "2018-01-01";
        int partitionCount = 10;

        new Expectations() {{
            new SparkConf();
            result = sparkConf;

            new JavaSparkContext(sparkConf);
            result = javaSparkContext;

            sparkSession.read().schema((StructType)any).json(anyString);
            result = dataset;

            sparkSession.sql(anyString);
            result = dataset;
        }};

        Deencapsulation.invoke(deltaProcessor,
                "compareCurrent",
                new Class<?>[] { String.class, List.class, String.class, String.class, String.class },
                destinationBucket, subFolder, deltaFolder, scac, processDate);

    }

    /**
     * Test compare routine - only current folder
     */
    @Test
    public void testCompareCurrentCurrentFolderOnly(@Mocked final SparkConf sparkConf,
                                                    @Mocked final JavaSparkContext javaSparkContext,
                                                    @Mocked SparkSession sparkSession,
                                                    @Mocked Dataset<Row> dataset) {

        List<String> subFolder = new ArrayList<>();
        subFolder.add("scac/2018-01-02");

        String destinationBucket = "bucket";
        String deltaFolder = "delta";
        String scac = "scac";
        String processDate = "2018-01-02";
        int partitionCount = 10;

        new Expectations() {{
            new SparkConf();
            result = sparkConf;

            new JavaSparkContext(sparkConf);
            result = javaSparkContext;

            sparkSession.read().schema((StructType)any).json(anyString);
            result = dataset;

            sparkSession.createDataFrame(new ArrayList<>(), (StructType) any);
            result = dataset;

            sparkSession.sql(anyString);
            result = dataset;
        }};

        Deencapsulation.invoke(deltaProcessor,
                "compareCurrent",
                new Class<?>[] { String.class, List.class, String.class, String.class, String.class },
                destinationBucket, subFolder, deltaFolder, scac, processDate);

    }

    /**
     * Test delta process - valid execution
     */
    @Test
    public void testProcessValid(@Mocked final SparkConf sparkConf,
                                 @Mocked final JavaSparkContext javaSparkContext,
                                 @Mocked SparkSession sparkSession,
                                 @Mocked Dataset<Row> dataset) {
        List<String> subFolder = new ArrayList<>();
        subFolder.add("scac/2018-01-01");
        subFolder.add("scac/2018-01-02");

        String destinationBucket = "bucket";
        String currentFolder = "current";
        String deltaFolder = "delta";
        String scac = "scac";
        String processDate = "2018-01-02";
        int partitionCount = 10;

        new Expectations() {{
            oceanSchedulesLoaderConfig.getS3Config().getS3WorkspaceBucket();
            result = destinationBucket;

            oceanSchedulesLoaderConfig.getS3Config().getS3CurrentPath();
            result = currentFolder;

            s3WorkspaceService.listSubFolders(anyString, anyString);
            result = subFolder;

            oceanSchedulesLoaderConfig.getS3Config().getS3DeltaPath();
            result = deltaFolder;

            new SparkConf();
            result = sparkConf;

            new JavaSparkContext(sparkConf);
            result = javaSparkContext;

            sparkSession.read().schema((StructType)any).json(anyString);
            result = dataset;

            sparkSession.sql(anyString);
            result = dataset;
        }};

        Deencapsulation.invoke(deltaProcessor,
                "process",
                new Class<?>[] { String.class, String.class },
                scac, processDate);

    }

    /**
     * Test saveToS3 - Passed
     */
    @Test
    public void validSaveToS3(@Mocked Dataset<Row> deltaDataset, @Mocked File file, @Mocked JavaRDD exportDataset) {
        int partCnt = 10;
        File part = new File("part");
        String tmpDir = "/tmp";
        String destinationBucket = "bucket";
        String deltaFolder = "delta";
        String scac = "scac";
        String processDate = "2018-11-01";
        File[] files = new File[10];
        Arrays.fill(files, part);

        new Expectations() {{
            oceanSchedulesLoaderConfig.getSparkConfig().getTempDir();
            result = tmpDir;

            oceanSchedulesLoaderConfig.getSparkConfig().getOutputPartitionCount();
            result = partCnt;

            deltaDataset.javaRDD();
            result = exportDataset;

            exportDataset.repartition(anyInt);
            result = exportDataset;

            exportDataset.saveAsTextFile(anyString);
            result = null;

            file.listFiles();
            result = files;

            s3WorkspaceService.putObject(anyString, anyString, (File)any);
            result = null;

        }};

        Deencapsulation.invoke(deltaProcessor,
                "saveToS3",
                new Class<?>[] { Dataset.class, String.class, String.class, String.class, String.class },
                deltaDataset, destinationBucket, deltaFolder, scac, processDate);

        new Verifications() {{
            file.delete(); times = 10;
        }};
    }

}