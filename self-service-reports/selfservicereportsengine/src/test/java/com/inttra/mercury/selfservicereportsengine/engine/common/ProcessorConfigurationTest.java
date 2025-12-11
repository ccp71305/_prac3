
package com.inttra.mercury.selfservicereportsengine.engine.common;

import org.junit.Test;
import static org.junit.Assert.*;

public class ProcessorConfigurationTest {
    @Test
    public void testSettersAndGetters() {
        ProcessorConfiguration config = new ProcessorConfiguration();
        config.setDeleteFileAfterIntervalInSeconds(100);
        assertEquals(100, config.getDeleteFileAfterIntervalInSeconds());
    }
}
