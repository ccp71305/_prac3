
package com.inttra.mercury.selfservicereportsengine.engine.common;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConstantsTest {
    @Test
    public void testConstants() {
        assertEquals("RequestId: %s - %s", Constants.REQUEST_LOG_FORMAT);
        assertEquals("BK_DETAIL", Constants.REPORT_BK_DETAIL);
        assertEquals(1000, Constants.INTTRA_COMPANY_ID);
    }
}
