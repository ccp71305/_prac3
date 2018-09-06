package com.inttra.mercury.oceanschedules.config;

import mockit.Deencapsulation;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertEquals;

@RunWith(JMockit.class)
public class S3ConfigTest {

    private static final String bucket = "bucket";
    private static final String staging = "staging/";
    private static final String current = "current/";
    private S3Config s3Config;

    @Before
    public void setUp() {
        s3Config = new S3Config();
        s3Config.setOceanSchedulesBucket(bucket);
        s3Config.setOceanSchedulesCurrentPath(current);
        s3Config.setOceanSchedulesStagingPath(staging);
    }

    @Test
    public void setOceanSchedulesBucket() {
        String actualValue = Deencapsulation.getField(s3Config, "oceanSchedulesBucket");
        assertEquals(bucket, actualValue);
    }

    @Test
    public void setOceanSchedulesStagingPath() {
        String actualValue = Deencapsulation.getField(s3Config, "oceanSchedulesStagingPath");
        assertEquals(staging, actualValue);
    }

    @Test
    public void setOceanSchedulesCurrentPath() {
        String actualValue = Deencapsulation.getField(s3Config, "oceanSchedulesCurrentPath");
        assertEquals(current, actualValue);
    }

    @Test
    public void getOceanSchedulesBucket() {
        String actualValue = s3Config.getOceanSchedulesBucket();
        assertEquals(bucket, actualValue);
    }

    @Test
    public void getOceanSchedulesStagingPath() {
        String actualValue = s3Config.getOceanSchedulesStagingPath();
        assertEquals(staging, actualValue);
    }

    @Test
    public void getOceanSchedulesCurrentPath() {
        String actualValue = s3Config.getOceanSchedulesCurrentPath();
        assertEquals(current, actualValue);
    }

}