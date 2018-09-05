package com.inttra.mercury.oceanschedules.process.reporter.service;

import com.inttra.mercury.oceanschedules.process.parser.InboundLogFileParser;
import com.inttra.mercury.oceanschedules.process.parser.ReportLine;
import com.inttra.mercury.oceanschedules.process.storage.S3StorageManager;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import jersey.repackaged.com.google.common.collect.Lists;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 *
 *
 */
@RunWith(JMockit.class)
public class ReporterServiceTest {

    @Before
    public void setUp() {

    }

    @After
    public void tearDown() {
    }

    /**
     * Test of generateInboundReport method, of class ReporterService.
     *
     * @param inboundLogFileParser
     * @param s3StorageManager
     */
    @Test
    public void testGenerateInboundReport(@Mocked InboundLogFileParser inboundLogFileParser, @Mocked S3StorageManager s3StorageManager) {
        System.out.println("testGenerateInboundReport");

        new MockUp<S3StorageManager>() {
            @Mock
            List<String> getS3ObjectListingKeysByToday() {
                return Lists.newArrayList("someKey");
            }

            @Mock
            List<String> getContent(String key) {
                return Lists.newArrayList("content");
            }

            @Mock
            void writeReportFileToS3(List<ReportLine> reportData) {
            }
        };

        new MockUp<InboundLogFileParser>() {
            @Mock
            Function<List<String>, List<ReportLine>> parseInboundLogs() {
                return (List<String> logLines) -> {
                    return new ArrayList<>();
                };
            }
        };

        ReporterService reporterService = new ReporterService(inboundLogFileParser, s3StorageManager);
        reporterService.generateInboundReport();
    }

}
