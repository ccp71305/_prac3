package com.inttra.mercury.oceanschedules.process.common.eventhandler.model;

import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import mockit.Expectations;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(JMockit.class)
public class InboundReportLineTest {
    private static final String carrierName = "carrierName";
    private static final String inboundFile = "inboundFile";
    private static final ZonedDateTime zonedNow = ZonedDateTime.of(2018, 11, 11, 11, 11, 11, 11, ZoneId.of("UTC"));
    private static final LocalDateTime now = LocalDateTime.of(2018, 11, 11, 11, 11, 11, 11);
    private static final String nowStr = ObjectMapperUtil.LOCAL_DATE_TIME_FORMATTER.format(now);
    private static final String interchangeId = "interchangeId";
    private static final String conveyanceReferenceNumber = "conveyanceReferenceNumber";
    private static final String responseTypeCode = "responseTypeCode";


    /* Test create all arguments */
    @Test
    public void createAllArguments() {
        InboundReportLine inboundReportLine = new InboundReportLine(carrierName, inboundFile, now, interchangeId, conveyanceReferenceNumber, responseTypeCode);
        assertTrue(inboundReportLine.getCarrierName().equalsIgnoreCase(carrierName));
    }

    /* Test create no arguments */
    @Test
    public void createNoArguments() {
        InboundReportLine inboundReportLine = new InboundReportLine();
        assertNull(inboundReportLine.getCarrierName());
    }

    @Test
    public void createReportLine() {
        new MockUp<ZonedDateTime>() {
            @Mock
            public ZonedDateTime now(ZoneId zone) {
                return zonedNow;
            }
        };

        InboundReportLine inboundReportLine = new InboundReportLine(carrierName, inboundFile, now,
                interchangeId, conveyanceReferenceNumber, responseTypeCode);
        String errorMessage = "some error";
        String expectedLine = carrierName + "\t" + inboundFile + "\t" + nowStr + "\t" + nowStr + "\t" +
                interchangeId + "\t" + conveyanceReferenceNumber + "\t" + responseTypeCode + "\t" + errorMessage;
        assertEquals(expectedLine, inboundReportLine.createReportLine(errorMessage));
    }

    @Test
    public void carrierName() {
        InboundReportLine inboundReportLine = new InboundReportLine();
        inboundReportLine.setCarrierName(carrierName);
        assertEquals(carrierName, inboundReportLine.getCarrierName());
    }

    @Test
    public void inboundFile() {
        InboundReportLine inboundReportLine = new InboundReportLine();
        inboundReportLine.setInboundFile(inboundFile);
        assertEquals(inboundFile, inboundReportLine.getInboundFile());
    }

    @Test
    public void interchangeId() {
        InboundReportLine inboundReportLine = new InboundReportLine();
        inboundReportLine.setInterchangeId(interchangeId);
        assertEquals(interchangeId, inboundReportLine.getInterchangeId());
    }

    @Test
    public void interchangeTimestamp() {
        InboundReportLine inboundReportLine = new InboundReportLine();
        inboundReportLine.setInterchangeTimestamp(now);
        assertEquals(now, inboundReportLine.getInterchangeTimestamp());
    }

    @Test
    public void conveyanceReferenceNumber() {
        InboundReportLine inboundReportLine = new InboundReportLine();
        inboundReportLine.setConveyanceReferenceNumber(conveyanceReferenceNumber);
        assertEquals(conveyanceReferenceNumber, inboundReportLine.getConveyanceReferenceNumber());
    }

    @Test
    public void responseTypeCode() {
        InboundReportLine inboundReportLine = new InboundReportLine();
        inboundReportLine.setResponseTypeCode(responseTypeCode);
        assertEquals(responseTypeCode, inboundReportLine.getResponseTypeCode());
    }
}