package com.inttra.mercury.oceanschedules.config;

import mockit.Deencapsulation;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;

@RunWith(JMockit.class)
public class S3ConfigTest {

    private static final String bucket = "bucket";
    private static final List<String> paths = Arrays.asList("staging/", "current/");
    private S3Config s3Config;

    @Before
    public void setUp() {
        s3Config = new S3Config();
        s3Config.setOceanSchedulesBucket(bucket);
        s3Config.setOceanSchedulesPaths(paths);
    }

    @Test
    public void setOceanSchedulesBucket() {
        String actualValue = Deencapsulation.getField(s3Config, "oceanSchedulesBucket");
        assertEquals(bucket, actualValue);
    }

    @Test
    public void setOceanSchedulesPaths() {
        List<String> actualValue = Deencapsulation.getField(s3Config, "oceanSchedulesPaths");
        assertEquals(paths, actualValue);
    }

    @Test
    public void getOceanSchedulesBucket() {
        String actualValue = s3Config.getOceanSchedulesBucket();
        assertEquals(bucket, actualValue);
    }

    @Test
    public void getOceanSchedulesPaths() {
        List<String> actualValue = s3Config.getOceanSchedulesPaths();
        assertEquals(paths, actualValue);
    }

}