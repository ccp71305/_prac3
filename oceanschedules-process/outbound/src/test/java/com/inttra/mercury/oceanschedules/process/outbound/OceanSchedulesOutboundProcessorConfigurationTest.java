package com.inttra.mercury.oceanschedules.process.outbound;

import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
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
        instance.setS3WorkspaceBucket("someWorkspaceBucket");
        String setWorkspaceBucket = Deencapsulation.getField(instance, "s3WorkspaceBucket");
        Assert.assertEquals("someWorkspaceBucket", setWorkspaceBucket);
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
        Deencapsulation.setField(instance, "s3WorkspaceBucket", "someWorkspaceBucket");
        Assert.assertEquals("someWorkspaceBucket", instance.getS3WorkspaceBucket());
    }

}
