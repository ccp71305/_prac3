package com.inttra.mercury.selfservicereportsengine.engine.model;

import org.apache.commons.lang3.RandomStringUtils;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class ReportOutputTest {

    @Before
    public void setUp() {

    }

    @Test
    public void getOutput_SingleTextFile() {
        ReportFile reportFile = ReportFile.builder()
                .name("Sample Text File")
                .data(RandomStringUtils.randomAlphabetic(1024).getBytes())
                .fileExtension("TXT")
                .build();
        ReportOutput reportOutput = new ReportOutput();
        reportOutput.addReportFile(reportFile);

        Assert.assertEquals("TXT", reportOutput.getOutputType());
        Assert.assertEquals(1024, reportOutput.getOutput().length);
    }

    @Test
    public void getOutputMultipleFiles() {
        ReportOutput reportOutput = new ReportOutput();
        reportOutput.addReportFile(ReportFile.builder()
                .name("Sample Text File 1")
                .data(RandomStringUtils.randomAlphabetic(1024).getBytes())
                .fileExtension("TXT")
                .build());

        reportOutput.addReportFile(ReportFile.builder()
                .name("Sample Text File 2")
                .data(RandomStringUtils.randomAlphabetic(1024).getBytes())
                .fileExtension("TXT")
                .build());

        Assert.assertEquals("ZIP", reportOutput.getOutputType());
    }

    @Test
    public void getOutput_SingleFileLargerThan10MB() {
        ReportOutput reportOutput = new ReportOutput();
        reportOutput.addReportFile(ReportFile.builder()
                .name("Sample Text File 1")
                .data(RandomStringUtils.randomAlphabetic(1024*1024*10).getBytes())
                .fileExtension("TXT")
                .build());
        Assert.assertEquals("ZIP", reportOutput.getOutputType());
        System.out.println(reportOutput.getOutput().length);
        Assert.assertTrue(reportOutput.getOutput().length < 1024*1024*10);
    }
}