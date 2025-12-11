package com.inttra.mercury.oceanschedules.config;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SNSConfigTest {
    private static final String loader = "loaderArn";
    private static final String outbound = "outboundArn";
    private static final String staging = "stagingArn";
    private SNSConfig snsConfig;

    @BeforeEach
    public void setUp() {
        snsConfig = new SNSConfig();
        snsConfig.setOceanSchedulesLoaderArn(loader);
        snsConfig.setOceanSchedulesStagingArn(staging);
        snsConfig.setOceanSchedulesOutboundArn(outbound);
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