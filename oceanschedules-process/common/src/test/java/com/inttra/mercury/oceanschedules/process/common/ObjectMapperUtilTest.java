package com.inttra.mercury.oceanschedules.process.common;


import org.apache.commons.lang3.exception.ExceptionUtils;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ObjectMapperUtilTest {

    @Test
    public void testRemoveLineBreakNewLineInString() {
        String test = "This is a \ntest";
        String result = ObjectMapperUtil.removeLineBreaks(test);
        assertEquals("This is a test", result);
    }

    @Test
    public void testRemoveLineBreakLineFeedInString() {
        String test = "This is a \rtest";
        String result = ObjectMapperUtil.removeLineBreaks(test);
        assertEquals("This is a test", result);
    }

    @Test
    public void testRemoveLineBreakNoBreaksInString() {
        String test = "This is a test";
        String result = ObjectMapperUtil.removeLineBreaks(test);
        assertEquals("This is a test", result);
    }

    @Test
    public void testRemoveLineBreakInException() {
        try {
            int i = testException();
        } catch (Exception e) {
            String actualError = ExceptionUtils.getStackTrace(e);
            String result = ObjectMapperUtil.removeLineBreaks(e);
            assertTrue(actualError.contains("\n"));
            assertFalse(result.contains("\n"));
        }
    }

    private int testException() throws Exception {
        String intString = "1.5";
        return Integer.parseInt(intString);
    }

}