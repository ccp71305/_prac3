package com.inttra.mercury.oceanschedules.process.loader.util;

import com.inttra.mercury.oceanschedules.process.loader.config.ElasticSearchConfig;
import com.inttra.mercury.oceanschedules.process.loader.config.SparkConfig;
import com.inttra.mercury.oceanschedules.process.loader.model.ElasticSearchOSRecord;
import com.inttra.mercury.oceanschedules.process.loader.model.ServicesTransshipmentPort;
import static com.inttra.mercury.oceanschedules.process.loader.util.OceanSchedulesLoaderSql.ALL_SERVICE_TS_PORT_VIEW;
import static com.inttra.mercury.oceanschedules.process.loader.util.OceanSchedulesLoaderSql.CARRIER_SERVICE_TS_PORT_VIEW;
import static com.inttra.mercury.oceanschedules.process.loader.util.OceanSchedulesLoaderSql.DESTINATION_LEGS_VIEW;
import static com.inttra.mercury.oceanschedules.process.loader.util.OceanSchedulesLoaderSql.DIRECT_WITH_TS_VIEW;
import static com.inttra.mercury.oceanschedules.process.loader.util.OceanSchedulesLoaderSql.PORT_PAIRS_WITH_LEGS_VIEW;
import static com.inttra.mercury.oceanschedules.process.loader.util.OceanSchedulesLoaderSql.PORT_PAIR_VIEW;
import static com.inttra.mercury.oceanschedules.process.loader.util.OceanSchedulesLoaderSql.POTENTIAL_TS_VIEW;
import static com.inttra.mercury.oceanschedules.process.loader.util.OceanSchedulesLoaderSql.SERVICE_LOAD_PORT_VIEW;
import static com.inttra.mercury.oceanschedules.process.loader.util.OceanSchedulesLoaderSql.VALID_TS_VIEW;
import java.util.ArrayList;
import java.util.List;
import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.api.java.function.Function;
import org.apache.spark.api.java.function.MapFunction;
import org.apache.spark.sql.DataFrameReader;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Encoder;
import org.apache.spark.sql.Encoders;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.storage.StorageLevel;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(JMockit.class)
public class SparkUtilTest {

    @Mocked
    private ElasticSearchOSRecord elasticSearchOSRecord;

    @Mocked
    private SparkSession sparkSession;

    @Mocked
    private JavaSparkContext javaSparkContext;

    @Mocked
    private DataFrameReader dataFrameReader;

    @Mocked
    private Dataset<Row> rowDataset;

    @Mocked
    private Dataset<ServicesTransshipmentPort> stpDataset;

    @Mocked
    private Encoders encoders;

    @Mocked
    JavaRDD<ElasticSearchOSRecord> javaRDD;

    private List<String> carrierIdList = new ArrayList<>();
    private String scac = "SCAC";
    private final Function fileToServicesTransshipmentPort = Deencapsulation.getField(SparkUtil.class, "fileToServicesTransshipmentPort");

    @Before
    public void setUp() {
        carrierIdList.add(scac);
        new MockUp<DataFrameReader>() {
            @Mock
            DataFrameReader schema(String schemaString) {
                return dataFrameReader;
            }

            @Mock
            Dataset<Row> json(String path) {
                return rowDataset;
            }

            @Mock
            Dataset<Row> text(String path) {
                return rowDataset;
            }
        };

        sparkSession = new MockUp<SparkSession>() {
            @Mock
            DataFrameReader read() {
                return dataFrameReader;
            }

            @Mock
            Dataset<Row> sql(String sqlCode) {
                return rowDataset;
            }
        }.getMockInstance();

        new MockUp<Dataset>() {
            @Mock
            Dataset persist(StorageLevel newLevel) {
                return rowDataset;
            }

            @Mock
            Dataset map(MapFunction func, Encoder encoder) {
                if (func == fileToServicesTransshipmentPort) {
                    return stpDataset;
                } else {
                    return rowDataset;
                }
            }

            @Mock
            Dataset select(String col, String... cols) {
                return rowDataset;
            }

            @Mock
            Dataset distinct() {
                return rowDataset;
            }

            @Mock
            Dataset as(Encoder encoder) {
                return rowDataset;
            }

            @Mock
            List<String> collectAsList() {
                return carrierIdList;
            }

            @Mock
            long count() {
                return 1L;
            }

            @Mock
            JavaRDD toJavaRDD() {
                return javaRDD;
            }
        };
    }

    @Test
    public void testCreateDatasetFromSql() {
        String sqlCode = "select * from something";
        String resultViewName = "viewName";
        new Expectations() {
            {
                sparkSession.sql(sqlCode);
                times = 1;
                rowDataset.persist((StorageLevel) any);
                times = 1;
                rowDataset.createOrReplaceTempView(resultViewName);
                times = 1;
            }
        };
        Dataset<Row> actualDataset = SparkUtil.createDatasetFromSql(sparkSession, sqlCode, resultViewName);
        assertEquals(rowDataset, actualDataset);

    }

    @Test
    public void testPersistDataset() {
        String viewName = "viewName";
        StorageLevel storageLevel = Deencapsulation.getField(SparkUtil.class, "STORAGE_LEVEL");
        new Expectations() {
            {
                rowDataset.persist(storageLevel);
                times = 1;
                rowDataset.createOrReplaceTempView(viewName);
                times = 1;
            }
        };
        SparkUtil.persistDataset(rowDataset, viewName);
    }

    @Test
    public void testCreateSparkConf() {
        String appName = "test";
        String currentElasticSearchIndexName = "test";
        Class[] registeredClasses = new Class[]{Object.class};
        SparkConfig sparkConfig = new SparkConfig();
        ElasticSearchConfig esConfig = new ElasticSearchConfig();

        sparkConfig.setDriverMaxResultSize("A");
        sparkConfig.setDriverMemory("B");
        sparkConfig.setExecutorMemory("C");
        sparkConfig.setHadoopFsS3aAttemptsMaximum("D");
        sparkConfig.setHadoopFsS3aFastUpload("E");
        sparkConfig.setHadoopValidateOutputSpecs("F");
        sparkConfig.setKryoserializerBuffer("G");
        sparkConfig.setExecutorInstance("H");
        sparkConfig.setExecutorCores("I");
        sparkConfig.setLocalTempDir("J");

        esConfig.setEndpointUrl("K");
        esConfig.setEsPort(1);
        esConfig.setEsResourceType("L");

        SparkConf actualSparkConf = SparkUtil.createSparkConf(appName,
                currentElasticSearchIndexName,
                sparkConfig,
                esConfig,
                registeredClasses);
        assertEquals(appName, actualSparkConf.get("spark.app.name"));
    }

    @Test
    public void testCreatePortPairDataset() {
        String sourceFolder = "sourceFolder";
        new Expectations() {
            {
                dataFrameReader.json(sourceFolder);
                times = 1;
                rowDataset.createOrReplaceTempView(PORT_PAIR_VIEW);
                times = 1;
            }
        };

        Dataset<Row> actualDataset = SparkUtil.createPortPairDataset(sparkSession, sourceFolder);
        assertEquals(rowDataset, actualDataset);
    }

    @Test
    public void testCreateTransshipmentDataset(@Mocked JavaRDD javaRDD) {
        String sourceFolder = "sourceFolder";
        new Expectations() {
            {
                javaSparkContext.textFile(anyString).map(fileToServicesTransshipmentPort);
                result = javaRDD;
                sparkSession.createDataFrame((JavaRDD) any, ServicesTransshipmentPort.class);
                result = rowDataset;
                rowDataset.createOrReplaceTempView(ALL_SERVICE_TS_PORT_VIEW);
                times = 1;
            }
        };
        Dataset<Row> actualDataset = SparkUtil.createTransshipmentDataset(javaSparkContext, sparkSession, sourceFolder);
        assertEquals(rowDataset, actualDataset);
    }

    @Test
    public void testGetCarrierIdFromPortPairs() {
        String expectedCarrier = SparkUtil.getCarrierIdFromPortPairs(rowDataset);
        assertEquals(scac, expectedCarrier);
    }

    @Test
    public void testCreateServiceTsPortForCarrier() {
        String carrierId = "1";
        new Expectations() {
            {
                rowDataset.createOrReplaceTempView(CARRIER_SERVICE_TS_PORT_VIEW);
                times = 1;
            }
        };
        Dataset<Row> actualDataset = SparkUtil.createServiceTsPortForCarrier(sparkSession, carrierId);
        assertEquals(rowDataset, actualDataset);
    }

    @Test
    public void testCreateServiceLoadPostFromPostPair() {
        new Expectations() {
            {
                rowDataset.createOrReplaceTempView(SERVICE_LOAD_PORT_VIEW);
                times = 1;
            }
        };
        Dataset<Row> actualDataset = SparkUtil.createServiceLoadPostFromPostPair(sparkSession);
        assertEquals(rowDataset, actualDataset);
    }

    @Test
    public void testCreateDestinationLegs() {
        new Expectations() {
            {
                rowDataset.createOrReplaceTempView(DESTINATION_LEGS_VIEW);
                times = 1;
            }
        };
        Dataset<Row> actualDataset = SparkUtil.createDestinationLegs(sparkSession);
        assertEquals(rowDataset, actualDataset);
    }

    @Test
    public void testCreatePortPairsWithLegs() {
        new Expectations() {
            {
                rowDataset.createOrReplaceTempView(PORT_PAIRS_WITH_LEGS_VIEW);
                times = 1;
            }
        };
        Dataset<Row> actualDataset = SparkUtil.createPortPairsWithLegs(sparkSession);
        assertEquals(rowDataset, actualDataset);
    }

    @Test
    public void testCreatePotentialTransshipments() {
        new Expectations() {
            {
                rowDataset.createOrReplaceTempView(POTENTIAL_TS_VIEW);
                times = 1;
            }
        };
        Dataset<Row> actualDataset = SparkUtil.createPotentialTransshipments(sparkSession);
        assertEquals(rowDataset, actualDataset);
    }

    @Test
    public void testCreateValidTransshipments() {
        new Expectations() {
            {
                rowDataset.createOrReplaceTempView(VALID_TS_VIEW);
                times = 1;
            }
        };
        Dataset<Row> actualDataset = SparkUtil.createValidTransshipments(sparkSession);
        assertEquals(rowDataset, actualDataset);
    }

    @Test
    public void testCreateDirectPortPairWithValidTransshipments() {
        new Expectations() {
            {
                rowDataset.createOrReplaceTempView(DIRECT_WITH_TS_VIEW);
                times = 1;
            }
        };
        Dataset<Row> actualDataset = SparkUtil.createDirectPortPairWithValidTransshipments(sparkSession);
        assertEquals(rowDataset, actualDataset);
    }

    @Test
    public void testMapDirectPortPairDatasetToJavaRDD() {
        final MapFunction func = Deencapsulation.getField(SparkUtil.class, "directPortPairOnlyMap");
        new Expectations() {
            {
                rowDataset.map(func, (Encoder) any);
                times = 1;
            }
        };
        JavaRDD<ElasticSearchOSRecord> actualJavaRDD = SparkUtil.mapDirectPortPairDatasetToJavaRDD(rowDataset);
        assertEquals(javaRDD, actualJavaRDD);
    }

    @Test
    public void testMapDirectPortPairWithTransshipmentDatasetToJavaRDD() {
        final MapFunction func = Deencapsulation.getField(SparkUtil.class, "sqlResultsToOSRecord");
        new Expectations() {
            {
                rowDataset.map(func, (Encoder) any);
                times = 1;
            }
        };
        JavaRDD<ElasticSearchOSRecord> actualJavaRDD = SparkUtil.mapDirectPortPairWithTransshipmentDatasetToJavaRDD(rowDataset);
        assertEquals(javaRDD, actualJavaRDD);
    }

    @Test
    public void testCreateDirectWithTransshipment() {
        new Expectations() {
            {
                rowDataset.createOrReplaceTempView(anyString);
                times = 6;
            }
        };
        JavaRDD<ElasticSearchOSRecord> actualJavaRDD = SparkUtil.createDirectWithTransshipment(sparkSession);
        assertEquals(javaRDD, actualJavaRDD);
    }

    @Test
    public void testGetRandomWaitTimeInSeconds() {
        SparkUtil sparkUtil = new SparkUtil();
        String actualResult = Deencapsulation.invoke(sparkUtil,
                "getRandomWaitTimeInSeconds");
        int minSeconds = Deencapsulation.getField(sparkUtil, "minESWriteRetryTime");
        int maxSeconds = Deencapsulation.getField(sparkUtil, "maxESWriteRetryTime");
        int seconds = Integer.valueOf(actualResult.replace("s",""));
        assertTrue(seconds >= minSeconds);
        assertTrue(seconds <= maxSeconds);
    }
}
