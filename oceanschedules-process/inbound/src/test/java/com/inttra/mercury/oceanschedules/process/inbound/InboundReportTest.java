package com.inttra.mercury.oceanschedules.process.inbound;

import com.inttra.mercury.oceanschedules.process.common.ObjectMapperUtil;
import com.inttra.mercury.oceanschedules.process.inbound.util.CanonicalActionType;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.models.InboundReport;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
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

    @BeforeEach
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
    public void testCreateReport() throws Exception {
        String expectedValue = SCAC + COMMA +
                PROCESS_DATE + COMMA +
                "\"" + INTERCHANGE_DATETIME.format(ObjectMapperUtil.LOCAL_DATE_TIME_FORMATTER) + "\"" + COMMA +
                INTERCHANGE_ID + COMMA +
                CRN + COMMA +
                ACTION_TYPE + COMMA +
                ZERO + COMMA +
                "\"" + ERROR_MSG +"\"" +
                NL;

        Method createReportMethod = InboundReport.class.getDeclaredMethod("createReport", String.class, CanonicalSchedule.class, List.class);
        createReportMethod.setAccessible(true);
        String actualValue = (String) createReportMethod.invoke(null, PROCESS_DATE, canonicalSchedule, canonicalSchedule.getErrors());

        assertTrue(expectedValue.equalsIgnoreCase(actualValue));
    }

}
