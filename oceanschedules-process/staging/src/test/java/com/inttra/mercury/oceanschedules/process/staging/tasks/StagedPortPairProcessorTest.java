package com.inttra.mercury.oceanschedules.process.staging.tasks;

import com.inttra.mercury.oceanschedules.process.common.model.SparkPortPairSchedule;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.staging.config.OceanSchedulesLoaderConfig;
import mockit.Mocked;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.junit.Before;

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


}
