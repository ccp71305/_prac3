//package com.inttra.mercury.oceanschedules.process.staging.module;
//
//import com.amazonaws.services.s3.AmazonS3ClientBuilder;
//import com.amazonaws.services.sns.AmazonSNSClientBuilder;
//import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
//import com.inttra.mercury.oceanschedules.process.common.listener.SQSListener;
//import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
//import com.inttra.mercury.oceanschedules.process.staging.config.AwsConfig;
//import com.inttra.mercury.oceanschedules.process.staging.config.OceanSchedulesLoaderConfig;
//import com.inttra.mercury.oceanschedules.process.staging.tasks.OceanScheduleStagingProcessorTask;
//import io.dropwizard.setup.Environment;
//import mockit.Deencapsulation;
//import mockit.Mock;
//import mockit.MockUp;
//import mockit.Mocked;
//import mockit.integration.junit4.JMockit;
//import static org.junit.Assert.assertEquals;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//
//@RunWith(JMockit.class)
//public class OceanSchedulesStagingProcessorModuleTest {
//
//    @Mocked
//    OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;
//
//    @Mocked
//    Environment environment;
//
//    @Mocked
//    AmazonS3ClientBuilder amazonS3ClientBuilder;
//
//    @Mocked
//    AmazonSQSClientBuilder amazonSQAClientBuilder;
//
//    @Mocked
//    AmazonSNSClientBuilder amazonSNSClientBuilder;
//
//    @Mocked
//    AwsConfig awsConfig;
//
//    @Mocked
//    SQSClient sqsClient;
//
//    @Mocked
//    OceanScheduleStagingProcessorTask processorTask;
//
//    /**
//     * Test new instance
//     */
//    @Test
//    public void newInstance() throws Exception {
//        OceanSchedulesStagingProcessorModule oceanSchedulesStagingProcessorModule = new OceanSchedulesStagingProcessorModule(oceanSchedulesLoaderConfig);
//        OceanSchedulesLoaderConfig config = Deencapsulation.getField(oceanSchedulesStagingProcessorModule, "configuration");
//        assertEquals(oceanSchedulesLoaderConfig, config);
//    }
//
//    /**
//     * Test SQS listener
//     */
//    @Test
//    public void tnewSqsListener() throws Exception {
//        String inQueueUrl = "inQueueUrl";
//        new MockUp<AwsConfig>() {
//            @Mock
//            public String getInQueueUrl() {
//                return inQueueUrl;
//            }
//        };
//
//        OceanSchedulesStagingProcessorModule oceanSchedulesStagingProcessorModule = new OceanSchedulesStagingProcessorModule(oceanSchedulesLoaderConfig);
//
//        SQSListener sqsListener = oceanSchedulesStagingProcessorModule.sqsListener(sqsClient, processorTask);
//        String expectedQueueUrl = Deencapsulation.getField(sqsListener, "queueUrl");
//        assertEquals(inQueueUrl, expectedQueueUrl);
//    }
//}
