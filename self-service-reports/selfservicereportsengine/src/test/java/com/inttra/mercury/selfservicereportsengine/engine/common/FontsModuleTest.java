
package com.inttra.mercury.selfservicereportsengine.engine.common;

import org.junit.Test;
import static org.junit.Assert.*;

public class FontsModuleTest {
    @Test
    public void testGetNewInstance() {
        FontsModule module = FontsModule.getNewInstance();
        assertNotNull(module);
    }
}
