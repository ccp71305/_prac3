package com.inttra.mercury.oceanschedules.process.staging.tasks;

import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.staging.config.OceanSchedulesLoaderConfig;
import mockit.Mocked;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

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


    }

}