package com.inttra.mercury.oceanschedules.process.outbound;

import com.inttra.mercury.oceanschedules.process.common.eventhandler.EventHandlerConfig;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.outbound.config.S3Config;
import junit.framework.Assert;
import mockit.Deencapsulation;
import org.junit.Test;

/**
 *
 *
 */
public class OceanSchedulesOutboundProcessorConfigurationTest {

    public OceanSchedulesOutboundProcessorConfigurationTest() {
    }

    /**
     * Test of setInQueueUrl method, of class OceanSchedulesOutboundProcessorConfiguration.
     */
    @Test
    public void testSetInQueueUrl() {
        System.out.println("setInQueueUrl");
        OceanSchedulesOutboundProcessorConfiguration instance = new OceanSchedulesOutboundProcessorConfiguration();
        instance.setInQueueUrl("someUrl");
        String setUrl = Deencapsulation.getField(instance, "inQueueUrl");
        Assert.assertEquals("someUrl", setUrl);
    }

    /**
     * Test of setWaitTimeSeconds method, of class OceanSchedulesOutboundProcessorConfiguration.
     */
    @Test
    public void testSetWaitTimeSeconds() {
        System.out.println("setWaitTimeSeconds");
        OceanSchedulesOutboundProcessorConfiguration instance = new OceanSchedulesOutboundProcessorConfiguration();
        instance.setWaitTimeSeconds(1);
        int setWaitTime = Deencapsulation.getField(instance, "waitTimeSeconds");
        Assert.assertEquals(1, setWaitTime);
    }

    /**
     * Test of setMaxNumberOfMessages method, of class OceanSchedulesOutboundProcessorConfiguration.
     */
    @Test
    public void testSetMaxNumberOfMessages() {
        System.out.println("setMaxNumberOfMessages");
        OceanSchedulesOutboundProcessorConfiguration instance = new OceanSchedulesOutboundProcessorConfiguration();
        instance.setMaxNumberOfMessages(5);
        int setMaxMessages = Deencapsulation.getField(instance, "maxNumberOfMessages");
        Assert.assertEquals(5, setMaxMessages);
    }

    /**
     * Test of setS3WorkspaceBucket method, of class OceanSchedulesOutboundProcessorConfiguration.
     */
    @Test
    public void testSetS3WorkspaceBucket() {
        System.out.println("setS3WorkspaceBucket");
        OceanSchedulesOutboundProcessorConfiguration instance = new OceanSchedulesOutboundProcessorConfiguration();
        S3Config s3Config = new S3Config();
        s3Config.setS3Bucket("someWorkspaceBucket");
        instance.setS3Config(s3Config);
        S3Config s3ConfigActual = Deencapsulation.getField(instance, "s3Config");
        Assert.assertEquals("someWorkspaceBucket", s3ConfigActual.getS3Bucket());
    }

    /**
     * Test of getInQueueUrl method, of class OceanSchedulesOutboundProcessorConfiguration.
     */
    @Test
    public void testGetInQueueUrl() {
        System.out.println("getInQueueUrl");
        OceanSchedulesOutboundProcessorConfiguration instance = new OceanSchedulesOutboundProcessorConfiguration();
        Deencapsulation.setField(instance, "inQueueUrl", "someUrl");
        Assert.assertEquals("someUrl", instance.getInQueueUrl());
    }

    /**
     * Test of getWaitTimeSeconds method, of class OceanSchedulesOutboundProcessorConfiguration.
     */
    @Test
    public void testGetWaitTimeSeconds() {
        System.out.println("getWaitTimeSeconds");
        OceanSchedulesOutboundProcessorConfiguration instance = new OceanSchedulesOutboundProcessorConfiguration();
        Deencapsulation.setField(instance, "waitTimeSeconds", 1);
        Assert.assertEquals(1, instance.getWaitTimeSeconds());
    }

    /**
     * Test of getMaxNumberOfMessages method, of class OceanSchedulesOutboundProcessorConfiguration.
     */
    @Test
    public void testGetMaxNumberOfMessages() {
        System.out.println("getMaxNumberOfMessages");
        OceanSchedulesOutboundProcessorConfiguration instance = new OceanSchedulesOutboundProcessorConfiguration();
        Deencapsulation.setField(instance, "maxNumberOfMessages", 5);
        Assert.assertEquals(5, instance.getMaxNumberOfMessages());
    }

    /**
     * Test of getS3WorkspaceBucket method, of class OceanSchedulesOutboundProcessorConfiguration.
     */
    @Test
    public void testGetS3WorkspaceBucket() {
        System.out.println("getS3WorkspaceBucket");
        OceanSchedulesOutboundProcessorConfiguration instance = new OceanSchedulesOutboundProcessorConfiguration();
        S3Config s3Config = new S3Config();
        s3Config.setS3Bucket("someWorkspaceBucket");
        Deencapsulation.setField(instance, "s3Config", s3Config);
        Assert.assertEquals("someWorkspaceBucket", instance.getS3Config().getS3Bucket());
    }

    /**
     * Test of getEventHandlerConfig method, of class OceanSchedulesOutboundProcessorConfiguration.
     */
    @Test
    public void testGetEventHandlerConfig() {
        System.out.println("getEventHandlerConfig");
        OceanSchedulesOutboundProcessorConfiguration instance = new OceanSchedulesOutboundProcessorConfiguration();
        EventHandlerConfig eventHandlerConfig = new EventHandlerConfig();
        eventHandlerConfig.setErrorQueueUrl("someErrorUrl");
        Deencapsulation.setField(instance, "eventHandlerConfig", eventHandlerConfig);
        Assert.assertEquals("someErrorUrl", instance.getEventHandlerConfig().getErrorQueueUrl());
    }

}
