package com.inttra.mercury.oceanschedules.process.loader.tasks;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.SdkClientException;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.oceanschedules.process.common.externalwrapper.exception.UnrecoverableAWSException;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.loader.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedules.process.loader.model.SparkPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.loader.module.OceanSchedulesLoaderModule;
import io.dropwizard.setup.Environment;
import mockit.Deencapsulation;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.junit.Test;

import javax.xml.parsers.ParserConfigurationException;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class StagedPortPairProcessorTest {

    private final static String mockedExceptionMsg = "Mocked Failure";
    @Mocked
    private OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;

    @Mocked
    private S3WorkspaceService s3WorkspaceService;

    @Mocked
    private SparkConf sparkConf;

    @Mocked
    private JavaRDD javaRDD;

    @Mocked
    private Dataset<Row> dataset;

    @Mocked
    private Dataset<SparkPortPairSchedule> sparkPortPairScheduleDataset;

    @Mocked
    private JavaSparkContext javaSparkContext;

    @Mocked
    private SparkSession sparkSession;


    /**
     * Test creation of new instance without injections
     */
    @Test
    public void testNewInstanceWithoutInjection() throws Exception {
        StagedPortPairProcessor processor = new StagedPortPairProcessor(oceanSchedulesLoaderConfig, s3WorkspaceService);
        S3WorkspaceService actualS3 = Deencapsulation.getField(
                processor,
                "s3WorkspaceService");
        assertEquals(s3WorkspaceService, actualS3);

        OceanSchedulesLoaderConfig actualConfig = Deencapsulation.getField(
                processor,
                "oceanSchedulesLoaderConfig");
        assertEquals(oceanSchedulesLoaderConfig, actualConfig);
    }

    /**
     * Test creation of new instance with injections
     */
    @Test
    public void testNewInstanceWithInjection(
            @Mocked ClientConfiguration clientConfiguration,
            @Mocked AmazonS3 amazonS3,
            @Mocked AmazonS3ClientBuilder amazonS3ClientBuilder,
            @Mocked AmazonSQSClientBuilder amazonSQSClientBuilder,
            @Mocked AmazonSNSClientBuilder amazonSNSClientBuilder,
            @Mocked Environment environment
    ) throws Exception{
        final Injector injector = Guice.createInjector(new OceanSchedulesLoaderModule(oceanSchedulesLoaderConfig, environment));
        StagedPortPairProcessor processor = injector.getInstance(StagedPortPairProcessor.class);

        OceanSchedulesLoaderConfig actualConfig = Deencapsulation.getField(
                processor,
                "oceanSchedulesLoaderConfig");
        assertEquals(oceanSchedulesLoaderConfig, actualConfig);
    }

    /**
     * Test validateInput method - Null value
     */
    @Test
    public void testNullArgumentForValidateInput() {
        String className = "Class";
        String fieldName = "Field";
        String expectedValue = fieldName + " is a required element from " + className;
        StagedPortPairProcessor stagedPortPairProcessor =
                new MockUp<StagedPortPairProcessor>() {}.getMockInstance();
        try {
            Deencapsulation.invoke(stagedPortPairProcessor,
                    "validateInput",
                    className, fieldName, String.class);
        } catch(IllegalArgumentException e) {
            assertEquals(expectedValue, e.getMessage());
        }
    }

    /**
     * Test validateInput method - Empty string
     */
    @Test
    public void testEmptyArgumentForValidateInput() {
        String className = "Class";
        String fieldName = "Field";
        String value = "";
        String expectedValue = fieldName + " is a required element from " + className;
        StagedPortPairProcessor stagedPortPairProcessor =
                new MockUp<StagedPortPairProcessor>() {}.getMockInstance();
        try {
            Deencapsulation.invoke(stagedPortPairProcessor,
                    "validateInput",
                    className, fieldName, value);
        } catch(IllegalArgumentException e) {
            assertEquals(expectedValue, e.getMessage());
        }
    }

    /**
     * Test validateInput method - non-empty string
     */
    @Test
    public void testNonEmptyArgumentForValidateInput() {
        String className = "Class";
        String fieldName = "Field";
        String value = "abc";
        StagedPortPairProcessor stagedPortPairProcessor =
                new MockUp<StagedPortPairProcessor>() {}.getMockInstance();
        String result = Deencapsulation.invoke(stagedPortPairProcessor,
                "validateInput",
                className, fieldName, value);
        assertEquals(result, value);
    }

    /**
     * Test processS3CarrierStagingFolders method - Null folder list
     */
    @Test
    public void testNullFolderListForProcessS3CarrierStagingFolders() {
        String sourceBucket = "in_bucket";
        String stagingFolder = "stage_folder";
        String scacCode = "scac";
        String destinationBucket = "out-bucket";
        String destinationFolder = "out_folder";
        String processDate = "";
        String expectedValue = "A list of S3 Folders pointing to Carrier Staging Files is required";
        new MockUp<S3WorkspaceService>() {
            @Mock
            public List<String> listSubFolders(String bucket, String folder) {
                return null;
            }
        };
        StagedPortPairProcessor stagedPortPairProcessor = new StagedPortPairProcessor(oceanSchedulesLoaderConfig, s3WorkspaceService);
        try {
            Deencapsulation.invoke(stagedPortPairProcessor,
                    "processS3CarrierStagingFolders",
                    sourceBucket, stagingFolder, scacCode, destinationBucket, destinationFolder, processDate);
        } catch(Exception e) {
            assertEquals(expectedValue, e.getMessage());
        }
    }

    /**
     * Test processS3CarrierStagingFolders method - empty folder list
     */
    @Test
    public void testEmptyFolderListForProcessS3CarrierStagingFolders() {
        String sourceBucket = "in_bucket";
        String stagingFolder = "stage_folder";
        String scacCode = "scac";
        String destinationBucket = "out-bucket";
        String destinationFolder = "out_folder";
        String processDate = "";
        String expectedValue = "A list of S3 Folders pointing to Carrier Staging Files is required";
        new MockUp<S3WorkspaceService>() {
            @Mock
            public List<String> listSubFolders(String bucket, String folder) {
                return Arrays.asList();
            }
        };
        StagedPortPairProcessor stagedPortPairProcessor = new StagedPortPairProcessor(oceanSchedulesLoaderConfig, s3WorkspaceService);
        try {
            Deencapsulation.invoke(stagedPortPairProcessor,
                    "processS3CarrierStagingFolders",
                    sourceBucket, stagingFolder, scacCode, destinationBucket, destinationFolder, processDate);
        } catch(Exception e) {
            assertEquals(expectedValue, e.getMessage());
        }
    }

    /**
     * Test processS3CarrierStagingFolders method - non-empty folder list
     */
    @Test
    public void testNonEmptyFolderListForProcessS3CarrierStagingFolders() {
        String sourceBucket = "in_bucket";
        String stagingFolder = "stage_folder";
        String scacCode = "scac";
        String destinationBucket = "out-bucket";
        String destinationFolder = "out_folder";
        String processDate = "";
        new MockUp<S3WorkspaceService>() {
            @Mock
            public List<String> listSubFolders(String bucket, String folder) {
                return Arrays.asList("");
            }
        };
        new MockUp<StagedPortPairProcessor>() {
            @Mock
            private void createStagingToCurrentPortPairs(String sourceBucket,
                                                         String s3CarrierStagingFolder,
                                                         String scacCode,
                                                         String destinationBucket,
                                                         String destinationFolder,
                                                         String processDate) throws Exception {
                return;
            }
        };
        StagedPortPairProcessor stagedPortPairProcessor = new StagedPortPairProcessor(oceanSchedulesLoaderConfig, s3WorkspaceService);
        Deencapsulation.invoke(stagedPortPairProcessor,
                "processS3CarrierStagingFolders",
                sourceBucket, stagingFolder, scacCode, destinationBucket, destinationFolder, processDate);
    }


    /**
     * Test createSparkConf method - create SparkConf
     */
    @Test
    public void testCreateSparkConf() {
        String scac = "SCAC";
        String expectedValue = "osStageProcessor_" + scac;
        new MockUp<SparkConf>() {
            @Mock
            public String getAppId() {
                return expectedValue;
            }
        };
        StagedPortPairProcessor stagedPortPairProcessor = new StagedPortPairProcessor(oceanSchedulesLoaderConfig, s3WorkspaceService);
        SparkConf sparkConf = Deencapsulation.invoke(stagedPortPairProcessor,
                "createSparkConf",
                scac);
        assertEquals(expectedValue, sparkConf.getAppId());
    }

    /**
     * Test removeLastS3PathDelimiter method - null value
     */
    @Test
    public void testNullValueForRemoveLastS3PathDelimiter() {
        String value = null;
        StagedPortPairProcessor stagedPortPairProcessor = new StagedPortPairProcessor(oceanSchedulesLoaderConfig, s3WorkspaceService);
        String result = Deencapsulation.invoke(stagedPortPairProcessor,"removeLastS3PathDelimiter", String.class);
        assertNull(result);
    }

    /**
     * Test removeLastS3PathDelimiter method - empty value
     */
    @Test
    public void testEmptyValueForRemoveLastS3PathDelimiter() {
        String value = "";
        StagedPortPairProcessor stagedPortPairProcessor = new StagedPortPairProcessor(oceanSchedulesLoaderConfig, s3WorkspaceService);
        String result = Deencapsulation.invoke(stagedPortPairProcessor,"removeLastS3PathDelimiter", value);
        assertEquals(value, result);
    }

    /**
     * Test removeLastS3PathDelimiter method - no slash at end
     */
    @Test
    public void testNoSlashAtEndValueForRemoveLastS3PathDelimiter() {
        String value = "happy/days";
        StagedPortPairProcessor stagedPortPairProcessor = new StagedPortPairProcessor(oceanSchedulesLoaderConfig, s3WorkspaceService);
        String result = Deencapsulation.invoke(stagedPortPairProcessor,"removeLastS3PathDelimiter", value);
        assertEquals(value, result);
    }

    /**
     * Test removeLastS3PathDelimiter method - slash at end
     */
    @Test
    public void testSlashAtEndValueForRemoveLastS3PathDelimiter() {
        String expectedValue = "happy/days";
        String value = "happy/days" + S3WorkspaceService.S3_PATH_DELIMITER;
        StagedPortPairProcessor stagedPortPairProcessor = new StagedPortPairProcessor(oceanSchedulesLoaderConfig, s3WorkspaceService);
        String result = Deencapsulation.invoke(stagedPortPairProcessor,"removeLastS3PathDelimiter", value);
        assertEquals(expectedValue, result);
    }

    /**
     * Test createPortPairJavaRDDFromS3 method - Throws Exception
     */
    @Test
    public void testExceptionFromGetPortPairFromS3() {
        String sourceBucket = "";
        String s3CarrierStagingFolder = "";
        JavaSparkContext javaSparkContext = new MockUp<JavaSparkContext>() {
            @Mock
            public JavaRDD<String> textFile(String path) {
                throw new RuntimeException(mockedExceptionMsg);
            }
        }.getMockInstance();
        StagedPortPairProcessor stagedPortPairProcessor = new StagedPortPairProcessor(oceanSchedulesLoaderConfig, s3WorkspaceService);
        try {
            JavaRDD javaRDD = Deencapsulation.invoke(stagedPortPairProcessor,
                    "createPortPairJavaRDDFromS3",
                    sourceBucket, s3CarrierStagingFolder, javaSparkContext);
        } catch (RuntimeException e) {
            assertEquals(mockedExceptionMsg, e.getMessage());
        }
    }

    /**
     * Test createPortPairJavaRDDFromS3 method - Maps file input to JavaRDD
     */
    @Test
    public void testValidGetPortPairFromS3() {
        String sourceBucket = "";
        String s3CarrierStagingFolder = "";
        JavaSparkContext javaSparkContext = new MockUp<JavaSparkContext>() {
            @Mock
            public JavaRDD<String> textFile(String path) {
                return javaRDD;
            }
        }.getMockInstance();
        StagedPortPairProcessor stagedPortPairProcessor = new StagedPortPairProcessor(oceanSchedulesLoaderConfig, s3WorkspaceService);
        JavaRDD result = Deencapsulation.invoke(stagedPortPairProcessor,
                "createPortPairJavaRDDFromS3",
                sourceBucket, s3CarrierStagingFolder, javaSparkContext);
        assertEquals(javaRDD, result);
    }

    /**
     * Test createPortPairDatasetFromJavaRDD method - Failed creation
     */
    @Test
    public void testFailedCreateDatasetFromJavaRDD() {
        new MockUp<SparkSession>() {
            @Mock
            Dataset<Row> createDataFrame(JavaRDD rdd, Class beanClass) throws Exception {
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
        StagedPortPairProcessor stagedPortPairProcessor = new StagedPortPairProcessor(oceanSchedulesLoaderConfig, s3WorkspaceService);
        try {
            Deencapsulation.invoke(stagedPortPairProcessor,
                    "createPortPairDatasetFromJavaRDD",
                    sparkSession, javaRDD);
        } catch (Exception e) {
            assertEquals(mockedExceptionMsg,e.getMessage());
        }
    }

    /**
     * Test createPortPairDatasetFromJavaRDD method - Valid creation
     */
    @Test
    public void testValidCreateDatasetFromJavaRDD() {
        new MockUp<SparkSession>() {
            @Mock
            Dataset<Row> createDataFrame(JavaRDD rdd, Class beanClass) {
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
        StagedPortPairProcessor stagedPortPairProcessor = new StagedPortPairProcessor(oceanSchedulesLoaderConfig, s3WorkspaceService);
        Dataset<Row> result = Deencapsulation.invoke(stagedPortPairProcessor,
                "createPortPairDatasetFromJavaRDD",
                sparkSession, javaRDD);
        assertEquals(dataset, result);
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
        StagedPortPairProcessor stagedPortPairProcessor = new StagedPortPairProcessor(oceanSchedulesLoaderConfig, s3WorkspaceService);
        try {
            Dataset<Row> result = Deencapsulation.invoke(stagedPortPairProcessor,
                    "createDatasetFromSQL",
                    sparkSession, sqlCode, viewName);
        } catch (Exception e) {
            assertEquals(mockedExceptionMsg,e.getMessage());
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
        StagedPortPairProcessor stagedPortPairProcessor = new StagedPortPairProcessor(oceanSchedulesLoaderConfig, s3WorkspaceService);
        Dataset<Row> result = Deencapsulation.invoke(stagedPortPairProcessor,
                "createDatasetFromSQL",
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
            long count() throws Exception{
                throw new Exception(mockedExceptionMsg);
            }
        }.getMockInstance();
        Dataset<Row> portPairs = new MockUp<Dataset<Row>>() {}.getMockInstance();

        StagedPortPairProcessor stagedPortPairProcessor = new StagedPortPairProcessor(oceanSchedulesLoaderConfig, s3WorkspaceService);
        try {
            Deencapsulation.invoke(stagedPortPairProcessor,
                    "createUsablePortPairDataset",
                    sparkSession, macDates, portPairs);
        } catch (Exception e) {
            assertEquals(mockedExceptionMsg,e.getMessage());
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
        Dataset<Row> portPairs = new MockUp<Dataset<Row>>() {}.getMockInstance();
        StagedPortPairProcessor stagedPortPairProcessor = new StagedPortPairProcessor(oceanSchedulesLoaderConfig, s3WorkspaceService);
        Deencapsulation.invoke(stagedPortPairProcessor,
                "createUsablePortPairDataset",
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
        }.getMockInstance();

        Dataset<Row> macDates = new MockUp<Dataset<Row>>() {
            @Mock
            long count() {
                return 0;
            }
        }.getMockInstance();
        StagedPortPairProcessor stagedPortPairProcessor = new StagedPortPairProcessor(oceanSchedulesLoaderConfig, s3WorkspaceService);
        Deencapsulation.invoke(stagedPortPairProcessor,
                "createUsablePortPairDataset",
                sparkSession, macDates, portPairs);

    }

    /**
     * Test createStagingToCurrentPortPairs method - Failed process
     */
    @Test
    public void testFailedCreateStagingToCurrentPortPairs() {
        String scac = "SCAC";
        new MockUp<SparkSession>() {
            @Mock
            Dataset<Row> sql(String sql) {
                return dataset;
            }
        };
        new MockUp<Dataset>() {
            @Mock
            void createOrReplaceTempView(String viewName) {
                return;
            }
        };

        StagedPortPairProcessor stagedPortPairProcessor = new MockUp<StagedPortPairProcessor>() {
            @Mock
            SparkConf createSparkConf(String scac) {
                return sparkConf;
            }

            @Mock
            private JavaRDD<SparkPortPairSchedule> createPortPairJavaRDDFromS3(String sourceBucket,
                                                                               String s3CarrierStagingFolder,
                                                                               JavaSparkContext javaSparkContext) throws Exception {

                return javaRDD;
            }

            @Mock
            private Dataset<Row> createPortPairDatasetFromJavaRDD(SparkSession sparkSession,
                                                                  JavaRDD<SparkPortPairSchedule> javaRDD) throws Exception {
                return dataset;
            }

            @Mock
            Dataset<Row> createDatasetFromSQL(SparkSession sparkSession,
                                              String sqlCode,
                                              String viewName) {
                return dataset;
            }

            @Mock
            private Dataset<Row> createUsablePortPairDataset(SparkSession sparkSession,
                                                             Dataset<Row> macDates,
                                                             Dataset<Row> portPairs) throws Exception {
                return dataset;
            }

            @Mock
            void saveToS3(Dataset<Row> dataset,
                          long rowCount,
                          String destinationBucket,
                          String destinationFolder,
                          String scac,
                          String processDate) throws Exception {
                throw new IOException(mockedExceptionMsg);
            }
        }.getMockInstance();
        try {
            Deencapsulation.invoke(stagedPortPairProcessor,
                    "createStagingToCurrentPortPairs",
                    "sourceBucket",
                    "s3CarrierStagingFolder",
                    scac,
                    "destinationBucket",
                    "destinationFolder",
                    "processDate");
        } catch (Exception e) {
            assertEquals(mockedExceptionMsg,e.getMessage());
        }
    }

    /**
     * Test createStagingToCurrentPortPairs method - Valid process
     */
    @Test
    public void testValidCreateStagingToCurrentPortPairs() {
        String scac = "SCAC";
        new MockUp<SparkSession>() {
            @Mock
            Dataset<Row> sql(String sql) {
                return dataset;
            }
        };
        new MockUp<Dataset>() {
            @Mock
            void createOrReplaceTempView(String viewName) {
                return;
            }
        };

        StagedPortPairProcessor stagedPortPairProcessor = new MockUp<StagedPortPairProcessor>() {
            @Mock
            SparkConf createSparkConf(String scac) {
                return sparkConf;
            }

            @Mock
            private JavaRDD<SparkPortPairSchedule> createPortPairJavaRDDFromS3(String sourceBucket,
                                                                               String s3CarrierStagingFolder,
                                                                               JavaSparkContext javaSparkContext) throws Exception {

                return javaRDD;
            }

            @Mock
            private Dataset<Row> createPortPairDatasetFromJavaRDD(SparkSession sparkSession,
                                                                  JavaRDD<SparkPortPairSchedule> javaRDD) throws Exception {
                return dataset;
            }

            @Mock
            Dataset<Row> createDatasetFromSQL(SparkSession sparkSession,
                                              String sqlCode,
                                              String viewName) {
                return dataset;
            }

            @Mock
            private Dataset<Row> createUsablePortPairDataset(SparkSession sparkSession,
                                                             Dataset<Row> macDates,
                                                             Dataset<Row> portPairs) throws Exception {
                return dataset;
            }

            @Mock
            void saveToS3(Dataset<Row> dataset,
                          long rowCount,
                          String destinationBucket,
                          String destinationFolder,
                          String scac,
                          String processDate) throws Exception {
                return;
            }
        }.getMockInstance();

        Deencapsulation.invoke(stagedPortPairProcessor,
                "createStagingToCurrentPortPairs",
                "sourceBucket",
                "s3CarrierStagingFolder",
                scac,
                "destinationBucket",
                "destinationFolder",
                "processDate");
    }

    /**
     * Test saveToS3 method - Throws exception for full list
     */
    @Test
    public void testFailedWithRoCount10SaveToS3(@Mocked SparkPortPairSchedule sparkPortPairSchedule) {
/*
        String listObjectAsString = "list as string";
        new MockUp<Dataset>() {
            @Mock
            Dataset<SparkPortPairSchedule>[] randomSplit(double weights[]) throws Exception{
                Dataset<SparkPortPairSchedule>[] array = new Dataset[1];
                array[0] = sparkPortPairScheduleDataset;
                return array;
            }

            @Mock
            List collectAsList() throws Exception{
                return Arrays.asList(sparkPortPairSchedule);
            }
        };

        new MockUp<ObjectMapper>() {
            @Mock
            <T> String writeValueAsString(List<T> listObject) throws Exception{
                return listObjectAsString;
            }
        };
*/
        new MockUp<S3WorkspaceService>() {
            @Mock
            PutObjectResult putObject(String bucket, String fileName, String content) throws Exception{
                throw new UnrecoverableAWSException(mockedExceptionMsg, new SdkClientException("root cause"));
            }
        };

        StagedPortPairProcessor stagedPortPairProcessor = new StagedPortPairProcessor(oceanSchedulesLoaderConfig, s3WorkspaceService);
        String destinationBucket = "destinationBucket";
        String destinationFolder = "destinationFolder";
        String scac = "scac";
        long rowCount = 10;
        String processDate = "processDate";
        try {
            Deencapsulation.invoke(stagedPortPairProcessor,
                    "saveToS3",
                    dataset,
                    rowCount,
                    destinationBucket,
                    destinationFolder,
                    scac,
                    processDate);
        } catch (Exception e) {
            assertEquals(mockedExceptionMsg,e.getMessage());
        }
    }

    /**
     * Test saveToS3 method - Throws exception for split list
     */
    @Test
    public void testFailedWithRowCount1MillionSaveToS3(@Mocked SparkPortPairSchedule sparkPortPairSchedule) {
        String listObjectAsString = "list as string";
        new MockUp<Dataset>() {
            @Mock
            Dataset<SparkPortPairSchedule>[] randomSplit(double weights[]) throws Exception{
                Dataset<SparkPortPairSchedule>[] array = new Dataset[1];
                array[0] = sparkPortPairScheduleDataset;
                return array;
            }

            @Mock
            List collectAsList() throws Exception{
                return Arrays.asList(sparkPortPairSchedule);
            }
        };

        new MockUp<ObjectMapper>() {
            @Mock
            <T> String writeValueAsString(List<T> listObject) throws Exception{
                return listObjectAsString;
            }
        };
        new MockUp<S3WorkspaceService>() {
            @Mock
            PutObjectResult putObject(String bucket, String fileName, String content) throws Exception{
                throw new UnrecoverableAWSException(mockedExceptionMsg, new SdkClientException("root cause"));
            }
        };

        StagedPortPairProcessor stagedPortPairProcessor = new StagedPortPairProcessor(oceanSchedulesLoaderConfig, s3WorkspaceService);
        String destinationBucket = "destinationBucket";
        String destinationFolder = "destinationFolder";
        String scac = "scac";
        long rowCount = 1000000;
        String processDate = "processDate";
        try {
            Deencapsulation.invoke(stagedPortPairProcessor,
                    "saveToS3",
                    dataset,
                    rowCount,
                    destinationBucket,
                    destinationFolder,
                    scac,
                    processDate);
        } catch (Exception e) {
            assertEquals(mockedExceptionMsg,e.getMessage());
        }
    }

    /**
     * Test saveToS3 method - Valid test with 1 million rows
     */
    @Test
    public void testPassedSaveToS3(@Mocked SparkPortPairSchedule sparkPortPairSchedule) {
        String listObjectAsString = "list as string";
        String destinationBucket = "destinationBucket";
        String destinationFolder = "destinationFolder";
        String scac = "scac";
        String processDate = "processDate";
        long rowCount = 1000000;
        new MockUp<Dataset>() {
            @Mock
            Dataset<SparkPortPairSchedule>[] randomSplit(double weights[]) throws Exception{
                Dataset<SparkPortPairSchedule>[] array = new Dataset[1];
                array[0] = sparkPortPairScheduleDataset;
                return array;
            }

            @Mock
            List collectAsList() throws Exception{
                return Arrays.asList(sparkPortPairSchedule);
            }
        };

        new MockUp<ObjectMapper>() {
            @Mock
            <T> String writeValueAsString(List<T> listObject) throws Exception{
                return listObjectAsString;
            }
        };

        new MockUp<S3WorkspaceService>() {
            @Mock
            PutObjectResult putObject(String bucket, String fileName, String content) throws Exception{
                String expectedValue = destinationFolder
                        + S3WorkspaceService.S3_PATH_DELIMITER
                        + scac
                        + S3WorkspaceService.S3_PATH_DELIMITER
                        + processDate
                        + S3WorkspaceService.S3_PATH_DELIMITER;
                assertTrue(fileName.contains(expectedValue));
                return null;
            }
        };

        StagedPortPairProcessor stagedPortPairProcessor = new StagedPortPairProcessor(oceanSchedulesLoaderConfig, s3WorkspaceService);
        Deencapsulation.invoke(stagedPortPairProcessor,
                "saveToS3",
                dataset,
                rowCount,
                destinationBucket,
                destinationFolder,
                scac,
                processDate);
    }

    /**
     * Test start method - Failed execution
     */
    @Test
    public void testFailedStart() throws Exception {
        new MockUp<StagedPortPairProcessor>() {
            @Mock
            private String validateInput(String className, String fieldName, String value) {
                throw new IllegalArgumentException(mockedExceptionMsg);
            }
        };
        StagedPortPairProcessor stagedPortPairProcessor = new StagedPortPairProcessor(oceanSchedulesLoaderConfig, s3WorkspaceService);
        try {
            stagedPortPairProcessor.process("A");
        } catch(IllegalArgumentException e) {
            assertEquals(mockedExceptionMsg, e.getMessage());
        }
    }

    /**
     * Test start method - Valid execution
     */
    @Test
    public void testValidStart() throws Exception {
        new MockUp<StagedPortPairProcessor>() {
            @Mock
            private String validateInput(String className, String fieldName, String value) {
                return "A";
            }

            @Mock
            private void processS3CarrierStagingFolders(String sourceBucket,
                                                        String stagingFolder,
                                                        String destinationBucket,
                                                        String destinationFolder,
                                                        String processDate) throws Exception {
                return;
            }
        };
        StagedPortPairProcessor stagedPortPairProcessor = new StagedPortPairProcessor(oceanSchedulesLoaderConfig, s3WorkspaceService);
        stagedPortPairProcessor.process("A");
    }
}