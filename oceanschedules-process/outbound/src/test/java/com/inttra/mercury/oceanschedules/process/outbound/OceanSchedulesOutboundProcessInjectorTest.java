package com.inttra.mercury.oceanschedules.process.outbound;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.sns.AmazonSNSClientBuilder;
import com.amazonaws.services.sqs.AmazonSQSClientBuilder;
import com.google.inject.AbstractModule;
import com.inttra.mercury.oceanschedules.process.common.listener.SQSListener;
import com.inttra.mercury.oceanschedules.process.common.messaging.SQSClient;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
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
public class OceanSchedulesOutboundProcessInjectorTest {

    public OceanSchedulesOutboundProcessInjectorTest() {
    }

    /**
     * Test of OceanSchedulesOutboundProcessInjector method, of class OceanSchedulesOutboundProcessInjector.
     *
     * @param oceanSchedulesOutboundProcessorConfiguration mocked object
     * @param environment mocked object
     */
    @Test
    public void testOceanSchedulesOutboundProcessInjectorSuccessConfig(
            @Mocked OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration,
            @Mocked Environment environment) {
        System.out.println("testOceanSchedulesOutboundProcessInjectorSuccessConfig");
        OceanSchedulesOutboundProcessInjector instance = new OceanSchedulesOutboundProcessInjector(oceanSchedulesOutboundProcessorConfiguration, environment);
        OceanSchedulesOutboundProcessorConfiguration setConfiguration = Deencapsulation.getField(instance, "configuration");
        Assert.assertEquals(oceanSchedulesOutboundProcessorConfiguration, setConfiguration);
    }

    /**
     * Test of OceanSchedulesOutboundProcessInjector method, of class OceanSchedulesOutboundProcessInjector.
     *
     * @param oceanSchedulesOutboundProcessorConfiguration mocked object
     * @param environment mocked object
     */
    @Test
    public void testOceanSchedulesOutboundProcessInjectorSuccessEnvironment(
            @Mocked OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration,
            @Mocked Environment environment) {
        System.out.println("testOceanSchedulesOutboundProcessInjectorSuccessEnvironment");
        OceanSchedulesOutboundProcessInjector instance = new OceanSchedulesOutboundProcessInjector(oceanSchedulesOutboundProcessorConfiguration, environment);
        Environment setEnvironment = Deencapsulation.getField(instance, "environment");
        Assert.assertEquals(environment, setEnvironment);
    }

    /**
     * Test of sqsListener method, of class OceanSchedulesOutboundProcessInjector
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
        OceanSchedulesOutboundProcessInjector instance = new OceanSchedulesOutboundProcessInjector(oceanSchedulesOutboundProcessorConfiguration, null);

        new Expectations() {
            {
                new SQSListener(Matchers.any(), anyInt, anyInt, anyString, Matchers.any());
                times = 1;
            }
        };
        instance.sqsListener(sqsClient, task);
    }

    /**
     * Test of configure method, of class OceanSchedulesOutboundProcessInjector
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
        OceanSchedulesOutboundProcessInjector instance = new OceanSchedulesOutboundProcessInjector(osClientConfiguration, null);

        new Expectations() {
            {
                new OutboundProcessorTask(null, null, null, null, null, null);
                times = 1;
            }
        };
        instance.configure();
    }

    /**
     * Test of configure method, of class OceanSchedulesOutboundProcessInjector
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
        OceanSchedulesOutboundProcessInjector instance = new OceanSchedulesOutboundProcessInjector(osClientConfiguration, null);

        new Expectations() {
            {
                new ClientConfiguration();
                times = 1;
            }
        };
        instance.configure();
    }
}
