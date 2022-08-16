package com.inttra.mercury.visibility.inbound.model.core;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class CoreToNetworkServicesFormatTest {

    @Test(expected = IllegalArgumentException.class)
    public void invalidValueTest() {
        Integer formatId = CoreToNetworkServicesFormat.getNetworkServicesFormatIdByCoreFormatCode("bad");
        assertNotNull(formatId);
    }

    @Test(expected = IllegalArgumentException.class)
    public void nullValueTest() {
        Integer formatId = CoreToNetworkServicesFormat.getNetworkServicesFormatIdByCoreFormatCode(null);
        assertNotNull(formatId);

    }

    @Test
    public void nvalidValueTest() {
        Integer formatId = CoreToNetworkServicesFormat.getNetworkServicesFormatIdByCoreFormatCode("_STATUS_XML_OUT_DESC");
        assertEquals(53, (int) formatId);
    }
}
