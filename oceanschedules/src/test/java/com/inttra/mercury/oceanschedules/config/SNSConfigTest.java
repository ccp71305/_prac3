package com.inttra.mercury.oceanschedules.config;


import mockit.Deencapsulation;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertEquals;

@RunWith(JMockit.class)
public class SNSConfigTest {
    private static final String loader = "loaderArn";
    private static final String outbound = "outboundArn";
    private static final String staging = "stagingArn";
    private SNSConfig snsConfig;
    @Before

    public void setUp() {
        snsConfig = new SNSConfig();
        snsConfig.setOceanSchedulesLoaderArn(loader);
        snsConfig.setOceanSchedulesStagingArn(staging);
        snsConfig.setOceanSchedulesOutboundArn(outbound);
    }

    @Test
    public void setOceanSchedulesLoaderArn() {
        String actualValue = Deencapsulation.getField(snsConfig, "oceanSchedulesLoaderArn");
        assertEquals(loader, actualValue);
    }

    @Test
    public void setOceanSchedulesStagingArn() {
        String actualValue = Deencapsulation.getField(snsConfig, "oceanSchedulesStagingArn");
        assertEquals(staging, actualValue);
    }

    @Test
    public void setOceanSchedulesOutboundArn() {
        String actualValue = Deencapsulation.getField(snsConfig, "oceanSchedulesOutboundArn");
        assertEquals(outbound, actualValue);
    }

    @Test
    public void getOceanSchedulesLoaderArn() {
        String actualValue = snsConfig.getOceanSchedulesLoaderArn();
        assertEquals(loader, actualValue);
    }

    @Test
    public void getOceanSchedulesStagingArn() {
        String actualValue = snsConfig.getOceanSchedulesStagingArn();
        assertEquals(staging, actualValue);
    }

    @Test
    public void getOceanSchedulesOutboundArn() {
        String actualValue = snsConfig.getOceanSchedulesOutboundArn();
        assertEquals(outbound, actualValue);
    }
}