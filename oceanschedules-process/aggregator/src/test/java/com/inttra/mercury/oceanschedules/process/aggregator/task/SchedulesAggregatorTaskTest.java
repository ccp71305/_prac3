
package com.inttra.mercury.oceanschedules.process.aggregator.task;

import com.amazonaws.services.sqs.model.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.process.aggregator.config.AwsConfig;
import com.inttra.mercury.oceanschedules.process.aggregator.config.OceanSchedulesAggregatorConfig;
import com.inttra.mercury.oceanschedules.process.aggregator.config.S3Config;
import com.inttra.mercury.oceanschedules.process.aggregator.config.SparkConfig;
import com.inttra.mercury.oceanschedules.process.aggregator.service.ScheduleAggregatorService;
import com.inttra.mercury.oceanschedules.process.aggregator.util.MappingUtils;
import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.exception.ExceptionEventHandler;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.EventLogger;
import com.inttra.mercury.oceanschedules.process.common.listener.model.MetaData;
import com.inttra.mercury.oceanschedules.process.common.listener.model.SNSNotification;
import com.inttra.mercury.oceanschedules.process.common.networkservices.messageRegister.MessageRegisterService;
import com.inttra.mercury.oceanschedules.process.common.networkservices.osprocessmaintenance.OSMaintenanceService;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.SparkSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class SchedulesAggregatorTaskTest {

    @Mock
    private OceanSchedulesAggregatorConfig config;
    @Mock
    private S3Config s3Config;
    @Mock
    private SparkConfig sparkConfig;
    @Mock
    private AwsConfig awsConfig;


    @Mock
    private MessageRegisterService messageRegisterService;

    @InjectMocks
    private SchedulesAggregatorTask task;
    @Mock
    private EventLogger eventLogger;
    @Mock
    private ExceptionEventHandler exceptionEventHandler;

    @Mock
    private ScheduleAggregatorService scheduleAggregatorService;



    @BeforeEach
    void setUp() {
        lenient().when(config.getS3Config()).thenReturn(s3Config);
        lenient().when(config.getSparkConfig()).thenReturn(sparkConfig);
        lenient().when(config.getAwsConfig()).thenReturn(awsConfig);
        lenient().when(s3Config.getS3WorkspaceBucket()).thenReturn("bucket");
        lenient().when(s3Config.getCarrierCurrentPath()).thenReturn("current");
        lenient().when(s3Config.getMergedSchedulesPath()).thenReturn("merged");
        lenient().when(s3Config.getCarrierDeltaPath()).thenReturn("delta");
        lenient().when(sparkConfig.getApiSchedulesTable()).thenReturn("table");
        lenient().when(awsConfig.getDynamoSegments()).thenReturn(1);
        lenient().when(awsConfig.getRegion()).thenReturn("us-east-1");
        lenient().when(messageRegisterService.blockMessage(any(),anyInt())).thenReturn(true);
        task = new SchedulesAggregatorTask(config, messageRegisterService, eventLogger, scheduleAggregatorService,exceptionEventHandler);
    }

    @Test
    @Disabled
    void testProcess_validMessage() throws Exception {
        Message message = new Message();
        message.setMessageId("id1");
        SNSNotification sns = new SNSNotification();
        sns.setMessage("{\"rootWorkflowId\":\"root1\",\"projections\":{\"scac\":\"SCAC1\"}}");
        ObjectMapper mapper = ObjectMapperUtil.getDefaultMapper();
        message.setBody(mapper.writeValueAsString(sns));

        MetaData metaData = mock(MetaData.class);
        when(metaData.getRootWorkflowId()).thenReturn("root1");
        when(metaData.getProjections()).thenReturn(Map.of("scac", "SCAC1"));

        // Mock static methods
        try (MockedStatic<ObjectMapperUtil> omu = mockStatic(ObjectMapperUtil.class, CALLS_REAL_METHODS);
             MockedStatic<MappingUtils> mu = mockStatic(MappingUtils.class, CALLS_REAL_METHODS);
             MockedStatic<SparkSession> sparkSessionStatic = mockStatic(SparkSession.class)) {

            omu.when(ObjectMapperUtil::getDefaultMapper).thenReturn(mapper);

            // Mock Spark
            SparkSession sparkSession = mock(SparkSession.class);
            JavaSparkContext jsc = mock(JavaSparkContext.class);
            when(SparkSession.builder()).thenReturn(mock(SparkSession.Builder.class, RETURNS_DEEP_STUBS));
            when(SparkSession.builder().getOrCreate()).thenReturn(sparkSession);

            // Mock fetchEDISchedules, fetchAPISchedules, processMergedSchedules, generateFullScheduleWithDeduplication, generateDeltaSchedules
            SchedulesAggregatorTask spyTask = spy(task);

            // Mock getMetaData
            doReturn(metaData).when(spyTask).getMetaData(any());

            spyTask.process(List.of(message));
            verify(scheduleAggregatorService, atLeastOnce()).processSchedules(any(), any(), any());
        }
    }

    @Test
    void testProcess_invalidMessage_noBody() {
        Message message = new Message();
        message.setMessageId("id2");
        message.setBody("");
        assertDoesNotThrow(() -> task.process(List.of(message)));
    }

    @Test
    @Disabled
    void testProcess_invalidMessage_noProjections() throws Exception {
        Message message = new Message();
        message.setMessageId("id3");
        SNSNotification sns = new SNSNotification();
        sns.setMessage("{\"rootWorkflowId\":\"root2\"}");
        ObjectMapper mapper = ObjectMapperUtil.getDefaultMapper();
        message.setBody(mapper.writeValueAsString(sns));

        MetaData metaData = mock(MetaData.class);
        when(metaData.getRootWorkflowId()).thenReturn("root2");
        when(metaData.getProjections()).thenReturn(null);

        SchedulesAggregatorTask spyTask = spy(task);
        doReturn(metaData).when(spyTask).getMetaData(any());

        assertDoesNotThrow(() -> spyTask.process(List.of(message)));
    }

    @Test
    @Disabled
    void testProcess_invalidMessage_emptyScac() throws Exception {
        Message message = new Message();
        message.setMessageId("id4");
        SNSNotification sns = new SNSNotification();
        sns.setMessage("{\"rootWorkflowId\":\"root3\",\"projections\":{\"scac\":\"\"}}");
        ObjectMapper mapper = ObjectMapperUtil.getDefaultMapper();
        message.setBody(mapper.writeValueAsString(sns));

        MetaData metaData = mock(MetaData.class);
        when(metaData.getRootWorkflowId()).thenReturn("root3");
        when(metaData.getProjections()).thenReturn(Map.of("scac", ""));

        SchedulesAggregatorTask spyTask = spy(task);
        doReturn(metaData).when(spyTask).getMetaData(any());

        assertDoesNotThrow(() -> spyTask.process(List.of(message)));
    }

   /* @Test
    void testGenerateDeltaSchedules_handlesEmptyPrevious() {
        SparkSession sparkSession = mock(SparkSession.class);
        Dataset<SparkPortPairSchedule> current = mock(Dataset.class);
        Dataset<SparkPortPairSchedule> empty = mock(Dataset.class);
        when(sparkSession.emptyDataset(any())).thenReturn(empty.to);
        SchedulesAggregatorTask spyTask = spy(task);
        doReturn(empty).when(spyTask).loadFullSchedulesFromS3(any(), any());
        when(current.withColumn(any(), any())).thenReturn(mock(Dataset.class));
        when(empty.withColumn(any(), any())).thenReturn(mock(Dataset.class));
        when(current.unionByName(any())).thenReturn(mock(Dataset.class));
        when(current.withColumn(any(), any())).thenReturn(current.toDF());

        assertDoesNotThrow(() -> spyTask.generateDeltaSchedules(sparkSession, "SCAC1", current));
    }*/
}
