package com.inttra.mercury.oceanschedules.process.loader.module;

import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.oceanschedules.process.common.listener.SQSListener;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.staging.config.AwsConfig;
import com.inttra.mercury.oceanschedules.process.staging.config.ElasticSearchConfig;
import com.inttra.mercury.oceanschedules.process.staging.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedules.process.staging.module.OceanSchedulesStagingProcessorModule;
import com.inttra.mercury.oceanschedules.process.staging.tasks.OceanScheduleStagingProcessorTask;
import io.dropwizard.setup.Environment;
import mockit.Deencapsulation;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class OceanSchedulesStagingProcessorModuleTest {

    @Mocked
    OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;

    @Mocked
    Environment environment;

    @Mocked
    AmazonS3ClientBuilder amazonS3ClientBuilder;

    @Mocked
    AmazonSQSClientBuilder amazonSQAClientBuilder;

    @Mocked
    AmazonSNSClientBuilder amazonSNSClientBuilder;

    @Mocked
    ElasticSearchConfig elasticSearchConfig;

    @Mocked
    AwsConfig awsConfig;

    @Mocked
    SQSClient sqsClient;

    @Mocked
    OceanScheduleStagingProcessorTask processorTask;

    /**
     * Test new instance
     */
    @Test
    public void newInstance() throws  Exception {
        OceanSchedulesStagingProcessorModule oceanSchedulesStagingProcessorModule = new OceanSchedulesStagingProcessorModule(oceanSchedulesLoaderConfig);
        OceanSchedulesLoaderConfig config = Deencapsulation.getField(oceanSchedulesStagingProcessorModule, "configuration");
        assertEquals(oceanSchedulesLoaderConfig, config);
    }

    /**
     * Test configure method
     */
    @Test
    public void testConfigure() {
        String esNode = "ES_NODE";
        new MockUp<ElasticSearchConfig>() {
            @Mock
            public String getEsNode() {
                return esNode;
            }
        };

        final Injector injector =  Guice.createInjector(new OceanSchedulesStagingProcessorModule(oceanSchedulesLoaderConfig));
        OceanSchedulesLoaderConfig config = injector.getBinding(OceanSchedulesLoaderConfig.class).getProvider().get();
        assertEquals(esNode, config.getEsConfig().getEsNode());

    }

    /**
     * Test SQS listener
     */
    @Test
    public void tnewSqsListener() throws  Exception {
        String inQueueUrl = "inQueueUrl";
        new MockUp<AwsConfig>() {
            @Mock
            public String getInQueueUrl() {
                return inQueueUrl;
            }
        };

        OceanSchedulesStagingProcessorModule oceanSchedulesStagingProcessorModule = new OceanSchedulesStagingProcessorModule(oceanSchedulesLoaderConfig);

        SQSListener sqsListener = oceanSchedulesStagingProcessorModule.sqsListener(sqsClient, processorTask);
        String expectedQueueUrl = Deencapsulation.getField(sqsListener, "queueUrl");
        assertEquals(inQueueUrl, expectedQueueUrl);
    }
}