package com.inttra.mercury.oceanschedules.process.staging.tasks;

import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.model.ObjectListing;
import com.amazonaws.services.s3.model.S3ObjectSummary;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.staging.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedules.process.staging.module.OceanSchedulesStagingProcessorModule;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import mockit.Verifications;
import mockit.integration.junit4.JMockit;
import org.apache.spark.SparkConf;
import org.apache.spark.SparkContext;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.api.java.function.MapPartitionsFunction;
import org.apache.spark.sql.DataFrameReader;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Encoder;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.types.StructType;
import org.apache.spark.storage.StorageLevel;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import javax.ws.rs.client.Client;

@RunWith(JMockit.class)
public class StagedPortPairProcessorTest {

    
    private final static String S3A_PREFIX = "s3a://";
    private final static String mockedExceptionMsg = "Mocked Failure";
    @Mocked
    private OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;

    @Mocked
    private S3WorkspaceService s3WorkspaceService;

    @Mocked
    private SparkConf sparkConf;

    @Mocked
    private Dataset<Row> dataset;

    @Mocked
    private Dataset<SparkPortPairSchedule> sparkPortPairScheduleDataset;

    @Mocked
    private JavaSparkContext javaSparkContext;

    @Mocked
    private SparkSession sparkSession;

    private StagedPortPairProcessor stagedPortPairProcessor;

    /**
     * Setup before each test
     */
    @Before
    public void setUp() throws Exception {
        stagedPortPairProcessor = new StagedPortPairProcessor(oceanSchedulesLoaderConfig, s3WorkspaceService);
    }

    /**
     * Test creation of new instance without injections
     */
    @Test
    public void testNewInstanceWithoutInjection() throws Exception {
        S3WorkspaceService actualS3 = Deencapsulation.getField(
                stagedPortPairProcessor,
                "s3WorkspaceService");

        assertEquals(s3WorkspaceService, actualS3);

        OceanSchedulesLoaderConfig actualConfig = Deencapsulation.getField(
                stagedPortPairProcessor,
                "oceanSchedulesLoaderConfig");
        assertEquals(oceanSchedulesLoaderConfig, actualConfig);
    }

    /**
     * Test creation of new instance with injections
     */
    @Test
    public void testNewInstanceWithInjection(@Mocked Injector injector ) throws Exception {
        new Expectations() {{
            injector.getInstance(StagedPortPairProcessor.class);
            result = stagedPortPairProcessor;
        }};
        StagedPortPairProcessor processor = injector.getInstance(StagedPortPairProcessor.class);

        OceanSchedulesLoaderConfig actualConfig = Deencapsulation.getField(processor, "oceanSchedulesLoaderConfig");
        assertEquals(oceanSchedulesLoaderConfig, actualConfig);
    }


    /**
     * Test validateAndSavePortPairs method - Valid
     */
    @Test
    public void testValidateAndSavePortPairsValid(@Mocked JavaSparkContext javaSparkContext,
                                                  @Mocked SparkContext sparkContext) {
        String sourceBucket = "A";
        String s3CarrierSourceFolder = "B";
        String destinationBucket = "C";
        String s3CarrierDestinationFolder = "D";
        String scacCode = "E";
        String processDate = "F";
        final AtomicInteger createDatasetFromSQLCount = new AtomicInteger();

        new MockUp<StagedPortPairProcessor>() {
            @Mock
            SparkConf createSparkConf(String scac) {
                return sparkConf;
            }

            @Mock
            Dataset<Row> createDatasetFromCarrierFiles(SparkSession sparkSession,
                                                       String sourceBucket,
                                                       String carrierSourceFolder,
                                                       String destinationBucket,
                                                       String carrierDestinationFolder) {

                return dataset;
            }

            @Mock
            Dataset<Row> createDatasetFromSQL(SparkSession sparkSession, String sqlCode, String viewName) {
                createDatasetFromSQLCount.incrementAndGet();
                return dataset;
            }

            @Mock
            void createUsablePortPairDataset(SparkSession sparkSession,
                                             Dataset<Row> maxDates,
                                             Dataset<Row> portPairs) {
            }

            @Mock
            void saveToS3(Dataset<Row> dataset,
                          String destinationBucket,
                          String destinationFolder,
                          String processDate) {
            }
        };

        new MockUp<Dataset>() {
            @Mock
            long count() throws Exception {
                return 1;
            }
        };
        Deencapsulation.invoke(stagedPortPairProcessor,
                "validateAndSavePortPairs",
                new Class<?>[] { String.class, String.class, String.class, String.class, String.class, String.class },
                sourceBucket, s3CarrierSourceFolder, destinationBucket, s3CarrierDestinationFolder, scacCode, processDate);
        assertTrue(createDatasetFromSQLCount.get() == 6);
    }

    /**
     * Test createSparkConf method - create SparkConf
     */
    @Test
    public void testCreateSparkConfValid() {
        String scac = "SCAC";
        String expectedValue = "osStageProcessor_" + scac;
        new MockUp<SparkConf>() {
            @Mock
            public String getAppId() {
                return expectedValue;
            }
        };
        SparkConf sparkConf = Deencapsulation.invoke(stagedPortPairProcessor,
                "createSparkConf",
                new Class<?>[] { String.class },
                scac);
        assertEquals(expectedValue, sparkConf.getAppId());
    }

    /**
     * Test createDatasetFromCarrierFiles method - with Previous Folder Found
     */
    @Test
    public void testCreateDatasetFromCarrierFilesWithPrevious() {
        String sourceBucket = "A/";
        String carrierSourceFolder = "B";
        String destinationBucket = "C";
        String carrierDestinationFolder = "D";
        String expectedValue = "D/2018-01-04";
        List<String> subFolder = new ArrayList<>();
        subFolder.add("D/2018-01-01");
        subFolder.add("D/2018-01-02");
        subFolder.add(expectedValue);
        subFolder.add("D/2018-01-03");
        subFolder.add("D/2017-12-31");

        new Expectations() {
            {
                s3WorkspaceService.listSubFolders(anyString, anyString);
                result = subFolder;
                sparkSession.read().json(anyString);
                result = dataset;
                sparkSession.sql(anyString);
                result = dataset;
                dataset.persist((StorageLevel) any);
                dataset.createOrReplaceTempView(anyString);
                dataset.count();
                result = 5;
            }
        };

        Dataset actualResult = Deencapsulation.invoke(stagedPortPairProcessor,
                "createDatasetFromCarrierFiles",
                new Class<?>[] { SparkSession.class, String.class, String.class, String.class, String.class },
                sparkSession, sourceBucket, carrierSourceFolder, destinationBucket, carrierDestinationFolder);
        assertEquals(dataset, actualResult);
    }

    /**
     * Test createDatasetFromCarrierFiles method - without previous Folder Found
     */
    @Test
    public void testCreateDatasetFromCarrierFilesWithoutPrevious() {
        String sourceBucket = "A/";
        String carrierSourceFolder = "B";
        String destinationBucket = "C";
        String carrierDestinationFolder = "D";
        List<String> subFolder = new ArrayList<>();

        new Expectations() {
            {
                s3WorkspaceService.listSubFolders(anyString, anyString);
                result = subFolder;
                sparkSession.read().json(anyString);
                result = dataset;
                sparkSession.sql(anyString);
                result = dataset;
                dataset.persist((StorageLevel) any);
                dataset.createOrReplaceTempView(anyString);
                dataset.count();
                result = 5;
            }
        };

        Dataset actualResult = Deencapsulation.invoke(stagedPortPairProcessor,
                "createDatasetFromCarrierFiles",
                new Class<?>[] { SparkSession.class, String.class, String.class, String.class, String.class },
                sparkSession, sourceBucket, carrierSourceFolder, destinationBucket, carrierDestinationFolder);
        assertEquals(dataset, actualResult);
    }

    /**
     * Test createSparkPath method - folder name ends with /
     */
    @Test
    public void testCreateSparkPathEdnsWithSlash() {
        String sourceBucket = "A/";
        String gcarrierSourceFolder = "B";
        String expectedValue = S3A_PREFIX + sourceBucket + gcarrierSourceFolder + "/*/";
        String actualResult = Deencapsulation.invoke(stagedPortPairProcessor,
                "createSparkPath",
                new Class<?>[] { String.class, String.class },
                sourceBucket, gcarrierSourceFolder);
        assertTrue(expectedValue.equals(actualResult));
    }

    /**
     * Test createSparkPath method - folder name doesn't end with /
     */
    @Test
    public void testCreateSparkPathWithoutLastSlash() {
        String sourceBucket = "A";
        String gcarrierSourceFolder = "B";
        String expectedValue = S3A_PREFIX + sourceBucket + "/" + gcarrierSourceFolder + "/*/";
        String actualResult = Deencapsulation.invoke(stagedPortPairProcessor,
                "createSparkPath",
                new Class<?>[] { String.class, String.class },
                sourceBucket, gcarrierSourceFolder);
        assertTrue(expectedValue.equals(actualResult));
    }

    /**
     * Test getLatestPreviouslyProcessedPortPairs method - throws S3 error
     */
    @Test(expected = SdkClientException.class)
    public void testGetLatestPreviouslyProcessedPortPairsS3Error() {
        String destinationBucket = "A";
        String carrierDestinationFolder = "B";
        new Expectations() {
            {
                s3WorkspaceService.listSubFolders(anyString, anyString);
                result = new SdkClientException(mockedExceptionMsg);
            }
        };
        Deencapsulation.invoke(stagedPortPairProcessor,
                "getLatestPreviouslyProcessedPortPairs",
                new Class<?>[] { String.class, String.class },
                destinationBucket, carrierDestinationFolder);
    }

    /**
     * Test getLatestPreviouslyProcessedPortPairs method - no path found
     */
    @Test
    public void testGetLatestPreviouslyProcessedPortPairsNoS3PathExists() {
        String destinationBucket = "A";
        String carrierDestinationFolder = "B";
        new Expectations() {
            {
                s3WorkspaceService.listSubFolders(anyString, anyString);
                result = Collections.<String>emptyList();
            }
        };
        String actualResult = Deencapsulation.invoke(stagedPortPairProcessor,
                "getLatestPreviouslyProcessedPortPairs",
                new Class<?>[] { String.class, String.class },
                destinationBucket, carrierDestinationFolder);
        assertNull(actualResult);
    }

    /**
     * Test getLatestPreviouslyProcessedPortPairs method - path found
     */
    @Test
    public void testGetLatestPreviouslyProcessedPortPairs3PathExists() {
        String destinationBucket = "A";
        String carrierDestinationFolder = "B";
        String expectedValue = "A/B/2018-01-04";
        List<String> subFolder = new ArrayList<>();
        subFolder.add("A/B/2018-01-01");
        subFolder.add("A/B/2018-01-02");
        subFolder.add(expectedValue);
        subFolder.add("A/B/2018-01-03");
        subFolder.add("A/B/2017-12-31");
        new Expectations() {
            {
                s3WorkspaceService.listSubFolders(anyString, anyString);
                result = subFolder;
            }
        };

        String actualResult = Deencapsulation.invoke(stagedPortPairProcessor,
                "getLatestPreviouslyProcessedPortPairs",
                new Class<?>[] { String.class, String.class },
                destinationBucket, carrierDestinationFolder);
        assertTrue(expectedValue.equals(actualResult));
    }

    /**
     * Test createDatasetFromSQL method - Failed creation
     */
    @Test
    public void testFailedCreateDatasetFromSQL() {
        String sqlCode = "";
        String viewName = "";
        new MockUp<SparkSession>() {
            @Mock
            Dataset<Row> sql(String sql) throws Exception {
                throw new Exception(mockedExceptionMsg);
            }
        };
        new MockUp<Dataset>() {
            @Mock
            void persist() {
                return;
            }

            void createOrReplaceTempView(String viewName) {
                return;
            }

            void show(int numRows) {
                return;
            }
        };
        try {
            Dataset<Row> result = Deencapsulation.invoke(stagedPortPairProcessor,
                    "createDatasetFromSQL",
                    new Class<?>[] { SparkSession.class, String.class, String.class },
                    sparkSession, sqlCode, viewName);
        } catch (Exception e) {
            assertEquals(mockedExceptionMsg, e.getMessage());
        }
    }

    /**
     * Test createDatasetFromSQL method - Valid creation
     */
    @Test
    public void testValidCreateDatasetFromSQL() {
        String sqlCode = "";
        String viewName = "";
        new MockUp<SparkSession>() {
            @Mock
            Dataset<Row> sql(String sql) {
                return dataset;
            }
        };
        new MockUp<Dataset>() {
            @Mock
            void persist() {
                return;
            }

            void createOrReplaceTempView(String viewName) {
                return;
            }

            void show(int numRows) {
                return;
            }
        };
        Dataset<Row> result = Deencapsulation.invoke(stagedPortPairProcessor,
                "createDatasetFromSQL",
                new Class<?>[] { SparkSession.class, String.class, String.class },
                sparkSession, sqlCode, viewName);

        assertEquals(dataset, result);
    }

    /**
     * Test createUsablePortPairDataset method - Failed creation
     */
    @Test
    public void testFailedCreateUsablePortPairs() {
        Dataset macDates = new MockUp<Dataset>() {
            @Mock
            long count() throws Exception {
                throw new Exception(mockedExceptionMsg);
            }
        }.getMockInstance();
        Dataset<Row> portPairs = new MockUp<Dataset<Row>>() {
        }.getMockInstance();
        try {
            Deencapsulation.invoke(stagedPortPairProcessor,
                    "createUsablePortPairDataset",
                    new Class<?>[] { SparkSession.class, Dataset.class, Dataset.class },
                    sparkSession, macDates, portPairs);
        } catch (Exception e) {
            assertEquals(mockedExceptionMsg, e.getMessage());
        }
    }

    /**
     * Test createUsablePortPairDataset method - Remove old dates path
     */
    @Test
    public void testRemoveOldDatesForCreateUsablePortPairs() {
        Dataset<Row> usableDataset = new MockUp<Dataset<Row>>() {
            void createOrReplaceTempView(String viewName) {
                assertNotNull(viewName);
            }

            @Mock
            long count() {
                return 100;
            }
        }.getMockInstance();

        new MockUp<SparkSession>() {
            @Mock
            Dataset<Row> sql(String sql) {
                return usableDataset;
            }
        };
        Dataset<Row> macDates = new MockUp<Dataset<Row>>() {
            @Mock
            long count() {
                return 100;
            }
        }.getMockInstance();

        Dataset<Row> portPairs = new MockUp<Dataset<Row>>() {
        }.getMockInstance();
        Deencapsulation.invoke(stagedPortPairProcessor,
                "createUsablePortPairDataset",
                new Class<?>[] { SparkSession.class, Dataset.class, Dataset.class },
                sparkSession, macDates, portPairs);

    }

    /**
     * Test createUsablePortPairDataset method - Use all data path
     */
    @Test
    public void testUseAllDatesForCreateUsablePortPairs() {
        Dataset<Row> portPairs = new MockUp<Dataset<Row>>() {
            void createOrReplaceTempView(String viewName) {
                assertNotNull(viewName);
            }

            @Mock
            long count() {
                return 100;
            }
        }.getMockInstance();

        Dataset<Row> macDates = new MockUp<Dataset<Row>>() {
            @Mock
            long count() {
                return 0;
            }
        }.getMockInstance();
        Deencapsulation.invoke(stagedPortPairProcessor,
                "createUsablePortPairDataset",
                new Class<?>[] { SparkSession.class, Dataset.class, Dataset.class },
                sparkSession, macDates, portPairs);

    }

    /**
     * Test saveToS3 method - Throws exception for full list
     */
    @Test
    public void testFailedSaveToS3() {

        new Expectations() {
            {
                dataset.mapPartitions((MapPartitionsFunction) any, (Encoder) any);
                result = new Exception(mockedExceptionMsg);
            }
        };

        String destinationBucket = "destinationBucket";
        String destinationFolder = "destinationFolder";
        String processDate = "processDate";
        try {
            Deencapsulation.invoke(stagedPortPairProcessor,
                    "saveToS3",
                    new Class<?>[] { Dataset.class, String.class, String.class, String.class },
                    dataset, destinationBucket, destinationFolder, processDate);
        } catch (Exception e) {
            assertEquals(mockedExceptionMsg, e.getMessage());
        }
    }

    /**
     * Test saveToS3 method - Failed rrd.saveAsTextFile
     */
    @Test
    public void testFailedWriteSaveToS3(@Mocked JavaRDD rdd) {

        new Expectations() {
            {
                dataset.mapPartitions((MapPartitionsFunction) any, (Encoder) any);
                result = sparkPortPairScheduleDataset;
                sparkPortPairScheduleDataset.javaRDD();
                result = rdd;
                rdd.repartition(anyInt);
                result = rdd;
                rdd.saveAsTextFile(anyString);
                result = new Exception(mockedExceptionMsg);
            }
        };

        String destinationBucket = "destinationBucket";
        String destinationFolder = "destinationFolder";
        String processDate = "processDate";
        try {
            Deencapsulation.invoke(stagedPortPairProcessor,
                    "saveToS3",
                    new Class<?>[] { Dataset.class, String.class, String.class, String.class },
                    dataset, destinationBucket, destinationFolder, processDate);
        } catch (Exception e) {
            assertEquals(mockedExceptionMsg, e.getMessage());
        }
    }

    /**
     * Test saveToS3 method - Valid
     */
    @Test
    public void testValidSaveToS3(@Mocked JavaRDD rdd) {

        new Expectations() {
            {
                dataset.mapPartitions((MapPartitionsFunction) any, (Encoder) any);
                result = sparkPortPairScheduleDataset;
                sparkPortPairScheduleDataset.javaRDD();
                result = rdd;
                rdd.repartition(anyInt);
                result = rdd;
                rdd.saveAsTextFile(anyString);
                result = null;
            }
        };

        String destinationBucket = "destinationBucket";
        String destinationFolder = "destinationFolder";
        String processDate = "processDate";
        Deencapsulation.invoke(stagedPortPairProcessor,
                "saveToS3",
                new Class<?>[] { Dataset.class, String.class, String.class, String.class },
                dataset, destinationBucket, destinationFolder, processDate);

        new Verifications() {
            {
                dataset.mapPartitions((MapPartitionsFunction) any, (Encoder) any);
                times = 1;
                sparkPortPairScheduleDataset.javaRDD();
                times = 1;
                rdd.repartition(anyInt);
                times = 1;
                rdd.saveAsTextFile(anyString);
                times = 1;
            }
        };
    }

    /**
     * Test createOutputName method - Valid without trailing slash
     */
    @Test
    public void testValidNoTrailingSlashCreateOutputName() {
        String destinationFolder = "destinationFolder/scac";
        String processDate = "processDate";
        String suffix = "suffix";
        String expectedValue = destinationFolder +
                S3WorkspaceService.S3_PATH_DELIMITER +
                processDate +
                S3WorkspaceService.S3_PATH_DELIMITER +
                suffix;

        String actualResult = Deencapsulation.invoke(stagedPortPairProcessor,
                "createOutputName",
                new Class<?>[] { String.class, String.class, String.class },
                destinationFolder, processDate, suffix);
        assertEquals(expectedValue, actualResult);
    }

    /**
     * Test createOutputName method - Valid with trailing slash
     */
    @Test
    public void testValidTrailingSlashCreateOutputName() {
        String destinationFolder = "destinationFolder/scac/";
        String processDate = "processDate";
        String suffix = "suffix";
        String expectedValue = destinationFolder +
                processDate +
                S3WorkspaceService.S3_PATH_DELIMITER +
                suffix;

        String actualResult = Deencapsulation.invoke(stagedPortPairProcessor,
                "createOutputName",
                new Class<?>[] { String.class, String.class, String.class },
                destinationFolder, processDate, suffix);
        assertEquals(expectedValue, actualResult);
    }

    /**
     * Test createS3Afilename method - Valid
     */
    @Test
    public void testValidCreateS3Afilename() {
        String destinationBucket = "destinationBucket";
        String filename = "filename";
        String expectedValue = S3A_PREFIX +
                destinationBucket +
                S3WorkspaceService.S3_PATH_DELIMITER +
                filename;

        String actualResult = Deencapsulation.invoke(stagedPortPairProcessor,
                "createS3Afilename",
                new Class<?>[] { String.class, String.class },
                destinationBucket, filename);
        assertEquals(expectedValue, actualResult);
    }

    /**
     * Test concatenateByS3PathDelimiter method - Without slash
     */
    @Test
    public void testConcatenateByS3PathDelimiterWithoutSlash() {
        String folder = "a";
        String filename = "b";
        String expectedResult = folder +
                S3WorkspaceService.S3_PATH_DELIMITER +
                filename;

        String actualResult = Deencapsulation.invoke(stagedPortPairProcessor,
                "concatenateByS3PathDelimiter",
                new Class<?>[] { String.class, String.class },
                folder,
                filename);
        assertEquals(expectedResult, actualResult);
    }

    /**
     * Test concatenateByS3PathDelimiter method - With slash
     */
    @Test
    public void testConcatenateByS3PathDelimiterWithSlash() {
        String folder = "a/";
        String filename = "b";
        String expectedResult = folder +
                filename;
        String actualResult = Deencapsulation.invoke(stagedPortPairProcessor,
                "concatenateByS3PathDelimiter",
                new Class<?>[] { String.class, String.class },
                folder,
                filename);
        assertEquals(expectedResult, actualResult);
    }

    /**
     * Test path names for moveFiles
     */
    @Test
    public void testMoveFilesValidPathNames(@Mocked S3ObjectSummary s3ObjectSummary) {
        final String sourceBucket = "sourceBucket";
        final String sourceFolder = "scac/data";
        final String destinationBucket = "destinationBucket";
        final String destinationFolder = "temp/scac/data";
        final List<S3ObjectSummary> s3ObjectSummaries = new ArrayList<>();
        s3ObjectSummaries.add(s3ObjectSummary);


        final AtomicInteger counter = new AtomicInteger(0);
        new MockUp<S3WorkspaceService>() {
            @Mock
            public List<S3ObjectSummary> getS3Objects(String bucket, String folder) {
                if (counter.incrementAndGet() == 1) {
                    assertEquals(bucket, sourceBucket);
                    assertEquals(folder, sourceFolder + "/");
                } else {
                    assertEquals(bucket, destinationBucket);
                    assertEquals(bucket, destinationBucket + "/");
                }
                return s3ObjectSummaries;
            }
        }.getMockInstance();

        Boolean actualResult = Deencapsulation.invoke(stagedPortPairProcessor,
                "moveFiles",
                new Class<?>[] { String.class, String.class, String.class, String.class },
                sourceBucket,
                sourceFolder,
                destinationBucket,
                destinationFolder);
    }

    /**
     * Test path names for moveFiles
     */
    @Test
    public void testMoveFilesNoStagedObjects() {
        final String sourceBucket = "sourceBucket";
        final String sourceFolder = "scac/data";
        final String destinationBucket = "destinationBucket";
        final String destinationFolder = "temp/scac/data";
        final List<S3ObjectSummary> s3ObjectSummaries = new ArrayList<>();
        new MockUp<S3WorkspaceService>() {
            @Mock
            public List<S3ObjectSummary> getS3Objects(String bucket, String folder) {
                return s3ObjectSummaries;
            }
        }.getMockInstance();

        Boolean actualResult = Deencapsulation.invoke(stagedPortPairProcessor,
                "moveFiles",
                new Class<?>[] { String.class, String.class, String.class, String.class },
                sourceBucket,
                sourceFolder,
                destinationBucket,
                destinationFolder);
        assertFalse(actualResult);
    }

    /**
     * Test path names for moveFiles
     */
    @Test
    public void testMoveFilesValidMove(@Mocked S3ObjectSummary s3ObjectSummary) {
        final String sourceBucket = "sourceBucket";
        final String sourceFolder = "scac/data";
        final String destinationBucket = "destinationBucket";
        final String destinationFolder = "temp/scac/data";
        final AtomicInteger counter = new AtomicInteger(0);

        new MockUp<S3ObjectSummary>() {
            @Mock
            public String getBucketName() {
                return sourceBucket;
            }

            public String getKey() {
                return sourceFolder + "/file";
            }
        }.getMockInstance();

        final List<S3ObjectSummary> s3ObjectSummaries = new ArrayList<>();
        s3ObjectSummaries.add(s3ObjectSummary);

        new MockUp<S3WorkspaceService>() {
            @Mock
            public List<S3ObjectSummary> getS3Objects(String bucket, String folder) {
                if (counter.incrementAndGet() > 2) {
                    s3ObjectSummaries.add(s3ObjectSummary);
                }
                return s3ObjectSummaries;
            }

            @Mock
            public void copyObject(String srcBucket, String srcFileName, String targetBucket, String targetFileName) {
                assertEquals(sourceBucket, srcBucket);
                assertEquals(sourceFolder + "/file", srcFileName);
                return;
            }

            @Mock
            public void deleteObject(String srcBucket, String srcFileName) {
                assertEquals(sourceBucket, srcBucket);
                assertEquals(sourceFolder + "/file", srcFileName);
                return;
            }

        }.getMockInstance();

        Boolean actualResult = Deencapsulation.invoke(stagedPortPairProcessor,
                "moveFiles",
                new Class<?>[] { String.class, String.class, String.class, String.class },
                sourceBucket,
                sourceFolder,
                destinationBucket,
                destinationFolder);

    }

    @Test
    public void testGetStagingPortPairPass() {
        final String sourceBucket = "bucket/";
        final String carrierSourceFolder = "B";
        final DataFrameReader dataFrameReader = new MockUp<DataFrameReader>() {
            @Mock
            public Dataset<Row> json(String fileName) {
                assertEquals(S3A_PREFIX + sourceBucket + carrierSourceFolder + "/*/", fileName);
                return dataset;
            }
            @Mock
            public DataFrameReader schema(StructType schema) {
                return this.getMockInstance();
            }
        }.getMockInstance();

        sparkSession = new MockUp<SparkSession>() {
            @Mock
            public DataFrameReader read() {
                return dataFrameReader;
            }
        }.getMockInstance();

        Dataset actualResult = Deencapsulation.invoke(stagedPortPairProcessor,
                "getStagingPortPair",
                new Class<?>[] { SparkSession.class, String.class, String.class },
                sparkSession, sourceBucket, carrierSourceFolder);
       assertEquals(dataset, actualResult);
    }

    @Test
    public void testGetLatestStagedPortPairValid() {
        new Expectations() {
            {
                sparkSession.sql(anyString);
                result = dataset;
                dataset.count();
                result = 1;
            }
        };

        Dataset actualResult = Deencapsulation.invoke(stagedPortPairProcessor,
                "getLatestStagedPortPair",
                new Class<?>[] { SparkSession.class },
                sparkSession);
        assertEquals(dataset, actualResult);

        new Verifications() {
            {
                sparkSession.sql(anyString);
                times = 2;
                dataset.persist((StorageLevel)any);
                times = 2;
                dataset.createOrReplaceTempView(anyString);
                times = 2;
                dataset.count();
                times = 3;
                dataset.unpersist();
            }
        };
    }

    @Test
    public void testGetPreviouslyProcessedPortPairsValid(@Mocked DataFrameReader dataFrameReader) {
        final String destinationBucket = "bucket";
        final String carrierDestinationFolder = "scac/";
        final List<String> subFolders = Arrays.asList( "scac/20180101", "scac/20180102");
        final String previouslyProcessedPortPairFolder = S3A_PREFIX + destinationBucket + "/" + subFolders.get(1) + "/*/";
        new Expectations() {
            {
                s3WorkspaceService.listSubFolders(anyString, anyString);
                result =  subFolders;
                dataFrameReader.json(previouslyProcessedPortPairFolder);
                result = dataset;
                dataset.count();
                result = 1;
            }
        };

        Dataset actualResult = Deencapsulation.invoke(stagedPortPairProcessor,
                "getPreviouslyProcessedPortPairs",
                new Class<?>[] { SparkSession.class, String.class, String.class},
                sparkSession, destinationBucket, carrierDestinationFolder);
        assertEquals(dataset, actualResult);

        new Verifications() {
            {
                dataset.persist((StorageLevel)any);
                times = 1;
                dataset.createOrReplaceTempView(anyString);
                times = 1;
                dataset.count();
                times = 1;
            }
        };
    }

    @Test
    public void testRemoveOldPortPairsFromStagedValid() {
        new Expectations() {
            {
                sparkSession.sql(anyString);
                result = dataset;
                dataset.count();
                result = 1;
            }
        };

        Dataset actualResult = Deencapsulation.invoke(stagedPortPairProcessor,
                "removeOldPortPairsFromStaged",
                new Class<?>[] { SparkSession.class },
                sparkSession);
        assertEquals(dataset, actualResult);

        new Verifications() {
            {
                sparkSession.sql(anyString);
                times = 2;
                dataset.persist((StorageLevel)any);
                times = 2;
                dataset.createOrReplaceTempView(anyString);
                times = 2;
                dataset.count();
                times = 3;
                dataset.unpersist();
            }
        };
    }

    @Test
    public void testRemoveStagedConveyanceReferenceNumberFromPreviousPortPairValid() {
        new Expectations() {
            {
                sparkSession.sql(anyString);
                result = dataset;
                dataset.count();
                result = 1;
            }
        };

        Dataset actualResult = Deencapsulation.invoke(stagedPortPairProcessor,
                "removeStagedConveyanceReferenceNumberFromPreviousPortPair",
                new Class<?>[] { SparkSession.class , Dataset.class},
                sparkSession, dataset);
        assertEquals(dataset, actualResult);

        new Verifications() {
            {
                sparkSession.sql(anyString);
                times = 2;
                dataset.persist((StorageLevel)any);
                times = 2;
                dataset.createOrReplaceTempView(anyString);
                times = 2;
                dataset.count();
                times = 4;
                dataset.unpersist();
            }
        };
    }
    /**
     * Test moveFiles - valid scenario
     */
    @Test
    public void testMoveFilesValid(@Mocked S3ObjectSummary s3ObjectSummary) {
        final List<S3ObjectSummary> sourceS3ObjectSummaries = new ArrayList<>();
        sourceS3ObjectSummaries.add(s3ObjectSummary);

        final List<S3ObjectSummary> destinationS3ObjectSummaries = new ArrayList<>();

        new Expectations() {
            {
                s3WorkspaceService.getS3Objects(anyString , anyString);
                result = sourceS3ObjectSummaries;
                result = destinationS3ObjectSummaries;
                result = sourceS3ObjectSummaries;

                s3ObjectSummary.getKey();
                result = "file";

                s3WorkspaceService.copyObject(anyString, anyString, anyString, anyString);
                result = null;

                s3WorkspaceService.deleteObject(anyString, anyString);
                result = null;
            }
        };

        final String sourceBucket = "sourceBucket";
        final String sourceFolder = "scac/data";
        final String destinationBucket = "destinationBucket";
        final String destinationFolder = "temp/scac/data";

        Boolean actualResult = Deencapsulation.invoke(stagedPortPairProcessor,
                "moveFiles",
                new Class<?>[] { String.class, String.class, String.class, String.class },
                sourceBucket,
                sourceFolder,
                destinationBucket,
                destinationFolder);
        assertTrue(actualResult);
    }

    /**
     * Test moveFiles - failed - no source files
     */
    @Test
    public void testMoveFilesNoSourceFiles(@Mocked S3ObjectSummary s3ObjectSummary) {
        final List<S3ObjectSummary> sourceS3ObjectSummaries = new ArrayList<>();

        new Expectations() {
            {
                s3WorkspaceService.getS3Objects(anyString , anyString);
                result = sourceS3ObjectSummaries;
            }
        };

        final String sourceBucket = "sourceBucket";
        final String sourceFolder = "scac/data";
        final String destinationBucket = "destinationBucket";
        final String destinationFolder = "temp/scac/data";

        Boolean actualResult = Deencapsulation.invoke(stagedPortPairProcessor,
                "moveFiles",
                new Class<?>[] { String.class, String.class, String.class, String.class },
                sourceBucket,
                sourceFolder,
                destinationBucket,
                destinationFolder);
        assertFalse(actualResult);
    }
}
