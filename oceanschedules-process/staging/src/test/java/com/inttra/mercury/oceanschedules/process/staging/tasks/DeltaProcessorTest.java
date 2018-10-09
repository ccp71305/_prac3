package com.inttra.mercury.oceanschedules.process.staging.tasks;

import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.staging.config.OceanSchedulesLoaderConfig;
import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.types.StructType;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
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
    public void testGetLastTwoPreviouslyProcessedPortPairFoldersValid() {
        List<String> subFolder = new ArrayList<>();
        subFolder.add("scac/2018-01-03");
        subFolder.add("scac/2018-01-01");
        subFolder.add("scac/2018-01-02");

        new Expectations() {
            {
                s3WorkspaceService.listSubFolders(anyString, anyString);
                result = subFolder;
            }
        };

        List<String> actualResult = Deencapsulation.invoke(deltaProcessor,
                "getLastTwoPreviouslyProcessedPortPairFolders",
                new Class<?>[] { String.class, String.class, String.class },
                "bucket", "folder", "scac");

        assertEquals("scac/2018-01-02", actualResult.get(0));
        assertEquals("scac/2018-01-03", actualResult.get(1));
    }

    /**
     * Test valid check if delta is to be calculated
     */
    @Test
    public void testCheckIfDeltaToBeCalculatedValid() {
        List<String> subFolder = new ArrayList<>();
        subFolder.add("scac/2018-01-03");
        subFolder.add("scac/2018-01-01");
        subFolder.add("scac/2018-01-02");

        new Expectations() {
            {
                s3WorkspaceService.listSubFolders(anyString, anyString);
                result = subFolder;
            }
        };

        boolean result = Deencapsulation.invoke(deltaProcessor,
                "checkIfDeltaToBeCalculated",
                new Class<?>[] { String.class, String.class, String.class, String.class },
                "bucket", "folder", "scac", "2018-01-03");

        assertTrue(result);
    }

    /**
     * Test invalid if delta is to be calculated
     */
    @Test
    public void testCheckIfDeltaToBeCalculatedInvalid() {
        List<String> subFolder = new ArrayList<>();
        subFolder.add("scac/2018-01-03");
        subFolder.add("scac/2018-01-01");
        subFolder.add("scac/2018-01-02");

        new Expectations() {
            {
                s3WorkspaceService.listSubFolders(anyString, anyString);
                result = subFolder;
            }
        };

        boolean result = Deencapsulation.invoke(deltaProcessor,
                "checkIfDeltaToBeCalculated",
                new Class<?>[] { String.class, String.class, String.class, String.class },
                "bucket", "folder", "scac", "2018-01-04");

        assertFalse(result);
    }

    /**
     * Test not enough folders found
     */
    @Test
    public void testGetLastTwoPreviouslyProcessedPortPairFoldersNotEnoughFolders() {
        List<String> subFolder = new ArrayList<>();
        subFolder.add("scac/2018-01-03");

        new Expectations() {
            {
                s3WorkspaceService.listSubFolders(anyString, anyString);
                result = subFolder;
            }
        };

        List<String> actualResult = Deencapsulation.invoke(deltaProcessor,
                "getLastTwoPreviouslyProcessedPortPairFolders",
                new Class<?>[] { String.class, String.class, String.class },
                "bucket", "folder", "scac");

        assertNull(actualResult);
    }

    /**
     * Test no folders found
     */
    @Test
    public void testGetLastTwoPreviouslyProcessedPortPairFoldersNoFolders() {
        List<String> subFolder = null;

        new Expectations() {
            {
                s3WorkspaceService.listSubFolders(anyString, anyString);
                result = subFolder;
            }
        };

        List<String> actualResult = Deencapsulation.invoke(deltaProcessor,
                "getLastTwoPreviouslyProcessedPortPairFolders",
                new Class<?>[] { String.class, String.class, String.class },
                "bucket", "folder", "scac");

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
     * Test valid export to S3
     */
    @Test
    public void tesSsaveToS3Valid(@Mocked Dataset<Row> dataset) {
        String destinationBucket = "bucket";
        String deltaFolder = "delta";
        String scac = "scac";
        String processDate = "2018-01-01";
        String s3OutputFile = "s3a://" + destinationBucket + "/" + deltaFolder + "/" + scac + "/" + processDate + "/";
        int partitionCount = 10;
        new Expectations() {{
            oceanSchedulesLoaderConfig.getSparkConfig().getOutputPartitionCount();
            result = partitionCount;

            dataset.repartition(partitionCount);
            result = dataset;

            dataset.write().format("json").save(s3OutputFile);
            result = null;
        }};


        Deencapsulation.invoke(deltaProcessor,
                "saveToS3",
                new Class<?>[] { Dataset.class, String.class, String.class, String.class, String.class },
                dataset, destinationBucket, deltaFolder, scac, processDate);

    }

    /**
     * Test compare routine - compare current to previous port pairs
     */
    @Test
    public void tesCompareCurrent(@Mocked final SparkConf sparkConf,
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

            oceanSchedulesLoaderConfig.getSparkConfig().getOutputPartitionCount();
            result = partitionCount;

            dataset.repartition(partitionCount);
            result = dataset;

            dataset.write().format("json").save(anyString);
            result = null;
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
        String processDate = "2018-01-01";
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

            oceanSchedulesLoaderConfig.getSparkConfig().getOutputPartitionCount();
            result = partitionCount;

            dataset.repartition(partitionCount);
            result = dataset;

            dataset.write().format("json").save(anyString);
            result = null;
        }};

        Deencapsulation.invoke(deltaProcessor,
                "process",
                new Class<?>[] { String.class, String.class },
                scac, processDate);

    }
}