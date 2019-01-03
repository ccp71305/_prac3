package com.inttra.mercury.oceanschedules.process.outbound;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.AbstractModule;
import com.inttra.mercury.oceanschedules.process.common.listener.SQSListener;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.outbound.module.OceanSchedulesOutboundProcessModule;
import io.dropwizard.setup.Environment;
import junit.framework.Assert;
import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Matchers;

/**
 *
 *
 */
@RunWith(JMockit.class)
public class OceanSchedulesOutboundProcessModuleTest {

    public OceanSchedulesOutboundProcessModuleTest() {
    }

    /**
     * Test of OceanSchedulesOutboundProcessModule method, of class OceanSchedulesOutboundProcessModule.
     *
     * @param oceanSchedulesOutboundProcessorConfiguration mocked object
     * @param environment mocked object
     */
    @Test
    public void testOceanSchedulesOutboundProcessModuleSuccessConfig(
            @Mocked OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration,
            @Mocked Environment environment) {
        System.out.println("testOceanSchedulesOutboundProcessModuleSuccessConfig");
        OceanSchedulesOutboundProcessModule instance = new OceanSchedulesOutboundProcessModule(oceanSchedulesOutboundProcessorConfiguration);
        OceanSchedulesOutboundProcessorConfiguration setConfiguration = Deencapsulation.getField(instance, "oceanSchedulesOutboundProcessorConfiguration");
        Assert.assertEquals(oceanSchedulesOutboundProcessorConfiguration, setConfiguration);
    }


    /**
     * Test of sqsListener method, of class OceanSchedulesOutboundProcessModule
     *
     * @param oceanSchedulesOutboundProcessorConfiguration
     * @param sqsClient
     * @param task
     * @param sqsListener
     */
    @Test
    public void testSQSListener(
            @Mocked OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration,
            @Mocked SQSClient sqsClient,
            @Mocked OutboundProcessorTask task,
            @Mocked SQSListener sqsListener) {
        System.out.println("testSQSListener");
        OceanSchedulesOutboundProcessModule instance = new OceanSchedulesOutboundProcessModule(oceanSchedulesOutboundProcessorConfiguration);

        new Expectations() {
            {
                //new SQSListener(Matchers.any(), anyInt, anyInt, anyString, Matchers.any());
                new SQSListener(sqsClient, anyInt, anyInt, anyString, Matchers.any(), anyBoolean);
                times = 1;
            }
        };
        instance.getSqsListener(sqsClient, task);
    }

    /**
     * Test of configure method, of class OceanSchedulesOutboundProcessModule
     * new OutboundProcessorTask
     *
     * @param clientConfiguration mock object
     * @param osClientConfiguration
     * @param abstractModule
     * @param s3ClientBuilder
     * @param sqsClientBuilder
     * @param snsClientBuilder
     */
    @Test
    public void testConfigureNewScheduleProcessorTask(
            @Mocked ClientConfiguration clientConfiguration,
            @Mocked OceanSchedulesOutboundProcessorConfiguration osClientConfiguration,
            @Mocked AbstractModule abstractModule,
            @Mocked AmazonS3ClientBuilder s3ClientBuilder,
            @Mocked AmazonSQSClientBuilder sqsClientBuilder,
            @Mocked AmazonSNSClientBuilder snsClientBuilder) {
        System.out.println("testConfigureNewScheduleProcessorTask");
        OceanSchedulesOutboundProcessModule instance = new OceanSchedulesOutboundProcessModule(osClientConfiguration);

        new Expectations() {
            {
                new OutboundProcessorTask(null, null, null, null, null, null);
                times = 1;
            }
        };
        Deencapsulation.invoke(instance, "configure");
    }

    /**
     * Test of configure method, of class OceanSchedulesOutboundProcessModule
     * new ClientConfiguration
     *
     * @param task mock object
     * @param osClientConfiguration mock object
     * @param abstractModule mock object
     * @param s3ClientBuilder mock object
     * @param sqsClientBuilder mock object
     * @param snsClientBuilder mock object
     */
    @Test
    public void testConfigureNewClientConfiguration(
            @Mocked OutboundProcessorTask task,
            @Mocked OceanSchedulesOutboundProcessorConfiguration osClientConfiguration,
            @Mocked AbstractModule abstractModule,
            @Mocked AmazonS3ClientBuilder s3ClientBuilder,
            @Mocked AmazonSQSClientBuilder sqsClientBuilder,
            @Mocked AmazonSNSClientBuilder snsClientBuilder) {
        System.out.println("testConfigureNewScheduleProcessorTask");
        OceanSchedulesOutboundProcessModule instance = new OceanSchedulesOutboundProcessModule(osClientConfiguration);

        new Expectations() {
            {
                new ClientConfiguration();
                times = 1;
            }
        };
        Deencapsulation.invoke(instance, "configure");
    }
}
