
package com.inttra.mercury.selfservicereportsengine.engine.common;

import org.junit.Test;
import static org.junit.Assert.*;

public class ParameterTest {
    @Test
    public void testConstants() {
        assertEquals("P_ZIP_OUTPUT", Parameter.ZIP_OUTPUT);
        assertEquals("P_START_DATE", Parameter.START_DATE);
        assertEquals("P_END_DATE", Parameter.END_DATE);
    }
}
