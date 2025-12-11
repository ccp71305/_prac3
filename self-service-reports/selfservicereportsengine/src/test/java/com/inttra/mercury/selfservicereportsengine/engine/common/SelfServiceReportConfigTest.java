
package com.inttra.mercury.selfservicereportsengine.engine.common;

import org.junit.Test;
import static org.junit.Assert.*;

public class SelfServiceReportConfigTest {
    @Test
    public void testSettersAndGetters() {
        SelfServiceReportConfig config = new SelfServiceReportConfig();
        config.setTempFileStorageLocation("/tmp");
        assertEquals("/tmp", config.getTempFileStorageLocation());
    }
}
