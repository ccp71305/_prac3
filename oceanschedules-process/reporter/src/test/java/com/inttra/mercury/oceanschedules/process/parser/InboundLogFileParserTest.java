package com.inttra.mercury.oceanschedules.process.parser;

import java.util.ArrayList;
import java.util.List;
import junit.framework.Assert;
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
public class InboundLogFileParserTest {

    @Mocked
    private ContextEvaluator contextEvaluator;

    private InboundLogFileParser inboundLogFileParser;

    public InboundLogFileParserTest() {
    }

    @Before
    public void setUp() {
        inboundLogFileParser = new InboundLogFileParser(contextEvaluator);
    }

    @After
    public void tearDown() {
        inboundLogFileParser = null;
    }

    /**
     * Test of parseInboundLogs method, of class InboundLogFileParser.
     * empty log lines
     */
    @Test
    public void testParseInboundLogsEmpty() {
        System.out.println("testParseInboundLogsEmpty");
        List<String> logLines = getContextPopulatedLogLines();
        List<ReportLine> reportLines = inboundLogFileParser.parseInboundLogs().apply(logLines);
        Assert.assertEquals(0, reportLines.size());
    }

    /**
     * Test of parseInboundLogs method, of class InboundLogFileParser.
     * null
     */
    @Test
    public void testParseInboundLogsNull() {
        System.out.println("testParseInboundLogsNull");
        List<String> logLines = null;
        List<ReportLine> reportLines = inboundLogFileParser.parseInboundLogs().apply(logLines);
        Assert.assertEquals(0, reportLines.size());
    }

    /**
     * Test of parseInboundLogs method, of class InboundLogFileParser.
     * contains warning
     */
    @Test
    public void testParseInboundLogsContainsWarning() {
        System.out.println("testParseInboundLogsContainsWarning");
        List<String> logLines = getContextPopulatedLogLines();
        logLines.add("WARN:my warning has occurred");
        logLines.add("INFO:my info has occurred");
        List<ReportLine> reportLines = inboundLogFileParser.parseInboundLogs().apply(logLines);
        Assert.assertEquals(1, reportLines.size());
    }

    /**
     * Test of parseInboundLogs method, of class InboundLogFileParser.
     * contains error
     */
    @Test
    public void testParseInboundLogsContainsError() {
        System.out.println("testParseInboundLogsContainsError");
        List<String> logLines = getContextPopulatedLogLines();
        logLines.add("ERROR:my warning has occurred");
        logLines.add("INFO:my info has occurred");
        List<ReportLine> reportLines = inboundLogFileParser.parseInboundLogs().apply(logLines);
        Assert.assertEquals(1, reportLines.size());
    }

    private List<String> getContextPopulatedLogLines() {
        List<String> lines = new ArrayList<>();
        for (int x = 0; x < 15; x++) {
            lines.add("contextKey:contextValue");
        }
        return lines;
    }
}
