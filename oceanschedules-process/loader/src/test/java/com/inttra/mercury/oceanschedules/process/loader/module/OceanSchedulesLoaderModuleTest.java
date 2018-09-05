package com.inttra.mercury.oceanschedules.process.loader.module;

import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.regions.AwsRegionProvider;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.oceanschedules.process.common.config.BaseAWSConfig;
import com.inttra.mercury.oceanschedules.process.common.listener.SQSListener;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.loader.config.ElasticSearchConfig;
import com.inttra.mercury.oceanschedules.process.loader.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedules.process.loader.tasks.OceanScheduleLoaderTask;
import io.searchbox.client.JestClient;
import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import org.junit.Test;
import org.junit.runner.RunWith;
import vc.inreach.aws.request.AWSSigner;
import vc.inreach.aws.request.AWSSigningRequestInterceptor;

@RunWith(JMockit.class)
public class OceanSchedulesLoaderModuleTest {

    @Mocked
    OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;

    @Mocked
    AmazonS3ClientBuilder amazonS3ClientBuilder;

    @Mocked
    AmazonSQSClientBuilder amazonSQAClientBuilder;

    @Mocked
    AmazonSNSClientBuilder amazonSNSClientBuilder;

    @Mocked
    ElasticSearchConfig elasticSearchConfig;

    @Mocked
    BaseAWSConfig awsConfig;

    @Mocked
    SQSClient sqsClient;

    @Mocked
    OceanScheduleLoaderTask processorTask;

    /**
     * Test new instance
     */
    @Test
    public void newInstance() throws Exception {
        OceanSchedulesLoaderModule oceanSchedulesLoaderModule = new OceanSchedulesLoaderModule(oceanSchedulesLoaderConfig);
        OceanSchedulesLoaderConfig config = Deencapsulation.getField(oceanSchedulesLoaderModule, "configuration");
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
            public String getEndpointUrl() {
                return esNode;
            }
        };

        final Injector injector = Guice.createInjector(new OceanSchedulesLoaderModule(oceanSchedulesLoaderConfig));
        OceanSchedulesLoaderConfig config = injector.getBinding(OceanSchedulesLoaderConfig.class).getProvider().get();
        assertEquals(esNode, config.getEsConfig().getEndpointUrl());

    }

    /**
     * Test SQS listener
     */
    @Test
    public void tnewSqsListener() throws Exception {
        String inQueueUrl = "inQueueUrl";
        new MockUp<BaseAWSConfig>() {
            @Mock
            public String getInQueueUrl() {
                return inQueueUrl;
            }
        };

        OceanSchedulesLoaderModule oceanSchedulesLoaderModule = new OceanSchedulesLoaderModule(oceanSchedulesLoaderConfig);

        SQSListener sqsListener = oceanSchedulesLoaderModule.sqsListener(sqsClient, processorTask);
        String expectedQueueUrl = Deencapsulation.getField(sqsListener, "queueUrl");
        assertEquals(inQueueUrl, expectedQueueUrl);
    }

    /**
     * Test JestModule
     */
    @Test
    public void testJestClient(@Mocked AWSCredentialsProvider awsCredentialsProvider,
            @Mocked AwsRegionProvider awsRegionProvider,
            @Mocked AWSSigner awsSigner,
            @Mocked AWSSigningRequestInterceptor awsSigningRequestInterceptor) {
        new Expectations() {
            {
                elasticSearchConfig.getEndpointUrl();
                result = "search-inttra-int-es-osng-hexrya7ovva6z5prjhy5e5cp6e.us-east-1.es.amazonaws.com";
            }
        };

        final Injector injector = Guice.createInjector(new OceanSchedulesLoaderModule(oceanSchedulesLoaderConfig));
        JestClient jestClient = injector.getBinding(JestClient.class).getProvider().get();
        assertNotNull(jestClient);

    }
}
