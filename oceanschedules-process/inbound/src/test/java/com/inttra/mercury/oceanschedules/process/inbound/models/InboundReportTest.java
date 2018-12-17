package com.inttra.mercury.oceanschedules.process.inbound.models;

import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.inbound.util.CanonicalActionType;
import mockit.Deencapsulation;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(JMockit.class)
public class InboundReportTest {
    private static final String COMMA = ",";
    private static final String ZERO = "0";
    private static final String NL = "\n";
    private static final LocalDateTime INTERCHANGE_DATETIME = LocalDateTime.of(2018, 11, 11, 10, 10, 10, 0);
    private static final String SCAC = "SCAC";
    private static final String INTERCHANGE_ID = "ID";
    private static final String CRN = "CONVEY_REF_NUM";
    private static final String ACTION_TYPE = CanonicalActionType.ORIGINAL.getAttribute();
    private static final String ERROR_MSG = "Error message";
    private static final String PROCESS_DATE = "2018-11-11";
    private CanonicalSchedule canonicalSchedule;

    @Before
    public void setUp() {
        canonicalSchedule = new CanonicalSchedule() ;
        canonicalSchedule.setScacCode(SCAC);
        canonicalSchedule.setInterchangeTimestamp(INTERCHANGE_DATETIME);
        canonicalSchedule.setInterchangeId(INTERCHANGE_ID);
        canonicalSchedule.setConveyanceReferenceNumber(CRN);
        canonicalSchedule.setActionType(ACTION_TYPE);
        canonicalSchedule.addError(ERROR_MSG);

    }

    @Test
    public void testCreateReport() {
        String expectedValue = SCAC + COMMA +
                PROCESS_DATE + COMMA +
                "\"" + INTERCHANGE_DATETIME.format(ObjectMapperUtil.LOCAL_DATE_TIME_FORMATTER) + "\"" + COMMA +
                INTERCHANGE_ID + COMMA +
                CRN + COMMA +
                ACTION_TYPE + COMMA +
                ZERO + COMMA +
                "\"" + ERROR_MSG +"\"" +
                NL;

        String actualValue = Deencapsulation.invoke(
                InboundReport.class,
                "createReport",
                new Class<?>[] { String.class, CanonicalSchedule.class, List.class },
                PROCESS_DATE, canonicalSchedule, canonicalSchedule.getErrors());

        assertTrue(expectedValue.equalsIgnoreCase(actualValue));
    }

}